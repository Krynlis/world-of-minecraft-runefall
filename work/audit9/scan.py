from pathlib import Path
from zipfile import ZipFile
from io import BytesIO
from PIL import Image,ImageStat,ImageChops
from hashlib import sha256,file_digest
from collections import Counter,defaultdict
import os,json,sys,struct,re,concurrent.futures as cf
mc=Path(os.environ['APPDATA'])/'.minecraft'
out=Path('github-pre9')
base=Path('audit9')
prefix='assets/minecraft/textures/'
sizes=[128,64,256,512]
def name(n):return f'Runefall-26.3-{n}x.zip'
jar=mc/'versions/26.3/26.3.jar'
def digest(path):
 with path.open('rb') as f:return file_digest(f,'sha256').hexdigest()
def loadpng(blob):
 p=Image.open(BytesIO(blob));p.load()
 return p.convert('RGBA')
def read(z,k):return json.loads(z.read(k).decode('utf-8-sig'))
def path(k):return k.removeprefix(prefix) if k.startswith(prefix) else k
def scan(n):
 vanilla=n==0
 fn=jar if vanilla else out/name(n)
 errors=[]; stat={}; summary={};meta={}
 with ZipFile(fn) as z:
  files=[e for e in z.infolist() if not e.is_dir() and (not vanilla or e.filename.startswith(('assets/minecraft/textures/','assets/realms/textures/')))]
  summary['files']=len(files);summary['dupeNames']=[k for k,t in Counter(x.filename for x in files).items() if t>1]
  names=set(x.filename for x in files)
  (base/f'names{n}.txt').write_text('\n'.join(sorted(names)),encoding='utf-8')
  for k in names:
   if k.endswith(('.mcmeta','.json')):
    try: meta[path(k)]=read(z,k)
    except Exception as e:errors.append(str((k,e)))
  def check(e):
   k=e.filename
   try:
    blob=z.read(e)
    if not k.endswith('.png'):return
    key=path(k);im=loadpng(blob);w,h=im.size
    crop=im.getbbox(); a=im.getchannel(3);count=a.histogram()
    row=dict(w=w,h=h,sha=sha256(blob).hexdigest(),rgba=sha256(struct.pack('>II',w,h)+im.tobytes()).hexdigest(),
      box=crop,zero=count[0],mid=w*h-count[0]-count[-1],opaque=count[-1],coverage=round((w*h-count[0])/(w*h),6),levels=sum(bool(a) for a in count))
    if n in [0,128] or key.startswith(('block/','item/')):
     mean=ImageStat.Stat(im.convert('RGB'),mask=a.point(lambda v:255 if v>60 else 0)) if a.getextrema()[1]>60 else None
     row.update(rgb=[round(v,1) for v in mean.mean] if mean else [0]*3,sd=round(sum(mean.stddev)/3,1) if mean else 0)
    an=meta.get(key+'.mcmeta',{}).get('animation')
    if an!=None:
     fw=an.get('width',w if 'height' in an else min(w,h));fh=an.get('height',h if 'width' in an else min(w,h))
     if w%fw or h%fh:errors.append((k,'animation grid',fw,fh,w,h))
     frames=[im.crop((x,y,x+fw,y+fh)) for y in range(0,h,fh) for x in range(0,w,fw)]
     ids=[(p['index'] if isinstance(p,dict) else p) for p in an.get('frames',list(range(len(frames))))]
     if not all(0<=i<len(frames) for i in ids):errors.append((k,'invalid frames',ids,len(frames)))
     row['anim']=[len(frames),len({sha256(f.tobytes()).digest() for f in frames}),len(ids),len(set(ids)),sum(1 for f in frames if not f.getbbox())]
    if key.startswith(('block/','item/')) and n and (w!=n or h%n or h>w and an==None):errors.append((k,'wrong dimensions',w,h))
    stat[key]=row
   except Exception as ex:errors.append((k,str(ex)))
  with cf.ThreadPoolExecutor(max_workers=4) as pool:list(pool.map(check,files))
  summary.update(png=len(stat),meta=len(meta),errors=errors,anims=sum('anim' in s for s in stat.values()),empty=sum(r['box'] is None for r in stat.values()),partial=sum(k.startswith('item/') and bool(r['mid']) for k,r in stat.items()))
  if not vanilla:
   summary['sha']=digest(fn);summary['archiveOK']=z.testzip()==None
   summary['inManifest']=summary['sha'] in Path('../SHA256SUMS').read_text()
   table={p.split('\t')[0]:list(map(int,p.split('\t')[1:])) for p in z.read('Texturen.tsv').decode('utf-8-sig').splitlines()[1:] if p.strip()}
   summary['manifestErrors']=[k for k,r in stat.items() if not k.startswith('assets/realms') and k!='pack.png' and table.get(k)!=[r['w'],r['h']]]
   summary['obsolete']=list(set(table)-set(stat))
   summary['unreadablePaths']=[k for k in names if k.startswith('assets/') and not re.fullmatch('[a-z0-9._/-]+',k)]
 for key,obj in [('metric',stat),('meta',meta),('summary',summary)]: (base/f'{key}{n}.json').write_text(json.dumps(obj,ensure_ascii=False,sort_keys=True),encoding='utf-8')
 print(n,str(summary)[:460],flush=True)
if __name__=='__main__':
 for n in [0]+sizes:scan(n)
