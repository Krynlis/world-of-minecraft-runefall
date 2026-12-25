"""Assemble the four complete pre.8 packs with matching interface art."""
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED,ZIP_STORED
import hashlib,os,json,subprocess
from PIL import Image
from io import BytesIO
os.chdir(Path(__file__).parent)
stage=Path('rev8/hud')
src=Path('github-pre7')
out=Path('../outputs')
prefix='assets/minecraft/textures/'
def digest(f):
 with f.open('rb') as r:return hashlib.file_digest(r,'sha256').hexdigest()
def source(n):return src/f'Runefall-26.3-{n}x.zip'
def render():
 subprocess.run(['javac','-encoding','UTF-8','Vellum.java','Desk.java'],check=True)
 for cls in ('Vellum','Desk'):
  subprocess.run(['java','-Xmx1g',cls,source(512),stage],check=True)
def verify_ui(edits):
 assert len(edits)==198
 assert sum(k.startswith(prefix+'gui/container/') for k in edits)==26
 for key,p in edits.items():
  with Image.open(p) as im:
   im.load()
   assert im.getbbox(),key
   if key.startswith(prefix+'gui/container/'):
    w,h={'beacon':(230,219),'generic_54':(176,222),'gamemode_switcher':(125,75),'villager':(276,166),'hopper':(176,133)}.get(p.stem,(195,136) if p.stem.startswith('tab_') else (176,166))
    assert im.getbbox()==(0,0,w*4,h*4),key
    assert im.crop(im.getbbox()).getchannel('A').getextrema()==(255,255),key
   if 'sprites/container/' in key and p.stem in ('lit_progress','burn_progress'):
    assert im.size==((56,56) if p.stem.startswith('lit') else (96,64))
    assert im.getpixel((0,0))[-1]==0 and im.getpixel((im.width//2,im.height//2))[-1]==255
   if p.stem in ('hotbar_selection','frame','slot_frame','window'):assert im.getpixel((im.width//2,im.height//2))[-1]==0
 print(len(edits),'HUD images, layout and alpha OK',flush=True)
def build(n,edits,reference):
 dst=out/f'World of Minecraft - Battle of Steve - {n}x.zip'
 part=stage.parent/f'pack-{n}.zip'
 with ZipFile(source(n)) as z,ZipFile(part,'w') as new:
  cfg=json.loads(z.read('pack.mcmeta'))
  cfg['pack']['description']['extra'][0]['text']='\nJava 26.3  •  Pergament & Tiermodelle  •  2.0 pre.8'
  txt=z.read('Liesmich.txt').decode().replace('Version 2.0 pre.7','Version 2.0 pre.8')
  txt=txt.replace('Siebter Zwischenstand','''Achter Zwischenstand
Alle 26 Inventar- und Werkstattfenster nutzen das Pergament des Rezeptbuchs.
Die Hotbar, das Buch, Meldungen, Schaltflächen, Effektfelder und weitere
HUD-Flächen greifen die gleichen Farben auf. Unter heller Schrift ist das
Pergament abgedunkelt. Die Flamme und der Pfeil der Öfen zeigen den
Fortschritt an. HUD.tsv enthält die Liste der aktualisierten Oberflächen.
Brotanzeige, Fadenkreuz und die kleinen Hover-Ecken bleiben erhalten.

Siebter Zwischenstand''')
  assert 'Achter Zwischenstand' in txt and 'Entity Model Features' in txt
  docs={'pack.mcmeta':json.dumps(cfg,ensure_ascii=False).encode(),'Liesmich.txt':txt.encode(),'HUD.tsv':(stage/'HUD.tsv').read_bytes()}
  expected=set(z.namelist())|set(docs)
  assert set(edits)<=set(z.namelist())
  assert all(z.getinfo(k).CRC==reference.getinfo(k).CRC for k in edits)
  assert all(Image.open(BytesIO(z.read(k))).size==Image.open(p).size for k,p in edits.items())
  same={}
  for f in z.infolist():
   if f.filename not in edits and f.filename not in docs:
    new.writestr(f.filename,z.read(f),compress_type=f.compress_type)
    same[f.filename]=f.CRC
  for k,p in sorted(edits.items()):new.write(p,k,compress_type=ZIP_STORED)
  for k,t in docs.items():new.writestr(k,t,compress_type=ZIP_DEFLATED)
 with ZipFile(part) as z:
  assert len(z.namelist())==len(expected) and set(z.namelist())==expected
  assert z.testzip() is None
  assert all(z.read(k)==f.read_bytes() for k,f in edits.items())
  assert all(z.getinfo(k).CRC==v for k,v in same.items())
  assert sum(k.endswith('.jem') for k in same)==110
  assert all(z.read(k)==v for k,v in docs.items())
 part.replace(dst)
 line=digest(dst)+'  '+source(n).name
 print(line,flush=True)
 return line
if __name__=='__main__':
 sizes=[512,256,128,64]
 hashes=dict(line.split()[::-1] for line in (src/'SHA256SUMS').read_text().splitlines() if line.strip())
 for n in sizes:
  if digest(source(n))!=hashes[source(n).name]:raise ValueError(n)
 out.mkdir(exist_ok=True)
 render()
 edits={prefix+line.split('\t')[1]:stage/(prefix+line.split('\t')[1]) for line in (stage/'HUD.tsv').read_text().splitlines()[1:]}
 verify_ui(edits)
 with ZipFile(source(512)) as reference:rows=[build(n,edits,reference) for n in sizes]
 Path('../SHA256SUMS').write_text('\n'.join(rows)+'\n',encoding='utf-8')
