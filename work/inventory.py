from pathlib import Path
from collections import Counter,defaultdict
import re, json
data={}
for line in Path('index.tsv').read_text().splitlines():
 n,w,h,old,meta=line.split('\t')
 data[n]=(int(w),int(h),int(old),json.loads(meta))
def listing(folder,omit='',all_=False):
 names=[n[len(folder)+1:] for n in data if n.startswith(folder+'/') and (all_ or not data[n][2]) and (not omit or not re.search(omit,n))]
 print(' '.join(names))
models=defaultdict(list)
for s in Path('layout.tsv').read_text().splitlines():
 name,part,i,side,*coords=s.split('\t')
 if side=='front':models[name.replace('#main','')].append((part,int(i),*map(float,coords)))

