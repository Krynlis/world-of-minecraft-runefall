"""Embed the checked pre.9 filenames, contact sheets and evidence in a self-contained offline review."""
from pathlib import Path
import base64, json, os, zipfile, subprocess, sys
os.chdir(Path(__file__).parent)
d=Path('audit9')
out=Path('../outputs')
if '--scan' in sys.argv:
 for script in ('scan','measure','fonts','mobcheck'):
  subprocess.run([sys.executable,d/(script+'.py'),'64','128','256','512'],check=True)
 subprocess.run(['java',d/'Sheets.java'],check=True)
def png(data):return 'data:image/png;base64,'+base64.b64encode(data).decode('ascii')
def load(path):return json.loads(path.read_text(encoding='utf-8'))
sizes=(64,128,256,512)
metrics=[load(d/f'metric{n}.json') for n in sizes]
names=(d/'names.txt').read_text(encoding='utf-8').splitlines()
assert len(names)==4087 and all(set(m)==set(names) for m in metrics)
baseline=load(d/'metric0.json')
assert not baseline.keys()-set(names)
for n in sizes:
 summary=load(d/f'summary{n}.json')
 assert summary['archiveOK'] and summary['inManifest']
 assert not any(summary[k] for k in ('empty','partial','dupeNames','errors','manifestErrors','obsolete','unreadablePaths'))
 assert not load(d/f'uv{n}.json') and not load(d/f'fonts{n}.json')['missing']
 assert not load(d/f'ref{n}.json')['bad']
 assert not any(x[4] for x in load(d/f'checked{n}.json').values())
cards=[];big=set()
for i,line in enumerate(Path('review10.txt').read_text(encoding='utf-8').splitlines(),1):
 cat,title,desc,fix,files=line.split('|')
 art=[]
 for pair in files.split(';'):
  k,label=pair.split('=')
  num=names.index(k+'.png');big.add(num);art.append([num,label])
 eq=all(m[names[art[0][0]]]['rgba']==m[names[art[1][0]]]['rgba'] for m in metrics)
 cards.append(dict(i=i,cat=cat,title=title,desc=desc,fix=fix,art=art,eq=eq,priority=0 if i<=8 else 1 if i<=24 else 2))
assert len(cards)==30
def asset(j,k):
 stats=[m[k] for m in metrics]
 path=d/'small'/(str(j)+'.png')
 return [k,png(path.read_bytes()),[[r['w'],r['h']] for r in stats],k in baseline]
data=dict(cards=cards,atlas=[asset(j,k) for j,k in enumerate(names)],gravel=[])
src=zipfile.ZipFile('github-pre9/Runefall-26.3-128x.zip')
for n in sizes:
 with zipfile.ZipFile(out/f'Kiesvorschau/World-of-Minecraft-Battle-of-Steve-Kies-26.3-{n}x.zip') as z:
  assert len(z.namelist())==4739
  if n==256:
   with zipfile.ZipFile('github-pre9/Runefall-26.3-256x.zip') as old:
    for source in [old,z]:
     ids=['gravel','runefall/gravel_1','runefall/gravel_2','runefall/gravel_3' if source==z else 'gravel']
     data['gravel'].append([png(source.read('assets/minecraft/textures/block/'+k+'.png')) for k in ids])
   data['gravel'].append([png(z.read(f'assets/minecraft/textures/block/suspicious_gravel_{j}.png')) for j in range(4)])
for j in big:
 k=names[j]
 if k.startswith(('block/','item/','gui/sprites/','particle/','entity/','painting/')):
  data['atlas'][j][1]=png(src.read('assets/minecraft/textures/'+k))
template=Path('review10.html').read_text(encoding='utf-8')
f=out/'World of Minecraft - Battle of Steve - Pruefliste pre.10.html'
f.write_text(template.replace('/*DATA*/',json.dumps(data,ensure_ascii=False,separators=(',',':'))),encoding='utf-8')
print(f,len(cards),len(names),len(big),f.stat().st_size)
