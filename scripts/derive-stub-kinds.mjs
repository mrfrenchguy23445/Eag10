#!/usr/bin/env node
// Node.js port of derive-stub-kinds.py for machines without a Python interpreter.
// Derive whole-method stub kinds from a wasm-gc module's own type section:
//   no result -> none, single i32 result -> i32, anything else -> trap.
// usage: node derive-stub-kinds.mjs <classes.wasm> <codeIdx> [codeIdx ...]

import fs from "node:fs";

function readULEB(buf, pos) {
	let value = 0;
	let shift = 0;
	for (;;) {
		const byte = buf[pos++];
		value += (byte & 0x7f) * 2 ** shift;
		if (!(byte & 0x80)) return [value, pos];
		shift += 7;
	}
}

function readSLEB(buf, pos) {
	let value = 0;
	let shift = 0;
	for (;;) {
		const byte = buf[pos++];
		value += (byte & 0x7f) * 2 ** shift;
		shift += 7;
		if (!(byte & 0x80)) {
			if (byte & 0x40) value -= 2 ** shift;
			return [value, pos];
		}
	}
}

function sections(buf) {
	let pos = 8;
	const out = Object.create(null);
	while (pos < buf.length) {
		const sid = buf[pos++];
		const [size, next] = readULEB(buf, pos);
		out[sid] = [next, size];
		pos = next + size;
	}
	return out;
}

function readType(buf, pos) {
	const byte = buf[pos++];
	if ([0x7f, 0x7e, 0x7d, 0x7c].includes(byte)) return [byte, pos];
	if ([0x70, 0x6f, 0x6e, 0x6d, 0x6c, 0x6b, 0x6a].includes(byte)) return [byte, pos];
	if (byte === 0x63 || byte === 0x64) {
		if ((buf[pos] & 0xc0) === 0x40) return [byte, pos + 1];
		const [, next] = readSLEB(buf, pos);
		return [byte, next];
	}
	throw new Error(`unknown value type 0x${byte.toString(16)} at ${pos - 1}`);
}

function readStorageType(buf, pos) {
	if (buf[pos] === 0x78 || buf[pos] === 0x77) return [buf[pos], pos + 1];
	return readType(buf, pos);
}

function parseSubtype(buf, pos) {
	if (buf[pos] === 0x4f || buf[pos] === 0x50) {
		pos++;
		let count;
		[count, pos] = readULEB(buf, pos);
		for (let i = 0; i < count; ++i) [, pos] = readSLEB(buf, pos);
	}
	const kind = buf[pos++];
	if (kind === 0x5e) {
		[, pos] = readStorageType(buf, pos);
		pos++; // mutability
		return [kind, [], pos];
	}
	if (kind === 0x5f) {
		let count;
		[count, pos] = readULEB(buf, pos);
		for (let i = 0; i < count; ++i) {
			[, pos] = readStorageType(buf, pos);
			pos++; // mutability
		}
		return [kind, [], pos];
	}
	if (kind === 0x60) {
		let count;
		[count, pos] = readULEB(buf, pos);
		for (let i = 0; i < count; ++i) [, pos] = readType(buf, pos);
		[count, pos] = readULEB(buf, pos);
		const results = [];
		for (let i = 0; i < count; ++i) {
			let result;
			[result, pos] = readType(buf, pos);
			results.push(result);
		}
		return [kind, results, pos];
	}
	throw new Error(`unknown composite type 0x${kind.toString(16)} at ${pos - 1}`);
}

function parseTypes(buf, start, size) {
	let pos = start;
	const end = start + size;
	let count;
	[count, pos] = readULEB(buf, pos);
	const types = [];
	while (types.length < count && pos < end) {
		if (buf[pos] === 0x4e) {
			pos++;
			let groupCount;
			[groupCount, pos] = readULEB(buf, pos);
			for (let i = 0; i < groupCount; ++i) {
				const [kind, results, next] = parseSubtype(buf, pos);
				pos = next;
				types.push([kind, results]);
			}
		} else {
			const [kind, results, next] = parseSubtype(buf, pos);
			pos = next;
			types.push([kind, results]);
		}
	}
	return types;
}

const args = process.argv.slice(2);
if (args.length < 2) {
	console.error("usage: node derive-stub-kinds.mjs <classes.wasm> <codeIdx> [codeIdx ...]");
	process.exit(2);
}
const buf = fs.readFileSync(args[0]);
const codeIndices = args.slice(1).map((v) => Number.parseInt(v, 10));
const secs = sections(buf);

let importCount;
[importCount] = readULEB(buf, secs[2][0]);
void importCount;

let funcCount;
let pos;
[funcCount, pos] = readULEB(buf, secs[3][0]);
const funcTypes = [];
for (let i = 0; i < funcCount; ++i) {
	let typeIndex;
	[typeIndex, pos] = readULEB(buf, pos);
	funcTypes.push(typeIndex);
}

const types = parseTypes(buf, secs[1][0], secs[1][1]);
const specs = [];
for (const codeIdx of codeIndices) {
	if (!(codeIdx >= 0 && codeIdx < funcTypes.length)) {
		throw new Error(`code index ${codeIdx} out of range 0..${funcTypes.length - 1}`);
	}
	const typeIndex = funcTypes[codeIdx];
	const [kind, results] = types[typeIndex];
	if (kind !== 0x60) throw new Error(`function ${codeIdx} has non-function type ${typeIndex}`);
	let stubKind;
	if (results.length === 0) stubKind = "none";
	else if (results.length === 1 && results[0] === 0x7f) stubKind = "i32";
	else stubKind = "trap";
	specs.push(`${codeIdx}:${stubKind}`);
}
console.log(specs.join(" "));
