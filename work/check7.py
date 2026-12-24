"""Static joint contact and atlas checks for Runefall models."""
from menagerie import *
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
def connected():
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
def atlases(n):
 from PIL import Image,ImageChops,ImageDraw
 from zipfile import ZipFile
 src=ZipFile('github-pre6/Runefall-26.3-'+n+'x.zip')
 masks={};bad=[]
 for name,k in textures.items():
  file='assets/minecraft/textures/'+name+'.png'
  im=Image.open(R/n/file).convert('RGBA')
  before=Image.open(src.open(file)).convert('RGBA')
  assert im.size==before.size
  w,h=im.size
  if (k,w,h) not in masks:
   mask=Image.new('L',im.size);d=ImageDraw.Draw(mask)
   for key in rig:
    if family(key)!=k:continue
    for u,v,x,y in UV[key].values():
     if x>u and y>v:d.rectangle((floor(u*w/1024),floor(v*h/1024),ceil(x*w/1024)-1,ceil(y*h/1024)-1),fill=255)
   masks[k,w,h]=mask
  diff=ImageChops.difference(im,before)
  if diff.getbbox(alpha_only=False) is None:bad.append((name,'no change'))
  if any(ch.getbbox() and ImageChops.multiply(ch,masks[k,w,h]).getbbox() for ch in diff.split()):bad.append((name,'overlap'))
  for i,j,r in cells[k]:
   part=im.crop((floor((i+.2*r)*w/1024),floor((j+.2*r)*h/1024),ceil((i+.8*r)*w/1024),ceil((j+.8*r)*h/1024)))
   if part.getextrema()[3][0]!=255:bad.append((name,i,j,'alpha'))
 print(n,len(textures),'atlases, errors:',len(bad),bad[:6],flush=True)
 return not bad
if __name__=='__main__':
 ok=connected()
 for n in sys.argv[1:]:ok=atlases(n) and ok
 if not ok:sys.exit(1)
 print('OK')
