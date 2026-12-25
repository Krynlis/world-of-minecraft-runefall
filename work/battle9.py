"""Build World of Minecraft: Battle of Steve pre.9 from the four complete, verified pre.8 archives."""
from pathlib import Path
import os,json,sys
from zipfile import ZipFile,ZIP_DEFLATED,ZIP_STORED
from math import floor,ceil
from PIL import Image,ImageChops,ImageDraw
os.chdir(Path(__file__).parent)
from beasts7 import sizes,run,digest,classpath
import anvil9
root=Path('rev9')
base=Path('github-pre8')
out=Path('../outputs')
tex='assets/minecraft/textures/'
cem='assets/minecraft/optifine/cem/'
def source(n):return base/f'Runefall-26.3-{n}x.zip'
def java(*args):run('java','-Xmx1500m','@rev9/cp.args',*args)
def generate():
 java('Rig','rev9','mobs9.txt')
 run(sys.executable,'legion.py')
 for n in sizes:java('Sculpt',source(n),root/n)
 java('Fissures',source(512),root)
 java('AnvilArt')
 anvil9.generate()
 run(sys.executable,'viewer9.py')

def mob_table(files,added):
 species=set((root/'mobs.txt').read_text().split())
 assert len(species)==90
 groups={m:[] for m in species}
 other={'dragon':'ender_dragon','zombie_nautilus_coral':'zombie_nautilus'}
 for k in ('sulfur_cube','salmon','puffer_fish','tropical_fish'):
  for f in files:
   if f.startswith(k+'_'):other[f]=k.replace('puffer_fish','pufferfish')
 for f in sorted(files):
  k=other.get(f,f).removesuffix('_no_hat').removesuffix('_baby')
  for prefix in ('temperate_','cold_','warm_'):k=k.removeprefix(prefix)
  groups[k].append(f)
 assert all(groups.values()),[m for m in groups if not groups[m]]
 assert sum(bool(set(fs)&added) for fs in groups.values())==38
 rows=['Mob\tEMF-Dateien']+[m+'\t'+', '.join(k+'.jem' for k in groups[m]) for m in sorted(groups)]
 return ('\n'.join(rows)+'\n').encode()

def models():
 names={f for m in json.loads((root/'index.json').read_text()).values() for f in m['files']}
 new={cem+k+'.jem':root/'cem'/(k+'.jem') for k in names}
 with ZipFile(source(512)) as z:
  before={Path(k).stem:k for k in z.namelist() if k.endswith('.jem')}
  assert len(before)==110 and len(names)==53 and not names.intersection(before)
  table=mob_table(names|set(before),names)
  folder=root/'checkcem'
  folder.mkdir(exist_ok=True)
  for key in list(before.values())+list(new):
   (folder/Path(key).name).write_bytes(new[key].read_bytes() if key in new else z.read(key))
 java('CheckPets',folder)
 for k in anvil9.names:
  f=root/'models'/(k+'.json')
  assert json.loads(f.read_text())==anvil9.block(anvil9.names.index(k))
  new['assets/minecraft/models/block/'+f.name]=f
 return new,table

def images(n,z):
 from legion import textures,cells,areas
 masks={}
 edits={}
 for name,k in textures.items():
  key=tex+name+'.png'
  f=root/n/key
  im=Image.open(f).convert('RGBA')
  before=Image.open(z.open(key)).convert('RGBA')
  assert before.size==im.size,name
  w,h=im.size
  if (k,w,h) not in masks:
   mask=Image.new('L',im.size)
   pen=ImageDraw.Draw(mask)
   for u,v,x,y in areas(k):
    pen.rectangle((floor(u*w/1024),floor(v*h/1024),ceil(x*w/1024)-1,ceil(y*h/1024)-1),fill=255)
   masks[k,w,h]=mask
  diff=ImageChops.difference(im,before)
  assert diff.getbbox(alpha_only=False),name
  assert not any(ImageChops.multiply(ch,masks[k,w,h]).getbbox() for ch in diff.split()),name
  for i,j,r in cells[k]:
   part=im.crop((floor((i+.2*r)*w/1024),floor((j+.2*r)*h/1024),ceil((i+.8*r)*w/1024),ceil((j+.8*r)*h/1024)))
   assert part.getextrema()[3][0]==255,(n,name,i,j,r)
  edits[key]=f
 assert len(edits)==69
 last=0
 for block in [s+'_top' for s in anvil9.names]+['runefall/forge_cast']+['destroy_stage_'+str(s) for s in range(10)]:
  key=tex+'block/'+block+'.png'
  f=root/n/key
  with Image.open(f) as im:
   assert im.size==(int(n),int(n)) and im.mode=='RGBA',key
   r,g,b,a=im.split()
   if block.startswith('destroy'):
    assert r.tobytes()==g.tobytes()==b.tobytes(),key
    hist=a.histogram()
    assert hist[0] and hist[255]>last and not any(hist[1:-1]),key
    last=hist[255]
   else:assert a.getextrema()==(255,255)
  edits[key]=f
 print(n,'69 skins, UV, 4 forge surfaces, 10 grayscale stages OK',flush=True)
 return edits

def docs(z,n,table):
 cfg=json.loads(z.read('pack.mcmeta'))
 cfg['pack']['description']['extra'][0]['text']='\nJava 26.3  •  Orks & Runensiegel  •  2.0 pre.9'
 txt=z.read('Liesmich.txt').decode().replace('Version 2.0 pre.8','Version 2.0 pre.9')
 txt=txt.replace('Für die neuen Tiermodelle','Für die neuen Mobmodelle')
 txt=txt.replace('Achter Zwischenstand','''Neunter Zwischenstand
Die Zombies haben Orkköpfe mit Hauern und ausgeprägten Brauen. Neue Teile
ergänzen unter anderem Dorfbewohner, Golems, Skelette und den Enderdrachen.
Mobmodelle.tsv ordnet die EMF-Dateien allen 90 Mobarten aus Java 26.3 zu.
Der Amboss hat drei eigene Formen für die verschiedenen Schadensstufen.
Beim Abbau entsteht in zehn Schritten ein farbloses Runensiegel.
Für Amboss und Abbaurisse sind keine Mods erforderlich.

Achter Zwischenstand''')
 assert 'Neunter Zwischenstand' in txt and '2.0 pre.9' in txt
 rows=z.read('Texturen.tsv').decode().splitlines()
 rows.append(f'block/runefall/forge_cast.png\t{n}\t{n}')
 return {'pack.mcmeta':json.dumps(cfg,ensure_ascii=False).encode(),'Mobmodelle.tsv':table,
         'Liesmich.txt':txt.encode(),'Texturen.tsv':('\n'.join([rows[0]]+sorted(rows[1:]))+'\n').encode()}

def build(n,models,table):
 dest=out/f'World of Minecraft - Battle of Steve - {n}x.zip'
 part=root/f'pack-{n}.zip'
 with ZipFile(source(n)) as z:
  edits=images(n,z)|models
  meta=docs(z,n,table)
  expected=set(z.namelist())|edits.keys()|meta.keys()
  assert len(expected)==len(z.namelist())+58
  same={}
  with ZipFile(part,'w') as new:
   for f in z.infolist():
    if f.filename in edits or f.filename in meta:continue
    new.writestr(f.filename,z.read(f),compress_type=f.compress_type)
    same[f.filename]=f.CRC
   for k,p in sorted(edits.items()):new.write(p,k,compress_type=ZIP_STORED if k.endswith('.png') else ZIP_DEFLATED)
   for k,data in meta.items():new.writestr(k,data,compress_type=ZIP_DEFLATED)
 with ZipFile(part) as z:
  assert len(z.namelist())==len(expected) and set(z.namelist())==expected
  assert z.testzip() is None
  assert all(z.read(k)==f.read_bytes() for k,f in edits.items())
  assert all(z.getinfo(k).CRC==v for k,v in same.items())
  assert all(z.read(k)==v for k,v in meta.items())
  assert sum(k.endswith('.jem') for k in expected)==163
 part.replace(dest)
 line=digest(dest)+'  '+source(n).name
 print(line,flush=True)
 return line

if __name__=='__main__':
 root.mkdir(exist_ok=True)
 out.mkdir(exist_ok=True)
 hashes=dict(line.split()[::-1] for line in (base/'SHA256SUMS').read_text().splitlines() if line.strip())
 for n in sizes:
  if digest(source(n))!=hashes[source(n).name]:raise ValueError(n)
 classpath(root)
 run('javac','-encoding','UTF-8','@rev9/cp.args','Rig.java','CheckPets.java','Sculpt.java','AnvilArt.java','Fissures.java')
 if '--assemble' not in sys.argv:generate()
 changes,table=models()
 rows=[build(n,changes,table) for n in sizes]
 Path('../SHA256SUMS').write_text('\n'.join(rows)+'\n',encoding='utf-8')
