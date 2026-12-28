#!/usr/bin/env node
// Node.js port of stub-wasm-funcs.py for machines without a Python interpreter.
// Replaces whole method bodies with offset-preserving stubs.
// usage: node stub-wasm-funcs.mjs <in.wasm> <out.wasm> <codeIdx:kind> [codeIdx:kind ...]

import fs from "node:fs";

function readLEB(buf, off) {
	let result = 0;
	let shift = 0;
	for (;;) {
		const b = buf[off++];
		result += (b & 0x7f) * 2 ** shift;
		if (!(b & 0x80)) return [result, off];
		shift += 7;
	}
}

function writeLEB(n) {
	const out = [];
	for (;;) {
		let b = n % 128;
		n = Math.floor(n / 128);
		if (n) b |= 0x80;
		out.push(b);
		if (!n) return Buffer.from(out);
	}
}

function writeLEBPadded(n, minlen) {
	const out = [];
	for (;;) {
		let b = n % 128;
		n = Math.floor(n / 128);
		if (n) b |= 0x80;
		out.push(b);
		if (!n) break;
	}
	while (out.length < minlen) {
		out[out.length - 1] |= 0x80;
		out.push(0x00);
	}
	return Buffer.from(out);
}

function parseSections(buf) {
	let off = 8;
	const secs = [];
	while (off < buf.length) {
		const sid = buf[off];
		const hdr = off++;
		const [size, payload] = readLEB(buf, off);
		secs.push([sid, hdr, payload, size, payload + size]);
		off = payload + size;
	}
	return secs;
}

const STUBS = {
	i32: Buffer.from([0x00, 0x41, 0x00, 0x0b]),
	none: Buffer.from([0x00, 0x0b]),
	trap: Buffer.from([0x00, 0x00, 0x0b])
};

const args = process.argv.slice(2);
if (args.length < 4) {
	console.error("usage: node stub-wasm-funcs.mjs <in.wasm> <out.wasm> <codeIdx:kind> [codeIdx:kind ...]");
	process.exit(2);
}
const src = args[0];
const dst = args[1];
const wanted = new Map();
for (const spec of args.slice(2)) {
	const [idxText, kind] = spec.split(":");
	if (!Object.hasOwn(STUBS, kind)) throw new Error(`bad kind ${kind}`);
	wanted.set(Number.parseInt(idxText, 10), STUBS[kind]);
}
const buf = fs.readFileSync(src);
const sec = parseSections(buf).find((s) => s[0] === 10);
if (!sec) throw new Error("no code section");
const [, hdr, payload, , end] = sec;

let o = payload;
let count;
[count, o] = readLEB(buf, o);
for (const idx of wanted.keys()) {
	if (!(idx >= 0 && idx < count)) throw new Error(`code index ${idx} out of range 0..${count - 1}`);
}

const parts = [writeLEB(count)];
let done = 0;
for (let i = 0; i < count; ++i) {
	let sz;
	let cs;
	[sz, cs] = readLEB(buf, o);
	const sizeWidth = cs - o;
	const body = wanted.get(i);
	if (body === undefined) {
		parts.push(writeLEBPadded(sz, sizeWidth));
		parts.push(buf.subarray(cs, cs + sz));
	} else {
		if (body.length > sz) throw new Error(`code[${i}]: stub (${body.length} bytes) larger than body (${sz}) - cannot pad`);
		const stub = Buffer.concat([
			body.subarray(0, body.length - 1),
			Buffer.alloc(sz - body.length, 0x01),
			body.subarray(body.length - 1)
		]);
		parts.push(writeLEBPadded(sz, sizeWidth));
		parts.push(stub);
		++done;
	}
	o = cs + sz;
}

const payloadBytes = Buffer.concat(parts);
const out = Buffer.concat([
	buf.subarray(0, hdr),
	Buffer.from([0x0a]),
	writeLEB(payloadBytes.length),
	payloadBytes,
	buf.subarray(end)
]);
fs.writeFileSync(dst, out);
console.log(`stubbed ${done}/${count} bodies; ${buf.length} -> ${out.length} bytes`);
