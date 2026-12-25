"""Offline orthographic catalogue from the actual pack's JEM, model and texture data."""
import os,json,base64,re,math,subprocess
from pathlib import Path
from zipfile import ZipFile
from cem import sides,rr
os.chdir(Path(__file__).parent)
out=Path('../outputs/Pre10-Vorschau')
stage=Path('rev10/show')
stage.mkdir(exist_ok=True,parents=True)
from packcard10 import title
z=ZipFile(out/title(256))
base='assets/minecraft/'
def read(k):return json.loads(z.read(base+k))
data=json.loads(Path('rev10/clans/models.json').read_text())
rig=json.loads(Path('rev9/rig.json').read_text())
skins={};models={};anim={}
def skin(name):
 if name not in skins:
  raw=z.read(base+'textures/'+name+'.png')
  skins[name]=base64.b64encode(raw).decode()
  (stage/(name.replace('/','_')+'.png')).write_bytes(raw)
 return name
def node(p):
 x,y,z,*v=p
 return dict(translate=[x,y,z],rotate=[math.degrees(a) for a in v[:3]],submodels=[])
def actors(k):
 m=data[k]
 pieces=read('optifine/cem/'+k+'.jem')['models']
 root=dict(submodels=[])
 dwarf=k.startswith(('villager','wandering'))
 pose=rig[k]['joints'];nodes={'':root}
 for p in pieces:
  if not dwarf and p['part'] not in ['head','nose','headwear','headwear2']:continue
  name=m['parts'][p['part']]
  if not dwarf and name.count('/')>1 and k=='vex':name='/head'
  if not dwarf and name=='/head':mount=node([0]*6)
  else:mount=node(pose[name])
  if not dwarf and p['part'] in ('headwear','headwear2'):continue
  mount['submodels'].append(p);mount['bone']=p['part']
  nodes[name]=mount
  for frag in p.pop('animations',[]):
   for j,expr in frag.items():
    assert re.fullmatch(r'[0-9.*/+\-(), ]+',(re.sub('limb_speed|limb_swing|age|sin|cos|clamp','',expr)))
    anim.setdefault(k,[]).append('['+json.dumps(j)+','+expr+']')
 for path,n in list(nodes.items())[1:]:
  nodes.get(path.rsplit('/',1)[0],root)['submodels'].append(n)
 models[k]=dict(name=m['title']+(' · Kind' if 'baby' in k else ''),mesh=root,skin=skin(m['skin']),type='Dorf' if dwarf else 'Gegner')
for k in 'villager villager_baby wandering_trader zombie drowned husk pillager vindicator evoker skeleton piglin piglin_brute witch vex illusioner bogged wither_skeleton parched stray zombie_villager zombified_piglin'.split():actors(k)
def gear(k):
 obj=read(k)
 # Flat inventory icons have no side faces. This preview shows the 3D hand models.
 if 'elements' not in obj or 'skin' not in obj.get('textures',{}):return
 mesh=dict(submodels=[])
 for q in obj['elements']:
  x,y,z0=q['from'];X,Y,Z=q['to']
  rot=q.get('rotation',{});ang=rot.get('angle',0)
  p=dict(translate=[(x+X)/2,16-(y+Y)/2,(z0+Z)/2],rotate=[ang*sgn if rot.get('axis')==axis else 0 for axis,sgn in zip('xyz',[-1,1,-1])])
  box=dict(coordinates=[(x-X)/2,(y-Y)/2,(z0-Z)/2,X-x,Y-y,Z-z0])
  for side in sides:box['uv'+side]=rr([a*64 for a in q['faces'][side.lower()]['uv']])
  p['boxes']=[box];mesh['submodels'].append(p)
 name=Path(k).stem.removesuffix('_hand')
 models[name]=dict(name=name.replace('_',' ').title(),mesh=mesh,skin=skin(obj['textures']['skin'].split(':')[-1]),type='Ausrüstung')
for k in z.namelist():
 if k.startswith(base+'models/item/runefall/') and k.endswith('.json'):gear(k[len(base):])
assert len(models)==85
js=Path('portraits7.js').read_text()
a=js.index(' function visit(j)');b=js.index(' if(mesh.guide)')
js=js[:a]+''' function visit(j,point=x=>x,direction=x=>x){
   const position=vec=>point(add(turn(mult(vec,1).map((v,i)=>v*(j.stretch?.[i]??1)),j.rotate||zero),j.translate||zero))
   const normal=vec=>direction(turn(vec,j.rotate||zero))
   for(const box of (j.boxes||[])){
    let [x,y,z,w,h,d]=box.coordinates
    let pt=Array.from({length:8},(_,i)=>position([x+(i&1?w:0),y+(i&2?h:0),z+(i&4?d:0)]))
    objects.push({pt,box,r:normal})
   }
   for(const sub of (j.submodels||[]))visit(sub,position,normal)
 }
''' +js[b:]
js=js.replace('cam(turn(normal,r))','cam(r(normal))')
js+='\nconst tracks={'+','.join(k+':(age,limb_swing,limb_speed)=>['+','.join(samples)+']' for k,samples in anim.items())+'}\n'
js+='''
const {cos,sin}=Math,clamp=(n,a,b)=>Math.max(a,Math.min(n,b))
function preview(k,tex,size,yaw,tilt,time=0,speed=0,mode=false){
 const mesh=JSON.parse(JSON.stringify(models[k].mesh)),swing=time*.59
 let set=new Map(tracks[k]?.(time,swing,speed)||[])
 function pose(p){
   if(p.bone==='left_leg'||p.bone==='right_leg')p.rotate[0]+=speed*cos(swing*.6662)*(p.bone==='left_leg'?37:-37)
   for(let [key,v] of set){
    let [id,axis]=key.split('.')
    if(p.id!==id)continue
    let i='xyz'.indexOf(axis[1])
    if(axis[0]==='r')(p.rotate??=[0,0,0])[i]=v*180/Math.PI
    if(axis[0]==='t')(p.translate??=[0,0,0])[i]=v
    if(axis[0]==='s')(p.stretch??=[1,1,1])[i]=v
   }
   for(let sub of (p.submodels||[]))pose(sub)
 }
 pose(mesh)
 let shape=mode?mesh.submodels.find(o=>o.bone==='head'):mesh
 return portrait(shape,tex,size,size,yaw,tilt,1.08)
}
'''
(stage/'paint.js').write_text(js+'\nmodule.exports=preview')
(stage/'models.json').write_text(json.dumps(models))
(stage/'files.txt').write_text('\n'.join(k.replace('/','_') for k in skins))
html=Path('show10.html').read_text(encoding='utf-8')
(out/'Modelle.html').write_text(html.replace('/*scene*/',js).replace('/*images*/',json.dumps(skins)).replace('/*objects*/',json.dumps(models)),encoding='utf-8')
subprocess.run(['javac','-encoding','UTF-8','Gallery10.java'],check=True)
subprocess.run(['java','Gallery10','prepare'],check=True)
subprocess.run(['node','gallery10.js'],check=True)
subprocess.run(['java','Gallery10'],check=True)
