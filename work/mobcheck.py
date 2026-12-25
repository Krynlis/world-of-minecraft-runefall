from pathlib import Path
from zipfile import ZipFile
from io import BytesIO
from PIL import Image
from collections import Counter,defaultdict
import os,json,sys
v=ZipFile(Path(os.environ['APPDATA'])/'.minecraft/versions/26.3/26.3.jar')
p='assets/minecraft/textures/'
layouts=defaultdict(list)
for row in Path('layout.tsv').read_text().splitlines():
 k,b,i,s,*uv=row.split('\t')
 layouts[k.removesuffix('#main')].append((b,i,s,list(map(float,uv))))
def frac(a,uv):
 x,y,u,w=[round(t*r) for t,r in zip(uv,a.size*2)]
 if x>=u or y>=w or x<0 or y<0 or u>a.width or w>a.height:return None
 h=a.crop((x,y,u,w)).histogram()
 return 1-h[0]/sum(h)
def check(n):
 before=not n
 faces={s.split('\t')[1] for s in Path('rev6/faces.tsv').read_text().splitlines()}
 z=ZipFile('github-pre5/Runefall-26.3-512x.zip' if before else f'../outputs/World of Minecraft - Battle of Steve - {n}x.zip')
 rows=set();out={};comp=Counter();total=0
 for row in Path('rev6/mobmap.txt').read_text().splitlines():
  k,m,t=row.split('\t');file=p+k+'.png'
  im=Path('rev6/master')/file
  a=Image.open(im if before and k in faces and im.is_file() else BytesIO(z.read(file))).convert('RGBA').getchannel(3)
  ref=Image.open(BytesIO(v.read(file))).convert('RGBA').getchannel(3) if file in v.namelist() else None
  assert a.getbbox() and m in layouts,k
  problems=[];used=0;parts=0
  for model in [m]+({'slime':['slime#outer'],'pufferfish_big':['pufferfish_small','pufferfish_medium'],'player#chestplate':['player#boots','player#helmet'],'zombie_baby#chestplate':['zombie_baby#boots','zombie_baby#helmet','zombie_baby#leggings']}.get(m,[])):
   for b,i,s,uv in layouts[model]:
    f=frac(a,uv)
    if f is None:continue
    total+=1;parts+=1;used+=int(f>0)
    if ref is None:continue
    r=frac(ref,uv)
    at_risk=(model=='zombie_baby#boots' and b.endswith('left_foot') or model=='zombie_baby#chestplate' and b=='/body' or model=='horse_armor' and b=='/head_parts' and s=='back' or k.endswith('dragon_exploding') and b.startswith('/head'))
    if r is not None and r>.6 and (f==0 or before and at_risk and f<.5):
     problems.append((b,i,s))
     rows.add('\t'.join([k,model,b,s,*map(str,uv)]))
  out[k]=[m,t,parts,used,problems]
  if not used:print('outside',k)
  if problems:comp[m,t]+=1
 if before:Path('rev6/holes.txt').write_text('\n'.join(sorted(rows)))
 print(n,len(out),Counter(v[1] for v in out.values()),total,comp)
 Path(f'rev6/checked{n}.json').write_text(json.dumps(out))
for n in sys.argv[1:]:check(int(n))
