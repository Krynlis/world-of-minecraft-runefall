"""Titles and self-contained wall catalogue. The JAR is read only for validation."""
from pathlib import Path
from zipfile import ZipFile
from collections import Counter
import os,json,csv,base64,hashlib,struct,subprocess
import packcard10 as card

here=Path(__file__).resolve().parent
art=here/'midnight'
folder='assets/minecraft/textures/painting/'
special={'fire','wind','earth','water'}
factions={'Allianz','Horde'}
def rows():
 with (art/'scenes.tsv').open(encoding='utf-8',newline='') as f:
  scenes=list(csv.DictReader(f,delimiter='\t'))
 assert len(scenes)==len({s['id'] for s in scenes})==51
 assert {p.stem for p in art.glob('*.png')}=={s['id'] for s in scenes}
 assert all(s['id'] not in special for s in scenes if s['series']!='Jaina')
 for side in factions:
  assert len({s['name'] for s in scenes if s['series']==side})==15
 pairs={s['name'] for s in scenes if s['series']=='Allianz'}&{s['name'] for s in scenes if s['series']=='Horde'}
 assert pairs=={'Pandaren','Dracthyr','Haranir','Irdene'}
 for race in pairs:
  assert len({(s['w'],s['h']) for s in scenes if s['name']==race})==1
 return scenes

def translations(z):
 edits={}
 for lang in ['de_de','en_us']:
  path='assets/minecraft/lang/'+lang+'.json'
  text=json.loads(z.read(path)) if path in z.NameToInfo else {}
  for s in rows():
   key='painting.minecraft.'+s['id']
   side=s['series']
   if lang=='de_de':
    title=s['name']
    if side in factions:title+=' · '+side
    if side=='Jaina':title='Jaina · '+title
    caption=s['caption'] if side!='Jaina' else card.brand
   else:
    title,_,caption=s['en'].partition(' · ')
    if side in factions:title+=' · '+('Horde' if side=='Horde' else 'Alliance')
    if side=='Jaina':title,caption=s['en'],card.brand
    if not caption:caption=card.brand
   if s['id']=='wither':title+=' · Moira Thaurissan'
   text[key+'.title']=title
   if s['id'] not in special|{'wither'}:text[key+'.author']=caption
  edits[path]=json.dumps(text,ensure_ascii=False,sort_keys=True,indent=2).encode()
 return edits

def verify(scenes):
 prefix='data/minecraft/painting_variant/'
 client=Path(os.environ['APPDATA'])/'.minecraft/versions/26.3/26.3.jar'
 with ZipFile(client) as jar:
  variants={Path(k).stem:json.loads(jar.read(k)) for k in jar.namelist() if k.startswith(prefix) and k.endswith('.json')}
  regular=set(json.loads(jar.read('data/minecraft/tags/painting_variant/placeable.json'))['values'])
 assert {s['id'] for s in scenes}==set(variants)
 assert {'minecraft:'+k for k in variants if k not in special}==regular
 for n in (64,128,256,512):
  file=card.output/card.title(n)
  with file.open('rb') as f:sha=hashlib.file_digest(f,'sha256').hexdigest()
  assert sha+'  '+file.name in (card.output/'SHA256SUMS').read_text().splitlines()
  with ZipFile(file) as z:
   assert not any(k.startswith('data/') for k in z.namelist())
   assert {k for k in z.namelist() if k.startswith(folder)}=={folder+k+'.png' for k in set(variants)|{'back'}}
   dicts=[json.loads(z.read('assets/minecraft/lang/'+l+'.json')) for l in ('de_de','en_us')]
   pictures=set()
   manifest={key:(int(w),int(h)) for key,w,h in [line.split('\t') for line in z.read('Texturen.tsv').decode().splitlines()[1:] if line]}
   for s in scenes:
    id=s['id'];v=variants[id]
    assert v['asset_id']=='minecraft:'+id
    assert (int(s['w']),int(s['h']))==(v['width'],v['height'])
    for lang in dicts:
     for field in ('title','author'):
      if field in v:assert lang[v[field]['translate']].strip()
    key=folder+id+'.png'; b=z.read(key)
    assert b==(here/'rev10/finish'/str(n)/'painting'/(id+'.png')).read_bytes()
    w,h=struct.unpack('>II',b[16:24])
    assert manifest['painting/'+id+'.png']==(w,h)
    assert w*v['height']==h*v['width'] and w%v['width']==0
    assert min(n,256)<=w//v['width']<=n,(n,id,w,h)
    pictures.add(hashlib.sha256(b).digest())
   assert len(pictures)==len(variants)
   old=card.archived(card.output.parent/'Archiv/Pre10-vor-Azeroth',n)
   if old.exists():
    with ZipFile(old) as baseline:
     changed={k for k in z.namelist() if k not in baseline.NameToInfo or z.getinfo(k).CRC!=baseline.getinfo(k).CRC}
     expected={folder+k+'.png' for k in variants}|{'assets/minecraft/lang/de_de.json','assets/minecraft/lang/en_us.json','Liesmich.txt','Texturen.tsv'}
     expected.update({'pack.mcmeta','assets/minecraft/textures/gui/title/edition.png','Gestaltung.txt','Zauberfarben.txt'})
     # 64x and 128x already used a full block of pixels, so their indexes can be identical.
     assert changed|{'Texturen.tsv'}==expected,(n,changed^expected)
     assert set(baseline.namelist())<=set(z.namelist())
   print(n,'checked',len(pictures),'unique images,',len(regular),'placeable, no data pack',flush=True)

def gallery():
 scenes=rows()
 verify(scenes)
 commands=[]
 for s in scenes:
  s['command']='/give @s minecraft:painting[minecraft:painting/variant="minecraft:'+s['id']+'"]'
  commands.append(s['command'])
 (here/'rev10/painting-commands.txt').write_text('\n'.join(commands)+'\n',encoding='utf-8')
 top=['changing','fighters','sunset','skull_and_roses','pointer','burning_skull','finding','lowmist','stage','void','courbet','creebet']
 scenes.sort(key=lambda s:top.index(s['id']) if s['id'] in top else 100)
 subprocess.run(['java','-Xmx768m','Wall10',str(card.output/card.title(512))],cwd=here,check=True)
 for s in scenes:
  s['special']=s['id'] in special
  preview=here/'rev10/wall-preview'/(s['id']+'.jpg')
  s['picture']='data:image/jpeg;base64,'+base64.b64encode(preview.read_bytes()).decode()
 html=(here/'walls10.html').read_text(encoding='utf-8')
 html=html.replace('/*SCENES*/[]',json.dumps(scenes,ensure_ascii=False).replace('</','<\\/'))
 (card.output/'Gemaelde.html').write_text(html,encoding='utf-8')
 print('Gallery',Counter(s['series'] for s in scenes))
if __name__=='__main__':
 os.chdir(here)
 gallery()
