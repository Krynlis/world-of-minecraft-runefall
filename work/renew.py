"""Build the four World of Minecraft: Battle of Steve pre.6 packages using unmodified pre.5 archives as inputs."""
from pathlib import Path
import hashlib,subprocess,sys,struct,json,os
from zipfile import ZipFile,ZIP_DEFLATED
import argparse
ROOT=Path(__file__).resolve().parent
os.chdir(ROOT)
stage=Path("rev6")
out=ROOT.parent/'outputs'
prefix='assets/minecraft/textures/'
sizes=(512,256,128,64)
def source(n):return Path('github-pre5')/f'Runefall-26.3-{n}x.zip'
def checksum(p):
 with p.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def render():
 stage.mkdir(exist_ok=True)
 classes='Urgent Renew Fauna Faces Layers Treasures Timber Insignia Focus Scale6'
 subprocess.run(['javac','-encoding','UTF-8',*[x+'.java' for x in classes.split()]],check=True)
 for cls in 'Renew Faces Layers Treasures Timber Insignia Focus'.split():
  subprocess.run(['java','-Xmx1500m',cls,source(512),stage/'master'],check=True)
  if cls=='Faces':subprocess.run([sys.executable,'mobcheck.py','0'],check=True)
def build(n):
 inputs=source(n);root=stage/str(n)
 assert checksum(inputs) in (inputs.parent/'SHA256SUMS').read_text()
 subprocess.run(['java','-Djava.util.concurrent.ForkJoinPool.common.parallelism=4','-Xmx1500m','Scale6',inputs,stage/'master',root,str(n)],check=True)
 result=stage/f'build-{n}.zip';target=out/f'World of Minecraft - Battle of Steve - {n}x.zip'
 edits={f.relative_to(stage/'master').as_posix():root/f.relative_to(stage/'master') for f in (stage/'master').rglob('*') if f.is_file()}
 with ZipFile(inputs) as old,ZipFile(result,'w',allowZip64=True) as new:
  def read(k):return old.read(k).decode('utf-8-sig')
  def text(k,s):new.writestr(k,s,compress_type=ZIP_DEFLATED)
  data=json.loads(read('pack.mcmeta'))
  data['pack']['description']['extra'][0]['text']='\nJava 26.3  •  World of Minecraft: Battle of Steve  •  2.0 pre.6'
  text('pack.mcmeta',json.dumps(data,ensure_ascii=False))
  notes=read('Liesmich.txt').replace('Version 2.0 pre.5','Version 2.0 pre.6')
  notes=notes.replace('Fünfter Zwischenstand','''Sechster Zwischenstand
Die 30 Punkte der Prüfliste sind überarbeitet. Hinzu kommen ein feineres
Fadenkreuz und vier kurze goldene Ecken als Inventarmarkierung. Schafe und
Lämmer erhalten eine eigene Schnauze mit separater färbbarer Wolle.
Neue Details für Gerüst, Steinsäge, Glocke, Endkristall und Verzauberungsbuch.
Das Kuchensymbol zeigt eine Torte mit Erdbeeren und Sahneguss.
Die Datei Aenderungen.tsv ordnet die angepassten Texturen den Prüfpunkten zu.

Fünfter Zwischenstand''')
  text('Liesmich.txt',notes)
  prompts='\n'.join(Path(k+'6.txt').read_text(encoding='utf-8-sig') for k in ('loot','relic','waste'))
  text('Gestaltung.txt',read('Gestaltung.txt')+'\nRunefall pre.6\n'+prompts)
  table=read('Texturen.tsv').splitlines()
  rows={s.split('\t')[0]:s for s in table[1:] if s.strip()}
  labels={}
  for f in stage.glob('*.tsv'):
   for s in f.read_text().splitlines():
    step,k=s.split('\t');labels[k if k.endswith('.mcmeta') else k+'.png']=int(step)
  assert set(labels.values())==set(range(1,39))
  for k,f in edits.items():
   key=k[len(prefix):]
   if k.endswith('.png'):
    with f.open('rb') as fp:w,h=struct.unpack('>II',fp.read(24)[16:])
    if key.startswith(('item/','block/')):assert w==n and h%n==0
    assert key in labels,key
    rows[key]=f'{key}\t{w}\t{h}'
   elif key not in labels:labels[key]=labels[key.removesuffix('.mcmeta')]
  text('Aenderungen.tsv','Punkt\tTextur\n'+''.join(f'{v}\t{k}\n' for k,v in sorted(labels.items(),key=lambda x:(x[1],x[0]))))
  text('Texturen.tsv',table[0]+'\n'+'\n'.join(rows[k] for k in sorted(rows))+'\n')
  for oi in old.infolist():
   k=oi.filename
   if k in ('pack.mcmeta','Liesmich.txt','Texturen.tsv','Gestaltung.txt','Aenderungen.tsv') or k in edits:continue
   new.writestr(k,old.read(oi),compress_type=oi.compress_type)
  for k,f in sorted(edits.items()):new.write(f,k)
 with ZipFile(result) as z:
  assert len(z.namelist())==len(set(z.namelist()))
  assert all(z.read(k)==f.read_bytes() for k,f in edits.items())
 result.replace(target)
 digest=checksum(target)
 print(n,len(edits),digest,flush=True)
 return digest+'  '+inputs.name
if __name__=='__main__':
 parser=argparse.ArgumentParser()
 parser.add_argument('--assemble',action='store_true')
 args=parser.parse_args()
 out.mkdir(exist_ok=True)
 if not args.assemble:render()
 checks=[build(n) for n in sizes]
 (ROOT.parent/'SHA256SUMS').write_text('\n'.join(checks)+'\n',encoding='utf-8')
