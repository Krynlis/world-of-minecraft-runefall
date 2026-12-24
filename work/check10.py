import frontier10 as c
from cem import *
import json
def shapes(p,parent=(0,0,0)):
 T=[a+b for a,b in zip(parent,p.get('translate',[0,0,0]))]
 for b in p.get('boxes',[]):yield obb(b['coordinates'],p.get('rotate',[0,0,0]),T)
 for q in p.get('submodels',[]):yield from shapes(q,T)
def check():
 info=json.loads((c.dest/'models.json').read_text())
 for k,row in info.items():
  if row['model'] not in c.rig:continue
  rig=c.rig[row['model']]
  for p in json.loads((c.dest/'cem'/(k+'.jem')).read_text())['models']:
   part=p['part']
   parts=list(shapes(p))
   fixed=[] if not p['attach'] else [anchor(b) for b in rig['bounds'][row['parts'][part]]]
   if not fixed:fixed=[parts.pop(0)]
   while True:
    free=[t for t in parts if not any(touches(r,t) for r in fixed)]
    if not free or len(parts)==len(free):break
    fixed.extend(t for t in parts if t not in free);parts=free
   assert not free,(k,part,len(free))
check()
from preview10 import sizes,root,rev,out,cem,tex,digest,run
from pathlib import Path
from zipfile import ZipFile
from PIL import Image,ImageChops,ImageStat
import os,io,math
from beasts7 import classpath
def nested(p):
 yield from p['boxes']
 for q in p.get('submodels',[]):yield from nested(q)
def verify(n):
 from packcard10 import title,description
 filename=out/title(n)
 assert digest(filename)+'  '+filename.name in (out/'SHA256SUMS').read_text().splitlines()
 with ZipFile(filename) as z,ZipFile(f'github-pre9/Runefall-26.3-{n}x.zip') as pre:
  def img(src,key):return Image.open(io.BytesIO(src.read(tex+key+'.png'))).convert('RGBA')
  def read(k):return json.loads(z.read(k))
  assert read('pack.mcmeta')['pack']['description']==description(n)
  for k in ('stone','deepslate','deepslate_top'):
   def deviation(src):return sum(ImageStat.Stat(img(src,'block/'+k)).stddev[:3])/3
   assert deviation(z)<deviation(pre)*.65
  for k in ['villager','villager_baby','wandering_trader']:
   mob=read(cem+k+'.jem')
   assert all(not q['attach'] for q in mob['models'])
   assert sum(len(list(nested(q))) for q in mob['models'] if q['part'] in ('head','nose','headwear','headwear2'))==(9 if k=='villager_baby' else 11)
   skin=next(t for t,x in c.textures.items() if x==k)
   art=img(z,skin);before=img(pre,skin)
   w,h=art.size
   diff=ImageChops.difference(art,before)
   for a,b,x,y in c.areas(k):
    changed=diff.crop((math.floor(a*w/1024),math.floor(b*h/1024),math.ceil(x*w/1024),math.ceil(y*h/1024)))
    assert not changed.getbbox(alpha_only=False),(k,'vanilla UV changed')
   for p in mob['models']:
    if p['part'] not in ('head','nose'):continue
    for box in nested(p):
     for s in sides:
      u,v,a,b=box['uv'+s]
      region=art.crop((math.floor(u*w/1024),math.floor(v*h/1024),math.ceil(a*w/1024),math.ceil(b*h/1024)))
      assert region.getextrema()[3][0]==255,(n,k,s,box)
  for row in z.read('Geometrie.tsv').decode().splitlines()[1:]:
   name,prior,now,category=row.split('\t')
   assert int(now)<int(prior)
   mesh=read(root+'models/'+name+'.json')
   assert len(mesh['elements'])==int(now)
   for part in mesh['elements']:
    for face in part['faces'].values():
     res=mesh['textures'][face['texture'].lstrip('#')].split(':')[-1]
     assert tex+res+'.png' in z.namelist(),res
  for k in json.loads((rev/'clans/models.json').read_text()):
   assert z.read(cem+k+'.jem')==(rev/'clans/cem'/(k+'.jem')).read_bytes()
  print(n,'SHA, model references, dwarf UVs, stone contrast OK',flush=True)
for n in sizes:verify(n)
classpath(rev)
asm=sorted((Path(os.environ['APPDATA'])/'.minecraft/libraries/org/ow2/asm').rglob('*.jar'))
mc=Path(os.environ['APPDATA'])/'.minecraft'
for item in json.loads((mc/'versions/26.3/26.3.json').read_text())['libraries']:
 key=item.get('downloads',{}).get('artifact',{}).get('path','')
 if key.endswith('natives-windows.jar') and (mc/'libraries'/key).is_file():asm.append(mc/'libraries'/key)
args=rev/'cp.args'
args.write_text(args.read_text().strip()[:-1]+os.pathsep+os.pathsep.join(s.as_posix() for s in asm)+'"\n')
run('javac','-encoding','UTF-8','@rev10/cp.args','CheckClans.java','CheckPets.java','ParsePreview10.java')
run('java','@rev10/cp.args','CheckClans','rev10/clans/cem')
run('java','-Xmx1500m','@rev10/cp.args','ParsePreview10')
