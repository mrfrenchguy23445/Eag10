import re, collections, sys

lines = open('_y1.txt', encoding='utf-8', errors='replace').read().splitlines()
entries = []
i = 0
while i < len(lines):
    m = re.match(r'^(.*\.java):(\d+): error: (.*)$', lines[i])
    if m:
        path, ln, msg = m.group(1), m.group(2), m.group(3)
        path = path.replace('\\', '/').split('src/main/java/')[-1]
        sym = ''
        # symbol lines usually follow, up to 4 lines
        for j in range(i+1, min(i+8, len(lines))):
            s = lines[j].strip()
            if s.startswith('symbol:') or s.startswith('location:') or s.startswith('required:') or s.startswith('found:') or s.startswith('reason:'):
                sym += s + ' '
            elif re.match(r'^.*\.java:\d+: error:', s):
                break
        entries.append((path, int(ln), msg, sym.strip()))
    i += 1

# de-duplicate (javac repeats notes)
seen = set()
uniq = []
for e in entries:
    k = (e[0], e[1], e[2])
    if k in seen:
        continue
    seen.add(k)
    uniq.append(e)

byfile = collections.OrderedDict()
for e in sorted(uniq, key=lambda x: (x[0], x[1])):
    byfile.setdefault(e[0], []).append(e)

with open('errs.txt', 'w', encoding='utf-8') as f:
    for path, items in byfile.items():
        f.write('%s (%d)\n' % (path, len(items)))
        for _, ln, msg, sym in items:
            f.write('  %d: %s | %s\n' % (ln, msg, sym))
print(len(uniq), 'unique errors in', len(byfile), 'files')
