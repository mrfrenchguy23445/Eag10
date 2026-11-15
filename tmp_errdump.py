import re, collections, sys
txt=open(sys.argv[1],encoding='utf-8',errors='replace').read()
errs=re.findall(r'^(.*?):(\d+): error: (.*)$', txt, re.M)
by=collections.defaultdict(list)
for f,l,m in errs:
    by[f.replace(chr(92),'/')].append((int(l),m))
want=sys.argv[2:]
for f in want:
    k=[x for x in by if x.endswith(f)]
    if not k: continue
    print('=====', f, len(by[k[0]]))
    for l,m in by[k[0]][:30]:
        print(l, m)
