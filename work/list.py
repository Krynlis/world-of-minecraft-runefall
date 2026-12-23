from pathlib import Path
import json,os,zipfile,struct,collections
z=zipfile.ZipFile(Path(os.environ["APPDATA"])/'.minecraft/versions/26.3/26.3.jar')
t="assets/minecraft/textures/"
files=sorted(i for i in z.namelist() if i.startswith(t) and i.endswith('.png'))
with open("index.tsv","w",encoding='utf8') as fp:
 for f in files:
  w,h=struct.unpack('>II',z.open(f).read(24)[16:24])
  meta=json.loads(z.read(f+'.mcmeta')) if f+'.mcmeta' in z.namelist() else {}
  print(f[len(t):-4],w,h,int((Path("build")/f).exists()),json.dumps(meta,separators=(',',':')),sep='\t',file=fp)
for f in z.namelist():
 if f.startswith('assets/minecraft/font/') and f.endswith('.json'):
  for p in json.loads(z.read(f))['providers']:
   if p.get('type') in ['minecraft:bitmap','bitmap'] and 'font/' in p['file']:
    name=p['file'].split('/')[-1][:-4]
    Path('cells_'+name+'.txt').write_text('\n'.join(p['chars']),encoding='utf8')
    print(name,len(p['chars']),len(p['chars'][0]))
for f in ['blocks','items']:
 print(z.read("assets/minecraft/atlases/"+f+".json").decode()[:950])

