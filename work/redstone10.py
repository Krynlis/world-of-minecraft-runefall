"""World of Minecraft: Battle of Steve signal devices. Only block and item models, no world logic or custom renderer."""
from pathlib import Path
import math,json,subprocess
from itertools import product
from zipfile import ZipFile
from cem import obb,touches
from math import cos,sin,radians
P=Path('rev10/pulse')
atlas='runefall/pulse/metal'
prefix='assets/minecraft/'
models={}
sides='north south west east up down'.split()
def uv(slot):
 x=4*(slot%4);y=4*(slot//4)
 return [x+.2,y+.2,x+3.8,y+3.8]
def v3(a):return [round(i,5) for i in a]
def start(name,particle,plate=None):
 global current
 tx={'sheet':'minecraft:block/'+atlas,'particle':'minecraft:block/'+particle}
 if plate:tx['face']='minecraft:block/'+plate
 current=dict(parent="minecraft:block/block",ambientocclusion=False,textures=tx,elements=[])
 models['models/block/'+name]=current
def box(a,b,mat,faces=None,turn=None):
 assert all(i<j for i,j in zip(a,b))
 piece={'from':v3(a),'to':v3(b),'faces':{}}
 for side in sides:
  s=(faces or {}).get(side,mat)
  if s is not None:piece['faces'][side]=dict(texture='#face',uv=[0,0,16,16]) if s=='plate' else dict(texture='#sheet',uv=uv(s))
 if turn:
  axis,angle,origin=turn;piece['rotation']=dict(axis=axis,angle=round(angle,4),origin=v3(origin))
 current['elements'].append(piece)
def check():
 # With an off-centre rotation pivot the box centre moves as well.
 for k,m in models.items():
  if not k.startswith('models/block/'):continue
  parts=[]
  for e in m['elements']:
   lo=e['from'];hi=e['to']
   t=e.get('rotation',{});pivot=t.get('origin',[0,0,0])
   r=[t.get('angle',0) if t.get('axis')==a else 0 for a in 'xyz']
   xyz,axes,half=obb([a-b for a,b in zip(lo,pivot)]+[b-a for a,b in zip(lo,hi)],r)
   pos=[pivot[i]+sum(xyz[j]*axes[j][i] for j in range(3)) for i in range(3)]
   parts.append((pos,axes,half))
  found=parts[:1]
  while True:
   more=[p for p in parts if p not in found and any(touches(q,p) for q in found)]
   if not more:break
   found+=more
  assert len(found)==len(parts),(k,'loose part',[(i,x[0]) for i,x in enumerate(parts) if x not in found])
  assert len(parts)<=10
def lamp(x,z,lit,short=False):
 # A single shaft with a gilded socket and a small cut ruby, centred on the signal.
 h=4.14 if short else 5.51
 box([x-.705,2,z-.705],[x+.705,h-.53,z+.705],2,dict(down=None,up=None))
 box([x-1.144,h-.53,z-1.144],[x+1.144,h,z+1.144],1)
 box([x-1.047,h,z-1.047],[x+1.047,h+1.89,z+1.047],5 if lit else 4,dict(down=None))
def board(c,on,minus=False,delay=1,lock=False):
 suffix='_on' if on else ''
 if c:
  name='comparator'+suffix+('_subtract' if minus else '')
  plate=('runefall/pulse/compare_minus' if minus else 'comparator')+suffix
 else:
  name='repeater_'+str(delay)+'tick'+suffix+('_locked' if lock else '')
  plate='repeater'+suffix
 start(name,plate,plate)
 box([0,0,0],[16,2,16],8,dict(up='plate',down=0))
 if c:
  for x in (5,11):lamp(x,12,on)
  lamp(8,3,minus,True)
 else:
  z=5+2*delay
  lamp(8,3,on)
  if lock:
   box([2,2,z-.94],[14,3.98,z+.94],14,{'east':1,'west':1,'up':14,'down':None})
  else:
   box([6.49,2,z-.83],[9.51,2.44,z+.83],1,dict(down=None))
   lamp(8,z,on)
def lever(on):
 # In the 26.3 dispatcher "lever_on" is the unpowered pose in all three mount orientations.
 start('lever' if on else 'lever_on','lever')
 box([4.75,.012,3.95],[11.25,2.42,12.05],6,dict(up=11,down=0))
 box([5.7,1.77,6.51],[10.3,3.91,9.49],0,dict(east=1,west=1,up=0))
 rot=('x',-39 if on else 39,[8,2.95,8])
 box([7.33,2.84,7.33],[8.67,9.51,8.67],9,turn=rot)
 box([6.92,8.48,6.92],[9.08,11.87,9.08],3,dict(up=1),rot)
 box([7.19,11.87,7.19],[8.81,12.41,8.81],5 if on else 4,dict(down=None),rot)
 z=10.63 if on else 5.37
 box([6.7,2.42,z-.531],[9.3,2.79,z+.531],5 if on else 4,dict(down=None))
def torch(wall,on):
 name=('redstone_wall_torch' if wall else 'redstone_torch')+('' if on else '_off')
 start(name,'redstone_torch' if on else 'redstone_torch_off')
 x,y=(.63,3.27) if wall else (8,0)
 turn=('z',-22.5,[x,y,8]) if wall else None
 if wall:box([0,2.42,6.48],[1.44,5.63,9.52],0,{'east':1})
 for width,lo,hi,mat in [(1.74,.81,7.41,2),(2.28,0,1.31,6),(2.57,6.53,7.66,1),(2.281,7.66,10.17,5 if on else 4)]:
  w=width/2
  box([x-w,y+lo,8-w],[x+w,y+hi,8+w],mat,turn=turn)
def hook(attached,on):
 name='tripwire_hook'+('_attached' if attached else '')+('_on' if on else '')
 start(name,'tripwire_hook')
 box([5.69,1,14.31],[10.31,9.51,16],10,dict(north=13 if on else 12))
 box([6.52,4.35,13.07],[9.48,6.69,14.31],1,dict(north=0))
 y=3.35 if on else 4.52 if attached else 6.87
 def rod(p,q,width,depth,mat):
  y0,z0=p;y1,z1=q
  cy=(y0+y1)/2;cz=(z0+z1)/2;l=math.hypot(y0-y1,z0-z1)
  a=math.degrees(math.atan2(y1-y0,z0-z1))
  box([8-width/2,cy-depth/2,cz-l/2],[8+width/2,cy+depth/2,cz+l/2],mat,turn=('x',a,[8,cy,cz]))
 rod((5.49,13.91),(y,10),1.25,1.12,9)
 for x in (6.54,8.72):box([x,y-.49,7.33],[x+.74,y+.49,10.65],1)
 box([7.28,y-.393,9.827],[8.72,y+.393,10.63],9)
 box([7.28,y-.398,7.36],[8.72,y+.398,8.16],9)
 if attached:rod((y,7.93),(1.5 if not on else .5,0),.168,.168,9)
def generate():
 models.clear()
 for on in (False,True):
  lever(on)
  for variant in (False,True):
   board(True,on,variant)
   hook(variant,on)
   torch(variant,on)
   for delay in range(1,5):board(False,on,delay=delay,lock=variant)
 check()
 # Mirror one side so that both indicators point from the sensor to the output.
 for on in ('','_on'):
  tx={k:'minecraft:block/observer_'+k for k in ('front','side','top')}
  tx.update(back='minecraft:block/observer_back'+on,particle='#side')
  faces={side:dict(texture='#'+key,cullface=side,uv=[16,0,0,16] if side=='east' else [0,16,16,0] if side=='up' else [0,0,16,16])
         for side,key in zip(sides,['front','back','side','side','top','top'])}
  models['models/block/observer'+on]=dict(parent='minecraft:block/block',textures=tx,elements=[{'from':[0,0,0],'to':[16,16,16],'faces':faces}])
 # The hand and placed views share the same 3D geometry. GUI icons are rendered from it.
 icons=dict(comparator='comparator',repeater='repeater_3tick',lever='lever_on',redstone_torch='redstone_torch',tripwire_hook='tripwire_hook')
 for name,model in icons.items():
  hand='minecraft:item/'+name;icon='minecraft:item/runefall/pulse/'+name
  models['items/'+name]=dict(model={'type':'minecraft:select','property':'minecraft:display_context','cases':[dict(when='gui',model=dict(type='minecraft:model',model=icon))],'fallback':dict(type='minecraft:model',model=hand)})
  display={}
  for view in ['firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand','fixed','ground','on_shelf']:
   left=-1 if 'left' in view else 1
   flat=name in ['comparator','repeater'];small=name in ['lever','tripwire_hook']
   first=view.startswith('first')
   s=(.55 if flat else .74 if small else .81) if first else (.52 if flat else .64)
   rot=[16 if flat else 0,left*(36 if flat else 66),-left*(9 if flat else 18)]
   shift=[1.6 if first else 0,3.7 if flat else 2,1.2]
   if view in ('ground','fixed','on_shelf'):
    s=.44 if view=='ground' else .79;rot=[28 if flat else 0,164,0];shift=[0,3 if flat else 1.4,0]
   display[view]=dict(rotation=rot,translation=shift,scale=[s]*3)
  models['models/item/'+name]=dict(parent='minecraft:block/'+model,display=display)
  models['models/item/runefall/pulse/'+name]={'gui_light':'front','textures':dict(icon=hand,particle='#icon'),'elements':[{'from':[0,0,7.95],'to':[16,16,8.05],'faces':{'south':{'uv':[0,0,16,16],'texture':'#icon'},'north':{'uv':[16,0,0,16],'texture':'#icon'}}}]}
 return {prefix+k+'.json':json.dumps(v,separators=(',',':')).encode() for k,v in models.items()}
def build():
 P.mkdir(parents=True,exist_ok=True)
 generate()
 (P/'models.json').write_text(json.dumps(models))
 for cmd in [['javac','-encoding','UTF-8','Pulse10.java','SignalProof.java'],['java','Pulse10'],['java','SignalProof','data'],['node','pulse10.js'],['java','Pulse10','icons'],['java','SignalProof']]:
  subprocess.run(cmd,check=True)
if __name__=='__main__':build()
