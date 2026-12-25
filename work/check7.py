"""Static joint contact and atlas checks for World of Minecraft: Battle of Steve models."""
from menagerie import *
from cem import connected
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
 ok=connected(rig,Model)
 for n in sys.argv[1:]:ok=atlases(n) and ok
 if not ok:sys.exit(1)
 print('OK')
