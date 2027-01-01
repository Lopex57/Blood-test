"""Run with Python 3 from the project root. Sources are pinned by Git blob ID."""
import gzip, hashlib, pathlib, re, sys, unicodedata, urllib.request
from collections import defaultdict
sources = {
    'expanded': ('pythonprobr/palavras/master/palavras.txt', 'd38e1731873a97ad7d9ba5b3f2f568fe48a08e49'),
    'frequency': ('hermitdave/FrequencyWords/master/content/2016/pt_br/pt_br_50k.txt', '4b3182102648546ba86ac931a1d24acc60fc285e'),
}
def fold(word):
    return ''.join(c for c in unicodedata.normalize('NFD',word.lower()) if not unicodedata.combining(c))

def buckets(prefix, items):
    # Frequent prefixes get a shortlist. Leaves retain all words for longer searches.
    branch=len(items)>64
    yield prefix + ('+' if branch else '=') + '\t' + '\t'.join(w for k,w in (items[:8] if branch else items)) + '\n'
    if branch:
        children=defaultdict(list)
        for key,word in items:
            if len(key)>len(prefix):
                children[key[len(prefix)]].append((key,word))
        for letter in sorted(children):
            yield from buckets(prefix+letter,children[letter])

name=sys.argv[1]
url,sha=sources[name]
data=pathlib.Path(sys.argv[2]).read_bytes() if len(sys.argv)>2 else urllib.request.urlopen('https://raw.githubusercontent.com/'+url).read()
if hashlib.sha1(b'blob %d\0'%len(data)+data).hexdigest()!=sha:
    raise ValueError("Unexpected source revision")
words={}
for line in data.decode('utf-8-sig').splitlines():
    word=line.split()[0] if name=='frequency' else line.strip()
    if re.fullmatch(r"[A-Za-zÀ-ÖØ-öø-ÿ]+(?:[-'][A-Za-zÀ-ÖØ-öø-ÿ]+)*",word) and len(word)<=64:
        words.setdefault(word.lower(),word)
items=[(fold(w),w) for w in words.values()]
if name!='frequency':
    items.sort(key=lambda t:(t[1][0].isupper(),'-' in t[1],len(t[1]),t[0]))
raw=''.join(buckets('',items)).encode()
out=pathlib.Path('app/src/main/res/raw')/(name+'.gz')
out.write_bytes(gzip.compress(raw,compresslevel=9,mtime=0))
print(name,len(words),len(raw),out.stat().st_size)
