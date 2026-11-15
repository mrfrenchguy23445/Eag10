import re, collections, sys

txt = open(sys.argv[1], encoding='utf-8', errors='replace').read()
errs = re.findall(r'^(.*?):(\d+): error: (.*)$', txt, re.M)

pkg = collections.Counter()
cls_loc = collections.Counter()
for f, l, m in errs:
    mm = re.match(r'package (\S+) does not exist', m)
    if mm:
        pkg[mm.group(1)] += 1
    mm = re.search(r'symbol:\s+class (\S+)\n\s*location:\s+(?:package|class) (\S+)', txt[txt.find(f, 0):][:0] or '')
print("-- missing packages --")
for k, v in pkg.most_common(100):
    print(v, k)

print("\n-- missing classes by location --")
for mm in re.finditer(r'symbol:\s+class (\w+)\n\s*location:\s+(?:package|class) ([^\n]+)', txt):
    cls_loc[(mm.group(2).strip(), mm.group(1))] += 1
for (loc, name), v in cls_loc.most_common(200):
    print(v, loc, '->', name)
