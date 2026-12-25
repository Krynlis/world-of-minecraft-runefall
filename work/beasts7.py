"""Build the four World of Minecraft: Battle of Steve pre.7 resource packs using a local Java 26.3 installation."""
from pathlib import Path
import hashlib,json,os,sys,subprocess
from zipfile import ZipFile,ZIP_DEFLATED,ZIP_STORED
os.chdir(Path(__file__).parent)
stage=Path('rev7')
out=Path('../outputs')
inputs=Path('github-pre6')
sizes=['512','256','128','64']
def source(n):return inputs/f'Runefall-26.3-{n}x.zip'
def digest(path):
 with path.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def run(*args):subprocess.run(args,check=True)
def classpath(stage):
 mc=Path(os.environ['APPDATA'])/'.minecraft'
 libs=mc/'libraries'
 def newest(folder,pat):
  paths=sorted(folder.glob(pat),key=lambda p:p.stat().st_mtime)
  if not paths:raise FileNotFoundError(pat)
  return paths[-1]
 meta=json.loads((mc/'versions/26.3/26.3.json').read_text())
 cp=[Path('.'),mc/'versions/26.3/26.3.jar']
 for entry in meta['libraries']:
  key=entry.get('downloads',{}).get('artifact',{}).get('path')
  if key and (libs/key).is_file() and 'natives-' not in key:cp.append(libs/key)
 cp+=[newest(mc/'mods',s+'-*-26.3-fabric.jar') for s in ('entity_model_features','entity_texture_features')]
 cp.append(newest(libs/'net/fabricmc/fabric-loader','*/fabric-loader-*.jar'))
 (stage/'cp.args').write_text('-classpath "'+os.pathsep.join(p.as_posix() for p in cp)+'"\n')
def generate():
 classpath(stage)
 run('javac','-encoding','UTF-8','@rev7/cp.args','Rig.java','Coats.java','CheckPets.java')
 def java(*args):run('java','-Xmx1500m','@rev7/cp.args',*args)
 java('Rig')
 run(sys.executable,'menagerie.py')
 java('CheckPets')
 for n in sizes:java('Coats',source(n),stage/n)
 run(sys.executable,'check7.py',*sizes)
def build(n,index,models,table):
 dest=out/f'World of Minecraft - Battle of Steve - {n}x.zip'
 part=stage/f'pack-{n}.zip'
 changes={f'assets/minecraft/textures/{t}.png':(stage/n/f'assets/minecraft/textures/{t}.png') for v in index.values() for t in v['skins']}
 assert len(changes)==244
 with ZipFile(source(n)) as z,ZipFile(part,'w') as new:
  cfg=json.loads(z.read('pack.mcmeta'))
  cfg['pack']['description']['extra'][0]['text']='\nJava 26.3  •  Tiermodelle mit EMF  •  2.0 pre.7'
  txt=z.read('Liesmich.txt').decode().replace('Version 2.0 pre.6','Version 2.0 pre.7')
  txt=txt.replace('Eine Installation der ersten Ausgabe, Mods oder Shader sind nicht erforderlich.',
   'Für die neuen Tiermodelle brauchst du Entity Model Features (EMF) und\nEntity Texture Features (ETF). Ohne diese Mods bleiben die Standardmodelle\nmit den Texturen des Pakets sichtbar. Shader sind optional.')
  txt=txt.replace('Sechster Zwischenstand','''Siebter Zwischenstand
Die Tiere erhalten neue 3D-Formen. Kuh, Mooshroom, Schwein, Katze,
Ozelot, Panda und Eisbär haben neu modellierte Köpfe. Viele weitere
Modelle ergänzen die beweglichen Körperteile, etwa mit Fellbüscheln,
Panzern, Bärten oder Flossen. Die Modelle verwenden die Farben der
jeweiligen Variante. Jungtiere mit eigenem Modell sind separat angepasst.
Die Tabelle Tiermodelle.tsv nennt die Modellteile und Texturpfade.
In der ZIP liegen die Modelle unter assets/minecraft/optifine/cem.
Getestete Dateiformate für Java 26.3, EMF 3.3.17 und ETF 7.2.11.

Sechster Zwischenstand''')
  assert 'Siebter Zwischenstand' in txt and 'Entity Model Features' in txt
  docs={'pack.mcmeta':json.dumps(cfg,ensure_ascii=False),'Liesmich.txt':txt,'Tiermodelle.tsv':table}
  expected=set(z.namelist())|set(models)|set(docs)
  assert set(changes)<=set(z.namelist())
  for inf in z.infolist():
   name=inf.filename
   if name not in changes and name not in docs and name not in models:
    new.writestr(name,z.read(inf),compress_type=inf.compress_type)
  for key,f in sorted(changes.items()):new.write(f,key,compress_type=ZIP_STORED)
  for key,f in sorted(models.items()):new.write(f,key,compress_type=ZIP_DEFLATED)
  for key,t in docs.items():new.writestr(key,t.encode(),compress_type=ZIP_DEFLATED)
 with ZipFile(part) as z:
  assert len(z.namelist())==len(expected) and set(z.namelist())==expected
  assert z.testzip() is None
  assert all(z.read(k)==f.read_bytes() for k,f in (changes|models).items())
  assert json.loads(z.read('pack.mcmeta'))==cfg
 part.replace(dest)
 s=digest(dest)+'  '+source(n).name
 print(s,flush=True)
 return s
if __name__=='__main__':
 stage.mkdir(exist_ok=True)
 out.mkdir(exist_ok=True)
 hashes=dict(line.split()[::-1] for line in (inputs/'SHA256SUMS').read_text().splitlines() if line.strip())
 for n in sizes:
  if digest(source(n))!=hashes[source(n).name]:raise ValueError(source(n))
 if '--assemble' not in sys.argv:generate()
 index=json.loads((stage/'index.json').read_text())
 models={f'assets/minecraft/optifine/cem/{f}.jem':stage/'cem'/(f+'.jem') for val in index.values() for f in val['files']}
 assert len(models)==110 and len(index)==97
 table='Modell\tJEM-Dateien\tGelenke\tElemente\tGrundtexturen\n'
 for key,v in index.items():
  table+=key+'\t'+', '.join(i+'.jem' for i in v['files'])+'\t'+', '.join(v['bind'])+'\t'+str(v['count'])+'\t'+', '.join(t+'.png' for t in v['skins'])+'\n'
 sums=[build(n,index,models,table) for n in sizes]
 Path('../SHA256SUMS').write_text('\n'.join(sums)+'\n',encoding='utf-8')
