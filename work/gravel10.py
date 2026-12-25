"""Assemble complete local previews. The published pre.9 archives remain immutable."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED, ZIP_STORED
import hashlib, json, os, subprocess
import packcard10
from PIL import Image,ImageChops,ImageStat
os.chdir(Path(__file__).parent)
stage=Path("rev10")
dst=Path("../outputs/Kiesvorschau")
base=Path("github-pre9")
prefix="assets/minecraft/"
block=prefix+"textures/block/"
def digest(path):
 with path.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def pack(n):
 src=base/f'Runefall-26.3-{n}x.zip'
 assert digest(src)+'  '+src.name in (base/'SHA256SUMS').read_text().splitlines()
 work=stage/str(n)
 names=['gravel']+[f'runefall/gravel_{i}' for i in (1,2,3)]+[f'suspicious_gravel_{i}' for i in range(4)]
 edits={block+k+'.png':(work/(block+k+'.png')).read_bytes() for k in names}
 grid=[Image.open(work/k).convert('RGB') for k in edits]
 assert all(r.size==(n,n) for r in grid) and len({r.tobytes() for r in grid})==8
 # All variants and brush stages use the same toroidal boundary samples.
 strips=[(0,0,n,1),(0,n-1,n,n),(0,0,1,n),(n-1,0,n,n)]
 for t in strips:assert len({r.crop(t).tobytes() for r in grid})==1
 def err(a,b):return sum(ImageStat.Stat(ImageChops.difference(a,b)).mean)/3
 g=grid[0]
 crossing=(err(g.crop(strips[0]),g.crop(strips[1]))+err(g.crop(strips[2]),g.crop(strips[3])))/2
 interior=(err(g.crop((0,0,n-1,n)),g.crop((1,0,n,n)))+err(g.crop((0,0,n,n-1)),g.crop((0,1,n,n))))/2
 assert crossing<interior*1.35,(n,crossing,interior)
 print(n,'edge/interior',round(crossing,2),round(interior,2),'brush', [round(err(grid[4],r),2) for r in grid[5:]],flush=True)
 tmp=stage/f'kies-{n}.zip'
 target=dst/f'World-of-Minecraft-Battle-of-Steve-Kies-26.3-{n}x.zip'
 with ZipFile(src) as z,ZipFile(tmp,'w') as new:
  def put(k,x):edits[k]=json.dumps(x,ensure_ascii=False,separators=(',',':')).encode()
  cfg=json.loads(z.read('pack.mcmeta'))
  cfg['pack']['description']=packcard10.description(n)
  put('pack.mcmeta',cfg)
  state=prefix+'blockstates/gravel.json'
  put(state,{'variants':{'':[{'model':'minecraft:block/'+k} for k in names[:4]]}})
  put(prefix+'models/block/runefall/gravel_3.json',{'parent':'minecraft:block/cube_all','textures':{'all':'minecraft:block/runefall/gravel_3'}})
  manifest=z.read('Texturen.tsv').decode().splitlines()
  manifest.append(f'block/runefall/gravel_3.png\t{n}\t{n}')
  edits['Texturen.tsv']=('\n'.join([manifest[0]]+sorted(manifest[1:]))+'\n').encode()
  txt=z.read('Liesmich.txt').decode().replace('Version 2.0 pre.9','Kiesvorschau für pre.10 auf Basis von 2.0 pre.9')
  txt=txt.replace('Diese ZIP enthält','Vier Kiesvarianten und die vier Bürstenstufen von verdächtigem Kies sind neu.\nAlle anderen Inhalte entsprechen pre.9. Dies ist eine lokale Vorschau.\n\nDiese ZIP enthält')
  for key in ('Gestaltung.txt','Zauberfarben.txt','Liesmich.txt'):
   text=txt if key=='Liesmich.txt' else z.read(key).decode('utf-8-sig')
   edits[key]=packcard10.rebrand_legacy(text).encode()
  edits[prefix+'textures/gui/title/edition.png']=Path('scaled/64/gui/title/edition.png').read_bytes()
  kept={}
  for f in z.infolist():
   if f.filename in edits:continue
   new.writestr(f.filename,z.read(f),compress_type=f.compress_type)
   kept[f.filename]=f.CRC
  for k,data in edits.items():new.writestr(k,data,compress_type=ZIP_STORED if k.endswith('.png') else ZIP_DEFLATED)
 with ZipFile(tmp) as z:
  assert len(z.namelist())==len(set(z.namelist()))==4739 and z.testzip() is None
  assert all(z.read(k)==data for k,data in edits.items())
  assert all(z.getinfo(k).CRC==v for k,v in kept.items())
 tmp.replace(target)
 return digest(target)+'  '+target.name
if __name__=='__main__':
 dst.mkdir(exist_ok=True,parents=True)
 subprocess.run(['javac','-encoding','UTF-8','Ballast.java'],check=True)
 subprocess.run(['java','Ballast'],check=True)
 rows=[pack(n) for n in (64,128,256,512)]
 (dst/'SHA256SUMS').write_text('\n'.join(rows)+'\n')
 print('\n'.join(rows))
