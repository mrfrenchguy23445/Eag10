import os, re, collections

root = 'src/main/java'
existing = set()
for dirpath, _, files in os.walk(root):
    for f in files:
        if f.endswith('.java'):
            existing.add(os.path.relpath(os.path.join(dirpath, f), root)[:-5].replace(os.sep, '/'))

missing = collections.defaultdict(set)
for dirpath, _, files in os.walk(root):
    for f in files:
        if not f.endswith('.java'):
            continue
        p = os.path.join(dirpath, f)
        rel = os.path.relpath(p, root).replace(os.sep, '/')
        if rel.startswith('net/minecraft/') or rel.startswith('com/') or rel.startswith('org/') or rel.startswith('eag/') or rel.startswith('jdk_internal/') or rel.startswith('mcp/'):
            continue
        txt = open(p, encoding='utf-8', errors='replace').read()
        for m in re.finditer(r'^import (net\.minecraft\.[A-Za-z0-9_.]+);', txt, re.M):
            name = m.group(1)
            path = name.replace('.', '/') + '.java'
            if path not in existing:
                missing[name].add(rel)

print("missing imported types used by glue (count of files, type):")
for name, files in sorted(missing.items(), key=lambda kv: -len(kv[1])):
    print(len(files), name)
