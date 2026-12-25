"""World of Minecraft: Battle of Steve. Custom dwarves and the border clans. Coordinates relative to the 26.3 bind pose."""
from legion import *
from cem import directions
import menagerie as wild
from contextlib import contextmanager
from zipfile import ZipFile
dest=Path("rev10/clans")
dest.mkdir(exist_ok=True,parents=True)
class Figure(Mob):
 def __init__(self,k):
  super().__init__(k)
  self.anim={}
  if k.endswith('_no_hat'):self.mp=mapping[k.removesuffix('_no_hat')]
 def material(self,n=0,path=None):
  return {s:UV[self.k][path or self.path0,n,d] for s,d in directions.items()}
 def shell(self,part,w,h,d,y=.5,z=.5):
  self.start(part,True)
  self.box(0,y,z,w,h,d,SKIN,face=self.material())
 @contextmanager
 def pivot(self,name,x,y,z):
  parent=self.p
  node=dict(id=name,translate=rr([a+b*c for a,b,c in zip(self.offset,self.scale,(x,y,z))]),boxes=[],submodels=[])
  off=self.offset
  self.offset=(0,0,0)  # boxes inside the pivot are authored in its own local frame
  self.p=node
  yield
  self.p=parent;self.offset=off
  parent['submodels'].append(node)
 def finish(self):
  if self.anim:next(iter(self.parts.values()))['animations']=[{key:v} for key,v in self.anim.items()]
  return dict(textureSize=[1024,1024],models=list(self.parts.values()))
 def cranium(self,c=SKIN):
  # Interlocking sections with genuine diagonal cheek planes and a rounded crown.
  b=self.box
  b(0,.485,.48,.68,.783,.922,c)
  b(0,.475,.511,.963,.685,.597,c)
  b(0,.193,.49,.79,.292,.736,c)
  b(0,.823,.423,.614,.246,.71,c)
  for s in (-1,1):
   b(.345*s,.492,.166,.298,.641,.257,c,(0,40*s,0))
   b(.335*s,.461,.815,.289,.583,.235,c,(0,-41*s,0))
 def dwarfhead(self):
  young=self.age
  # The atlas reserves three 128px UV squares outside every vanilla and profession island.
  x,u,r,t=((480,608,736,0) if young else (0,896,896,288))
  front=[x+5,5,x+123,123]
  braid=[u+5,5,u+123,123]
  hair=[r+68,t+56,r+123,t+123]
  ear=[868,4,988,124] if young else [516,4,636,60]
  nose=[r+5,t+56,r+60,t+123]
  eye=[r+4,t+4,r+124,t+44]
  b=self.box;self.start('head',True)
  # One core and two oblique temples. Sideburns and the upper hairline are UV features.
  b(0,.468,.48,.812,.878,.889,hair,face={'North':front})
  b(0,.041,.486,.675,.132,.737,hair)
  for s in (-1,1):
   b(.394*s,.446,.483,.195,.716,.703,hair,(0,13*s,0),face={'East':ear,'West':ear})
  with self.pivot('rf_eyes',0,.4241,.031):
   b(0,0,0,.808,.192,.014,SKIN,face={'North':eye})
  self.anim['rf_eyes.sy']='1-0.98*clamp((sin(age*0.079+sin(age*0.031)*0.43)-0.994)*240,0,1)'
  if young:
   with self.pivot('rf_curl',0,.106,.264):
    b(.034,-.017,-.082,.302,.173,.299,hair,(-22,0,-15))
   self.anim['rf_curl.rx']='0.05*sin(age*0.14)+0.13*limb_speed*sin(limb_swing*0.9)'
  else:
   # Three connected sections share a pivot by the jaw. The clasp is painted on.
   with self.pivot('rf_beard',0,.716,-.035):
    for s in (-1,1):
     b(s*.219,.115,.065,.267,.347,.245,hair,(-9,0,s*21))
    b(0,.226,-.012,.394,.508,.223,hair,(-11,0,0),face={'North':braid})
   self.anim.update({'rf_beard.rx':'0.033*sin(age*0.095)+0.105*limb_speed*cos(limb_swing*1.3324)','rf_beard.rz':'0.09*limb_speed*sin(limb_swing*0.6662)'})
  self.anim['rf_head.rz']='0.022*sin(age*0.072)+0.037*limb_speed*sin(limb_swing*0.6662)'
  self.anim['rf_head.ty']='0.084*sin(age*0.098)-0.24*limb_speed*sin(limb_swing*1.3324)'
  self.start('nose',True)
  if young:b(0,-.697,.481,.906,.48,1.58,SKIN,face={'North':nose})
  else:b(0,-.365,.627,1.064,.407,.976,SKIN,face={'North':nose})
  self.shell('headwear',1.004,.787,1.006,.384,.5)
  self.shell('headwear2',.85,.89,.86)
 def dwarf(self):
  young=self.age;coat=self.k.endswith('_no_hat')
  if not coat:self.dwarfhead()
  b=self.box
  self.start('body',True)
  b(0,.486,.506,1.141,.963,1.126,ACCENT,face=self.material())
  b(0,.203,.488,1.257,.371,1.181,ACCENT,face=self.material())
  b(0,.764,.497,1.229,.401,1.205,LEATHER,face=self.material())
  b(0,.845,.493,1.346,.162,1.312,LEATHER)
  b(0,.839,-.194,.305,.149,.106,BRONZE)
  self.faceted(0,.84,-.266,.128,GOLD,GEM)
  if not young:
   b(-.403,.887,-.19,.262,.245,.224,LEATHER)
   b(-.402,.832,-.284,.284,.079,.089,BRONZE)
   b(.362,.541,.026,.159,.613,.322,LEATHER,(0,0,19))
   b(.419,.461,-.148,.168,.118,.049,GOLD,(0,0,19))
  self.shell('bodywear',1.157,.808,1.112,.417,.49)
  if young:
   self.start('arms',True,local=[-4,-1,-2,4,2,1])
   b(0,.486,.27,.634,.598,.64,LEATHER,face=self.material(0,'/arms/middlearm_r1'))
   for i,s in enumerate((-1,1)):
    b(s*.384,.369,.536,.299,1.146,.773,ACCENT,(-31,0,s*8),face=self.material(i,'/arms/right_hand'))
    b(s*.142,.527,-.015,.227,.514,.467,SKIN)
  else:
   self.start('arms',True,index=2)
   for s in (-1,1):
    b(.761*s,-.454,.521,.522,1.827,1.157,ACCENT,(0,0,-s*6))
    b(.762*s,-1.147,.496,.561,.674,1.224,LEATHER,(0,0,s*9))
    b(.744*s,-.886,.493,.568,.153,1.248,BRONZE,(0,0,s*9))
    b(.514*s,.417,.429,.793,.931,1.093,ACCENT,(0,0,s*9))
    b(.341*s,.423,.415,.213,1.034,1.175,LEATHER,(0,0,s*9))
    b(.257*s,.419,.411,.069,1.067,1.189,GOLD,(0,0,s*9))
    b(.106*s,.429,.312,.208,.748,.964,SKIN,(0,0,s*8))
    b(.105*s,.182,-.056,.162,.378,.348,LIT,(0,0,s*18))
  for sign,leg in ((-1,'right_leg'),(1,'left_leg')):
   self.start(leg,True)
   b(.118*sign,.358,.51,1.085,.716,1.109,DARK)
   b(.12*sign,.313,.51,1.124,.077,1.147,LEATHER)
   b(.143*sign,.757,.49,1.146,.453,1.213,LEATHER)
   b(.143*sign,.55,.493,1.168,.103,1.284,BRONZE)
   b(.143*sign,.858,.041,1.118,.218,.776,LEATHER,(-8,0,0))
   b(.143*sign,.954,.354,1.157,.092,1.487,DARK)
   b(.143*sign,.721,-.131,.702,.064,.082,DARK)
   b(.143*sign,.721,-.18,.19,.076,.064,GOLD)
   self.anim['rf_'+leg+'.rx']=('' if sign>0 else '-')+'0.115*limb_speed*cos(limb_swing*0.6662)'
  self.anim.update({'rf_arms.rx':'0.035*sin(age*0.098)+0.045*limb_speed*cos(limb_swing*1.3324)','rf_arms.ty':'0.096*sin(age*0.098)-0.18*limb_speed*sin(limb_swing*1.3324)','rf_body.rz':'0.028*limb_speed*sin(limb_swing*0.6662)','rf_body.ty':'0.072*sin(age*0.098)-0.14*limb_speed*sin(limb_swing*1.3324)'})
  # Compact the adult stature without replacing or disabling the parent game joints.
  # The brim and crossed forearms have rotated parents. Offset along their local axes.
  if not young:
   for part,mesh in self.parts.items():
    where=self.bind[part]
    if part.endswith('_leg'):
     for q in mesh['boxes']:
      a=q['coordinates'];a[1]=round(2.5+a[1]*9.5/12,4);a[4]=round(a[4]*9.5/12,4)
     for q in mesh['submodels']:
      q['translate'][1]=round(2.5+q['translate'][1]*9.5/12,4)
      for box in q['boxes']:
       a=box['coordinates'];a[1]=round(a[1]*9.5/12,4);a[4]=round(a[4]*9.5/12,4)
     continue
    ang=self.rig['joints'][where][3]
    dy,dz=2.5*cos(ang),-2.5*sin(ang)
    wide=1.145 if part in ('head','nose','headwear','headwear2') else 1.04
    for q in mesh['boxes']:
     c=q['coordinates'];c[0]*=wide;c[3]*=wide;c[1]+=dy;c[2]+=dz;q['coordinates']=rr(c)
    for q in mesh['submodels']:
     x,y,z=q['translate'];q['translate']=rr((x*wide,y+dy,z+dz))
     for box in q['boxes']:
      c=box['coordinates'];c[0]*=wide;c[3]*=wide;box['coordinates']=rr(c)
  return self.finish()
