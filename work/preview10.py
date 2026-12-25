"""Assemble the four complete World of Minecraft: Battle of Steve pre.10 packs."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED, ZIP_STORED
import hashlib,json,os,subprocess,sys,struct
from PIL import Image,ImageStat
import forge10
import redstone10,packcard10,walls10
os.chdir(Path(__file__).parent)
base=Path('../outputs/Kiesvorschau')
out=Path('../outputs/Pre10-Vorschau')
rev=Path('rev10')
root='assets/minecraft/'
tex=root+'textures/'
cem=root+'optifine/cem/'
block=tex+'block/'
sizes=[128,64,256,512]
def encode(a):return json.dumps(a,separators=(',',':'),ensure_ascii=False).encode()
def digest(f):
 with f.open('rb') as s:return hashlib.file_digest(s,'sha256').hexdigest()
def stone(n,edits):
 folder=rev/'stone'
 atlas=folder/str(n)
 names=(folder/'list.txt').read_text().splitlines()
 assert len(set(names))==len(names)==208
 for k in names:
  data=(atlas/(k+'.png')).read_bytes()
  assert struct.unpack('>II',data[16:24])==(n,n*(4 if k in ('prismarine','magma') else 1)),k
  edits[block+k+'.png']=data
 def state(k,a):edits[root+'blockstates/'+k+'.json']=encode({'variants':a})
 def model(k,p,t):
  assert all(s in names for s in t.values())
  edits[root+'models/block/'+k+'.json']=encode(dict(parent='minecraft:block/'+p,textures={x:'minecraft:block/'+y for x,y in t.items()}))
 for line in (folder/'variation.tsv').read_text().splitlines():
  k,num=line.split()
  if k=='deepslate_top':continue
  group=[k]+['runefall/'+k+'_'+str(i) for i in range(1,int(num))]
  imgs=[Image.open(atlas/(g+'.png')).convert('RGB') for g in group]
  for s in [(0,0,n,1),(0,n-1,n,n),(0,0,1,n),(n-1,0,n,n)]:
   assert len({im.crop(s).tobytes() for im in imgs})==1,(n,k,s)
  assert len({img.tobytes() for img in imgs})==len(imgs)
  choices=[dict(model='minecraft:block/'+s) for s in group]
  if k=='deepslate':
   for i,g in enumerate(group[1:],1):model(g,'cube_column',dict(side=g,end='runefall/deepslate_top_'+str(i)))
   for a in ('deepslate','infested_deepslate'):
    state(a,{'axis='+axis:[m|r for m in choices] for axis,r in [('x',dict(x=90,y=90)),('y',{}),('z',dict(x=90))]})
  else:
   for g in group[1:]:model(g,'cube_all',dict(all=g))
   state(k,{'':choices})
 for ore in 'coal iron copper gold diamond redstone lapis emerald'.split():
  k='deepslate_'+ore+'_ore'
  model(k,'cube_column',dict(side=k,end='runefall/'+k+'_top'))
def build(n):
 src=base/f'World-of-Minecraft-Battle-of-Steve-Kies-26.3-{n}x.zip'
 assert digest(src)+'  '+src.name in (base/'SHA256SUMS').read_text().splitlines()
 tmp=rev/f'ready-{n}.zip';target=out/packcard10.title(n)
 edits={};kept={};stone(n,edits)
 edits.update(redstone10.generate())
 for key in (rev/'finish/list.txt').read_text().splitlines():
  edits[tex+key+'.png']=(rev/'finish'/str(n)/(key+'.png')).read_bytes()
  if key.startswith('item/runefall/cutout/'):
   item=key.rsplit('/',1)[1]
   model=dict(parent='minecraft:item/generated',textures=dict(layer0='minecraft:'+key))
   if item=='hanging_roots':
    model['display']={'firstperson_righthand':dict(rotation=[0,-90,26],translation=[1,0,1.1],scale=[.68]*3)}
   if item=='sculk_vein':
    edits[tex+key+'.png.mcmeta']=encode(dict(animation=dict(frametime=5,interpolate=False)))
   edits[root+'models/item/'+item+'.json']=encode(model)
 for f in (rev/'pulse/icons.txt').read_text().splitlines():
  assert (rev/'pulse'/str(n)/('block' if f=='redstone_torch_off' else 'item')/(f+'.png')).exists()
 layer=rev/'pulse'/str(n)
 for f in layer.rglob('*.png'):
  edits[tex+f.relative_to(layer).as_posix()]=f.read_bytes()
 db=json.loads((rev/'clans/models.json').read_text())
 assert len(db)==61
 tab=['EMF-Modell\tEntwurf']
 for name,info in db.items():
  edits[cem+name+'.jem']=(rev/'clans/cem'/(name+'.jem')).read_bytes()
  tab.append(name+'\t'+info['title'])
 edits['Voelker.tsv']=('\n'.join(tab)+'\n').encode()
 for folder in ['tools','clans']:
  stage=rev/folder/str(n)
  for f in stage.rglob('*.png'):
   k=f.relative_to(stage).as_posix()
   assert k.startswith(tex+'entity/') or k.startswith(tex+'item/runefall/forge/')
   edits[k]=f.read_bytes()
 with ZipFile(src) as z,ZipFile(tmp,'w') as new:
  edits.update(walls10.translations(z))
  models,stats=forge10.meshes(z)
  for t in forge10.TIERS:
   name=t+'_pickaxe'
   k=root+'items/'+name+'.json'
   obj=json.loads(z.read(k))
   obj['model']['cases'][0]['when']+=['ground','fixed','on_shelf','head']
   edits[k]=encode(obj)
   mesh=models[root+'models/item/runefall/'+name+'_hand.json']
   for v,s,y in [('ground',.52,2),('fixed',.81,0),('on_shelf',.84,0),('head',.69,9)]:
    mesh['display'][v]=dict(rotation=[0,0,-38],translation=[0,y,0],scale=[s]*3)
  for k,o in models.items():edits[k]=encode(o)
  edits['Geometrie.tsv']=('Modell\tQuader pre.9\tQuader Vorschau\tEinsatz\n'+''.join('\t'.join(map(str,row))+'\n' for row in stats)).encode()
  cfg=json.loads(z.read('pack.mcmeta'))
  cfg['pack']['description']=packcard10.description(n)
  edits['pack.mcmeta']=encode(cfg)
  txt=z.read('Liesmich.txt').decode()
  heading=packcard10.brand+'\nBy Krynlis'
  txt=heading+f'\n2.0 pre.10  •  Java Edition 26.3  •  {n}×\n\n'+'''Werkstationen, Pflanzen, Symbole und Gemälde wurden überarbeitet.
Alle 51 Gemäldemotive haben neue Bilder. Die Galerie verwendet nur die
vorhandenen Varianten von Java 26.3 und benötigt kein Datenpaket.
Das farblose Runensiegel gilt auch für transparente Blöcke.
Dorfbewohner, Kinder und der fahrende Händler sind animierte Zwerge.
Komparator, Verstärker, Hebel, Fackel und Stolperdrahthaken haben neue Modelle.
Die Schaltzeichen auf dem Komparator zeigen Vergleich (=) und Subtraktion (−).
Voelker.tsv zeigt die Zuordnung der Gegner und Varianten zu ihren Entwürfen.
Geometrie.tsv vergleicht Quaderzahlen für Ausrüstung und Ambosse mit pre.9.
Neue Gesteine und Erze, weichere Flächen für Stein und Tiefenschiefer,
vier Kiesvarianten und die vier Bürstenstufen von seltsamem Kies.

'''+'Diese ZIP enthält'+txt.split('Diese ZIP enthält',1)[1]
  for key in ['Gestaltung.txt','Zauberfarben.txt','Liesmich.txt']:
   content=txt if key=='Liesmich.txt' else z.read(key).decode('utf-8-sig')
   edits[key]=packcard10.rebrand_legacy(content).encode()
  lines=z.read('Texturen.tsv').decode().splitlines()
  manifest={s.split('\t')[0]:s for s in lines[1:] if s.strip()}
  for k,data in edits.items():
   if k.startswith(tex) and k.endswith('.png'):
    w,h=struct.unpack('>II',data[16:24]);short=k[len(tex):]
    if k.startswith(tex+'entity/'):assert z.read(k)[16:24]==data[16:24],k
    manifest[short]=f'{short}\t{w}\t{h}'
  edits['Texturen.tsv']=('\n'.join([lines[0]]+sorted(manifest.values()))+'\n').encode()
  for f in z.infolist():
   if f.filename not in edits:
    new.writestr(f.filename,z.read(f),compress_type=f.compress_type)
    kept[f.filename]=f.CRC
  for k,b in edits.items():new.writestr(k,b,compress_type=ZIP_STORED if k.endswith('.png') else ZIP_DEFLATED)
 with ZipFile(tmp) as z:
  assert len(z.namelist())==len(set(z.namelist()))==len(edits)+len(kept)
  assert z.testzip() is None
  assert all(z.read(k)==b for k,b in edits.items())
  assert all(z.getinfo(k).CRC==v for k,v in kept.items())
  assert sum(k.endswith('.jem') for k in z.namelist())==163
  assert all(tex+t in z.namelist() for t in manifest)
  assert all(k[len(tex):] in manifest for k in z.namelist() if k.startswith(tex) and k.endswith('.png'))
  print(n,len(z.namelist()),'files,',len(edits),'overrides and additions,',len(manifest),'textures',flush=True)
 tmp.replace(target)
 return digest(target)+'  '+target.name
def run(*a):subprocess.run(a,check=True)
if __name__=='__main__':
 out.mkdir(exist_ok=True,parents=True)
 packcard10.build()
 if '--assemble' not in sys.argv:
  redstone10.build()
  run('javac','-encoding','UTF-8','@rev9/cp.args','Quarry.java','Dwarf10.java','ClanSkins.java','Inlay10.java','CheckPets.java')
  run('java','-Xmx1700m','Quarry')
  run('java','Inlay10')
  run(sys.executable,'frontier10.py')
  run('java','@rev9/cp.args','CheckPets','rev10/clans/cem')
  for n in sizes:run('java','@rev9/cp.args','ClanSkins',f'github-pre9/Runefall-26.3-{n}x.zip',f'rev10/clans/{n}')
 run('javac','-encoding','UTF-8','Base.java','BattleOfSteve.java','Finery10.java','Bloom10.java','Wall10.java')
 run('java','-Xmx1400m','Finery10')
 rows=[build(n) for n in sizes]
 (out/'SHA256SUMS').write_text('\n'.join(sorted(rows))+'\n')
 walls10.gallery()
 print('\n'.join(rows))
