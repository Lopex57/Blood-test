"""Regenerate offline next-word counts from UD Portuguese-Bosque, CC BY-SA 4.0."""
from collections import Counter,defaultdict
from pathlib import Path
import urllib.request, re, sys, hashlib
def source():
    for name,sha in [('train','cc81cdd1bcee48ea3cfd1ca7288de7389929b606'),('dev','431a04c609792199d57839d68cae84c05c1bfdfb'),('test','856be03b7e334c66c2eb3a5c1d44fb13f73911af')]:
        url='https://raw.githubusercontent.com/UniversalDependencies/UD_Portuguese-Bosque/master/pt_bosque-ud-'+name+'.conllu'
        raw=urllib.request.urlopen(url).read()
        if hashlib.sha1(b'blob %d\0'%len(raw)+raw).hexdigest()!=sha:
            raise ValueError('Unexpected source revision')
        for line in raw.decode().splitlines():
            if line.startswith('# text = '):
                yield line[9:]
counts=defaultdict(Counter)
for sentence in (Path(sys.argv[1]).read_text().splitlines() if len(sys.argv)>1 else source()):
    for clause in re.split('[^a-zà-öø-ÿ ]+',sentence.lower()):
        words=clause.split()
        for i,word in enumerate(words):
            for n in (1,2):
                if i>=n:counts[' '.join(words[i-n:i])][word]+=1
table={}
for prefix,ranks in counts.items():
    items=[word for word,num in ranks.most_common(3) if num>=2]
    if items:table[prefix]=' '.join(items)
for line in Path('tools/conversa.txt').read_text().splitlines():
    key,value=line.split(':')
    table[key]=value
print(len(table))
Path('app/src/main/res/raw/phrases.txt').write_text(''.join(k+'\t'+table[k]+'\n' for k in sorted(table)))
