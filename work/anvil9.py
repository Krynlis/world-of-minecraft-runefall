"""World of Minecraft: Battle of Steve forge. All three original block meshes share the same vanilla state and item references."""
from pathlib import Path
import json,os,itertools
os.chdir(Path(__file__).parent)
names=['anvil','chipped_anvil','damaged_anvil']
root=Path('rev9/models')
def atlas(k):
 u=k%4*4;v=k//4*4
 return [u+.28,v+.28,u+3.72,v+3.72]
def block(stage):
 es=[]
 def cub(x,y,z,X,Y,Z,k,top=None,turn=None):
  assert 0<=x<X<=16 and 0<=y<Y<=16 and 0<=z<Z<=16
  faces={side:dict(texture='#metal',uv=atlas(k)) for side in ('up','down','east','west','south','north')}
  if top=='plate':faces['up']=dict(texture='#plate',uv=[0,0,16,16])
  elif top!=None:faces['up']['uv']=atlas(top)
  part={'from':[x,y,z],'to':[X,Y,Z],'faces':faces}
  if turn:
   axis,angle=turn;part['rotation']=dict(angle=angle,axis=axis,origin=[(x+X)/2,(y+Y)/2,(z+Z)/2])
  es.append(part)
 # Splayed feet, central casting and stepped die.
 cub(2,0,2,14,1.24,14,0,1)
 cub(2.48,1.24,2.52,13.52,1.61,13.48,4,5)
 cub(2.75,1.61,2.81,13.25,2.53,13.19,1,3)
 for side in (0,1):
  x=2.8+side*8.81
  for z in (2.92,11.44):
   cub(x,2.53,z,x+1.57,2.77,z+1.57,6,4)
   cub(x+.32,2.77,z+.32,x+1.25,3.04,z+1.25,4,7)
 cub(3.66,2.53,4.24,12.34,3.38,11.76,9,1)
 cub(4.09,3.38,4.62,11.91,4.27,11.38,1,3)
 cub(4.67,4.27,5.08,11.33,4.8,10.92,6,5)
 cub(5.04,4.8,5.42,10.96,9.21,10.58,0)
 cub(4.81,9.21,4.94,11.19,9.69,11.06,4,5)
 cub(4.47,9.69,4.41,11.53,10.48,11.59,9)
 cub(4.15,10.48,3.66,11.85,11.35,12.06,0)
 cub(4,11.35,2.33,12,12.1,12.36,9)
 # Heel and a progressively narrower pointed horn in the default south direction.
 cub(3.82,12.1,.48,12.18,13.83,11.71,1)
 cub(3.69,13.83,.32,12.31,14.24,11.74,2)
 cub(4.94,12.1,11.71,11.06,14.79,12.61,0,1)
 cub(5.45,12.71,12.61,10.55,15.14,13.36,1,3)
 cub(6.11,13.34,13.36,9.89,15.23,14.21,9,3)
 cub(6.63,13.97,14.21,9.37,15.32,14.98,1,3)
 cub(7.13,14.51,14.98,8.87,15.38,15.61,9,3)
 cub(7.6,14.98,15.61,8.4,15.43,16,3,8)
 # Each damaged edge is cut out of its own strip. No overlapping co-planar faces.
 cub(4.09,14.24,.14,11.91,16,11.57,3,'plate')
 for h in (0,1):
  x=3.48 if h==0 else 11.91
  full=(h==0 and stage<2) or (h==1 and stage==0)
  slices=[(.14,11.57,15.86)] if full else ([(.14,6.1,15.86),(6.1,6.72,15.37),(6.72,7.53,14.76),(7.53,8.32,15.38),(8.32,11.57,15.86)] if h else [(.14,2.21,15.86),(2.21,2.82,15.27),(2.82,3.83,14.53),(3.83,4.86,15.1),(4.86,9.78,15.86),(9.78,11.57,15.05)])
  for a,b,y in slices:cub(x,14.24,a,x+.61,y,b,8 if y==15.86 else 9,3 if y==15.86 else 0)
  def side(a,b,y,Y,z,Z,m,r=None):
   x0,x1=(16-b,16-a) if h else (a,b)
   cub(round(x0,3),y,z,round(x1,3),Y,Z,m,turn=r)
  # Faceted boss, bronze socket, teal centre.
  side(4.55,5.04,5.41,8.59,6.41,9.59,2,('x',45))
  side(4.31,4.55,5.62,8.38,6.62,9.38,5,('x',45))
  side(4.15,4.31,5.95,8.05,6.95,9.05,0,('x',45))
  side(4.03,4.15,6.32,7.68,7.32,8.68,12,('x',45))
  side(3.91,4.03,6.56,7.44,7.56,8.44,13,('x',45))
  side(3.57,3.82,12.42,13.52,.83,11.27,6)
  side(3.45,3.57,12.79,13.14,1.25,10.92,5)
  for z in (1.3,4.29,7.29,10.37):
   side(3.3,3.45,12.62,13.34,z,z+.63,7,('x',45))
 for z in (5.16,10.58):
  cub(5.41,5.05,z,10.59,8.91,z+.26,9)
 # Remove fully hidden axis-aligned end caps.
 for a,b in itertools.permutations(es,2):
  if 'rotation' in a or 'rotation' in b:continue
  for axis,(minus,plus) in enumerate((('west','east'),('down','up'),('north','south'))):
   if all(b['from'][j]<=a['from'][j] and b['to'][j]>=a['to'][j] for j in range(3) if j!=axis):
    if a['from'][axis]==b['to'][axis]:a['faces'].pop(minus,None)
    if a['to'][axis]==b['from'][axis]:a['faces'].pop(plus,None)
 assert all(p['faces'] for p in es)
 return dict(parent='minecraft:block/block',textures=dict(particle='minecraft:block/anvil',metal='minecraft:block/runefall/forge_cast',plate='minecraft:block/'+names[stage]+'_top'),display=dict(gui=dict(rotation=[28,244,0],translation=[0,-.15,0],scale=[.82]*3),fixed=dict(rotation=[0,90,0],scale=[.55]*3),on_shelf=dict(rotation=[0,90,0],scale=[.9]*3)),elements=es)
def generate():
 root.mkdir(parents=True,exist_ok=True)
 for i,k in enumerate(names):
  obj=block(i)
  (root/(k+'.json')).write_text(json.dumps(obj,separators=(',',':')))
  print(k,len(obj['elements']))
if __name__=='__main__':generate()
