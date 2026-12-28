#!/usr/bin/env python3
"""Derive whole-method stub kinds from a wasm-gc module's own type section.

This is the Eag10 replacement for Eag190's WAT-based auto-stub-kind.py. It reads
the binary type/function/import sections directly, so no wasm-tools/wasm2wat is
needed.

For each code index reported by wasm-error-sweep.mjs:

  no result        -> none   (void body)
  single i32 result -> i32    (returns 0)
  anything else     -> trap   (valid for any signature, but traps at runtime)

usage: derive-stub-kinds.py <classes.wasm> <codeIdx> [codeIdx ...]
prints: 123:none 456:i32
"""
import sys


def read_uleb(buf, pos):
    value = 0
    shift = 0
    while True:
        byte = buf[pos]
        pos += 1
        value |= (byte & 0x7F) << shift
        if not byte & 0x80:
            return value, pos
        shift += 7


def read_sleb(buf, pos):
    value = 0
    shift = 0
    while True:
        byte = buf[pos]
        pos += 1
        value |= (byte & 0x7F) << shift
        shift += 7
        if not byte & 0x80:
            if byte & 0x40:
                value -= 1 << shift
            return value, pos


def sections(buf):
    pos = 8
    out = {}
    while pos < len(buf):
        sid = buf[pos]
        pos += 1
        size, pos = read_uleb(buf, pos)
        out[sid] = (pos, size)
        pos += size
    return out


def read_type(buf, pos):
    byte = buf[pos]
    pos += 1
    if byte in (0x7F, 0x7E, 0x7D, 0x7C):
        return byte, pos
    if byte in (0x70, 0x6F, 0x6E, 0x6D, 0x6C, 0x6B, 0x6A):
        return byte, pos
    if byte in (0x63, 0x64):
        if (buf[pos] & 0xC0) == 0x40:
            return byte, pos + 1
        _, pos = read_sleb(buf, pos)
        return byte, pos
    raise RuntimeError("unknown value type 0x%02x at %d" % (byte, pos - 1))


def read_storage_type(buf, pos):
    if buf[pos] in (0x78, 0x77):
        return buf[pos], pos + 1
    return read_type(buf, pos)


def parse_subtype(buf, pos):
    """Return (kind, results, next_pos), where kind is 0x5e/0x5f/0x60."""
    if buf[pos] in (0x4F, 0x50):
        pos += 1
        count, pos = read_uleb(buf, pos)
        for _ in range(count):
            _, pos = read_sleb(buf, pos)
    kind = buf[pos]
    pos += 1
    if kind == 0x5E:  # array
        _, pos = read_storage_type(buf, pos)
        pos += 1  # mutability
        return kind, [], pos
    if kind == 0x5F:  # struct
        count, pos = read_uleb(buf, pos)
        for _ in range(count):
            _, pos = read_storage_type(buf, pos)
            pos += 1  # mutability
        return kind, [], pos
    if kind == 0x60:  # func
        count, pos = read_uleb(buf, pos)
        for _ in range(count):
            _, pos = read_type(buf, pos)
        count, pos = read_uleb(buf, pos)
        results = []
        for _ in range(count):
            result, pos = read_type(buf, pos)
            results.append(result)
        return kind, results, pos
    raise RuntimeError("unknown composite type 0x%02x at %d" % (kind, pos - 1))


def parse_types(buf, start, size):
    """Return list of (kind, result_value_types) indexed by type index."""
    pos = start
    end = start + size
    count, pos = read_uleb(buf, pos)
    types = []
    while len(types) < count and pos < end:
        if buf[pos] == 0x4E:  # rec group
            pos += 1
            group_count, pos = read_uleb(buf, pos)
            for _ in range(group_count):
                kind, results, pos = parse_subtype(buf, pos)
                types.append((kind, results))
        else:
            kind, results, pos = parse_subtype(buf, pos)
            types.append((kind, results))
    return types


def main():
    if len(sys.argv) < 3:
        raise SystemExit(__doc__)
    path = sys.argv[1]
    code_indices = [int(value) for value in sys.argv[2:]]
    buf = open(path, "rb").read()
    secs = sections(buf)

    imports_pos, _ = secs[2]
    import_count, _ = read_uleb(buf, imports_pos)

    func_pos, _ = secs[3]
    func_count, pos = read_uleb(buf, func_pos)
    func_types = []
    for _ in range(func_count):
        type_index, pos = read_uleb(buf, pos)
        func_types.append(type_index)

    type_pos, type_size = secs[1]
    types = parse_types(buf, type_pos, type_size)

    specs = []
    for code_idx in code_indices:
        if not 0 <= code_idx < len(func_types):
            raise SystemExit("code index %d out of range 0..%d" % (code_idx, len(func_types) - 1))
        type_index = func_types[code_idx]
        kind, results = types[type_index]
        if kind != 0x60:
            raise SystemExit("function %d has non-function type %d" % (code_idx, type_index))
        if not results:
            stub_kind = "none"
        elif len(results) == 1 and results[0] == 0x7F:
            stub_kind = "i32"
        else:
            stub_kind = "trap"
        specs.append("%d:%s" % (code_idx, stub_kind))
        # Derivation details are intentionally not printed: this script's stdout
        # is consumed verbatim by rebuild-stubs.ps1.
    print(" ".join(specs))


if __name__ == "__main__":
    main()
