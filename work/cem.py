"""Shared local-coordinate CEM geometry and oriented contact tests."""
from math import *
sides=('North','South','West','East','Up','Down')
directions=dict(zip(sides,['front','back','west','east','top','base']))
def rr(nums):return [round(float(x),4) for x in nums]
class Geometry:
 def path(self,part):
  bone=self.mp[part];paths=[path for path in self.rig['joints'] if path.endswith('/'+bone)]
  assert len(paths)==1,(self.k,part,paths)
  return paths[0]
 def start(self,part,replace=False,index=0,local=None):
  path=self.path(part);self.path0=path
  self.p=self.parts.setdefault(part,dict(part=part,id='rf_'+part,attach=not replace,translate=[0,0,0],boxes=[],submodels=[]))
  self.bind[part]=path
  if local is None:local=self.rig['bounds'][path][index]
  x,y,z,u,v,w=local; self.offset=((x+u)/2,y,z);self.scale=(u-x,v-y,w-z)
  assert min(self.scale)>0,(self.k,part,local)
 def box(self,x,y,z,w,h,d,c,rot=(0,0,0),face=None):
  # Positions are relative to the selected joint's bounds and centred on the block.
  cx,cy,cz=[a+b*v for a,b,v in zip(self.offset,self.scale,(x,y,z))]
  W,H,D=[a*b for a,b in zip(self.scale,(w,h,d))]
  assert min(W,H,D)>.001
  tex={side:self.uv(c) for side in sides}
  if face:tex.update({n:self.uv(v) for n,v in face.items()})
  x,y,z=cx,cy,cz;p=self.p
  self.count+=1
  if any(rot):
   p=dict(id='rf_cut_'+str(self.count),translate=rr((x,y,z)),rotate=rr(rot),boxes=[])
   self.p['submodels'].append(p);x=y=z=0
  coords=rr((x-W/2,y-H/2,z-D/2,W,H,D))
  p['boxes'].append({'coordinates':coords,**{'uv'+s:rr(q) for s,q in tex.items()}})

def axes(rot):
 a,b,c=map(radians,rot)
 A,B,C=cos(a),cos(b),cos(c)
 x,y,z=sin(a),sin(b),sin(c)
 return [(B*C,B*z,-y),(C*y*x-z*A,z*y*x+C*A,B*x),(C*y*A+z*x,z*y*A-C*x,B*A)]
def obb(coords,rot=(0,0,0),shift=(0,0,0)):
 s=tuple(v/2 for v in coords[3:])
 p=tuple(a+b+c for a,b,c in zip(coords[:3],s,shift))
 return p,axes(rot),s
def anchor(b):
 return obb(b[:3]+[a-d for a,d in zip(b[3:],b[:3])])
def dot(a,b):return a[0]*b[0]+a[1]*b[1]+a[2]*b[2]
def cross(a,b):
 x,y,z=a;u,v,w=b
 return (y*w-v*z,z*u-x*w,x*v-y*u)
def touches(r,t):
 p,a,w=r;q,b,h=t
 d=[x-y for x,y in zip(p,q)]
 for axis in a+b+[cross(u,v) for u in a for v in b]:
  if abs(dot(d,axis))>sum(abs(dot(u,axis))*s for u,s in zip(a+b,w+h))+1e-5:return False
 return True
def connected(rig,Model):
 problems=[]
 for k in sorted(rig):
  m=Model(k);m.make()
  for name,part in m.parts.items():
   path=m.path(name);bones=rig[k]['bounds']
   fixed=[anchor(b) for p in bones if (p==path or p.startswith(path+'/') and rig[k]['joints'][p][:6]==[0]*6) for b in bones[p]]
   items=[obb(b['coordinates']) for b in part['boxes']]+[obb(b['coordinates'],sub['rotate'],sub['translate']) for sub in part['submodels'] for b in sub['boxes']]
   if not part['attach']:fixed=[items.pop(0)]
   while True:
    free=[t for t in items if not any(touches(r,t) for r in fixed)]
    if not free or len(items)==len(free):break
    fixed.extend(t for t in items if t not in free)
    items=free
   if free:problems.append((k,name,[tuple(round(v,3) for v in t[0]) for t in free]))
 for p in problems:print(*p)
 return not problems
