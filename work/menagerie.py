"""Runefall pre.7. Procedural CEM geometry in the local coordinates of each animated joint."""
from pathlib import Path
from collections import defaultdict, Counter
import math,json,os,sys,subprocess
from math import *
os.chdir(Path(__file__).parent)
R=Path('rev7')
rig=json.loads((R/'rig.json').read_text())
mapping=json.loads((R/'parts.json').read_text())
textures=dict(row.split() for row in Path('bindings7.tsv').read_text().splitlines())
UV=defaultdict(dict)
for line in Path('layout.tsv').read_text().splitlines():
 k,b,i,s,*uv=line.split()
 if not k.endswith('#main'):continue
 UV[k.split('#')[0]][b,int(i),s]=[round(float(x)*1024,3) for x in uv]
def family(k):
 if k.startswith('trader_llama'):return k[7:]
 if k.startswith('pufferfish'):return 'pufferfish_big'
 if k.startswith('salmon'):return 'salmon'
 return k
def model_id(k):
 return k.replace('pufferfish','puffer_fish').replace('tropical_fish_large','tropical_fish_b').replace('tropical_fish_small','tropical_fish_a')
def slots(k):
 # Reserve swatches only inside unused UV areas. All life stages that share a skin are included.
 occupied=[r for m in rig if family(m)==k for r in UV[m].values() if r[0]<r[2] and r[1]<r[3]]
 for n in (112,96,80,64,48,32,24,16):
  out=[]
  for j in range(1024-n,-1,-n):
   for i in range(1024-n,-1,-n):
    if all(i+n<=x or j+n<=y or i>=u or j>=v for x,y,u,v in occupied):out.append([i,j,n])
    if len(out)==20:return out
 raise ValueError(k)
cells={k:slots(k) for k in sorted(set(textures.values()))}
assert set(cells)==set(map(family,rig))
(R/'cells.json').write_text(json.dumps(cells))
FUR,SHADE,LIGHT,CREAM,NOSE,HORN,TIP,HOOVES,EAR,EYE,INK,SHINE,GOLD,TEAL,RED,FIN,MANE,TUSK,SPOT,LEAF=range(20)
sides=('North','South','West','East','Up','Down')
directions=dict(zip(sides,['front','back','west','east','top','base']))
def rr(nums):return [round(float(x),4) for x in nums]
class Model:
 def __init__(self,k):
  self.k=k;self.age=k.endswith('_baby');self.animal=k.removesuffix('_baby')
  self.rig=rig[k];self.parts={};self.bind={};self.count=0
  self.mp=mapping.get(model_id(k),{p.split('/')[-1]:p.split('/')[-1] for p in self.rig['joints'] if p})
 def uv(self,c):
  if isinstance(c,list):return c
  x,y,n=cells[family(self.k)][c]
  return [x+n*.2,y+n*.2,x+n*.8,y+n*.8]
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
 def skin(self,n=0):return {s:UV[self.k][self.path0,n,di] for s,di in directions.items()}
 def group(self,part):
  return any(q.startswith(self.path(part)+'/') for q in self.rig['joints'])
 def furhead(self,part='head',width=.91,depth=.98,index=0):
  self.start(part,True,index)
  face=self.skin(index)
  # Main painted plane bounded by recessed brow and projecting cheek pieces.
  self.box(0,.485,.512,width,.89,depth,FUR,face=face)
  self.box(0,.049,.52,width*.86,.115,depth*.84,LIGHT,face={'Up':face['Up']})
  self.box(0,.915,.45,width*.82,.145,.71,SHADE)
  for s in (-1,1):
   side='East' if s>0 else 'West'
   self.box(s*width*.485,.59,.42,.099,.52,.67,FUR,(0,-s*5,s*4),face={side:face[side]})
 def ears(self,s,height=.33,wide=.21,px=.38,py=-.042,pz=.53,tilt=16,base=FUR):
  rot=(6,s*6,s*tilt)
  self.box(s*px,py,pz,wide,height,.145,base,rot)
  self.box(s*px,py+.012,pz-.067,wide*.61,height*.67,.04,EAR,rot)
  self.box(s*(px+.054*sin(radians(tilt))),py-height*.41,pz-.017,wide*.64,height*.25,.098,MANE,rot)
 def hoof(self,split=False):
  for part,bone in self.mp.items():
   if 'leg' not in bone or self.path(part) not in self.rig['bounds']:continue
   self.start(part)
   if self.scale[1]<.5:continue
   v=min(.36,.44*self.scale[0]/self.scale[1])
   self.box(0,1-v*.57,.49,1.055,v,1.035,HOOVES)
   self.box(0,1-v*1.04,.5,1.093,min(.078,v*.35),1.065,SHADE)
   if split:
    for s in (-1,1):self.box(s*.256,1-v*.39,-.025,.478,v*.67,.23,HOOVES,(0,-s*4,0))
 def cattle(self):
  k=self.animal;baby=self.age;warm=k=='warm_cow';cold=k=='cold_cow'
  self.furhead(width=.91)
  # Bridge, projecting velvet muzzle, jaw and two low-set nostrils.
  self.box(0,.566,-.006,.30,.248,.18,LIGHT,(-29,0,0))
  self.box(0,.73,-.073,.656,.366,.302,LIGHT)
  self.box(0,.742,-.189,.601,.304,.14,NOSE)
  self.box(0,.755,-.238,.467,.247,.097,NOSE)
  self.box(0,.944,-.082,.54,.11,.262,LIGHT)
  self.box(0,.923,-.221,.45,.022,.037,INK)
  for s in (-1,1):
   self.box(s*.311,.742,-.077,.11,.288,.255,LIGHT,(0,-s*16,0))
   self.box(s*.195,.729,-.274,.12,.066,.048,INK,(0,0,-s*32))
   self.box(s*.224,.692,-.28,.071,.056,.042,HOOVES,(0,0,-s*20))
   self.box(s*.153,.759,-.289,.049,.043,.031,INK,(0,0,-s*22))
   self.ears(s,.18,.37,.584,.283,.45,(-18 if baby else 14),SHADE)
   # Broad Highland horns, upright dairy horns and distinct calves.
   horn=[(.426,.125,.25,.19,.161,-18),(.565,.08,.20,.15,.13,-32),(.68,-.022,.18,.115,.096,-53),(.76,-.157,.159,.079,.062,-69)] if warm else [(.383,.076,.175,.185,.16,-43),(.472,-.04,.17,.126,.117,-61),(.517,-.157,.127,.072,.076,-80)]
   if cold:horn=[(.41,.165,.22,.186,.17,18),(.58,.235,.20,.147,.122,8),(.711,.193,.162,.109,.09,-48),(.761,.09,.13,.057,.062,-76)]
   if baby:horn=[(.364,.039,.159,.162,.13,-48),(.427,-.041,.124,.088,.07,-66)]
   for j,(x,y,w,h,d,angle) in enumerate(horn):
    self.box(s*x,y,.35-j*.022,w,h,d,[HOOVES,HORN,TIP,TUSK][min(j,3)] if j!=len(horn)-1 else TUSK,(0,s*7,s*angle))
   self.box(s*.224,.045,.086,.165,.135,.178,MANE,(4,0,-s*16))
  for j in (-1,0,1):
   self.box(.11*j,.08+.025*(j==0),.043,.145,.19 if not cold else .31,.18,LIGHT if j==0 else FUR,(10,0,j*15))
  # Tail tuft sits on the rump, in the local frame of the body.
  self.start('body')
  if self.age:
   self.box(0,.35,1.016,.087,.57,.07,FUR,(-5,0,0))
   self.box(0,.657,1.04,.148,.207,.096,MANE)
  else:
   self.box(0,1.023,.552,.081,.069,.657,FUR,(5,0,0))
   self.box(0,1.053,.196,.146,.11,.21,MANE,(-6,0,0))
   self.box(0,1.055,.084,.093,.092,.147,SHADE,(7,0,0))
  self.hoof(True)
 def farm(self):
  k=self.animal;pork='pig' in k
  if pork:self.furhead(width=.934)
  else:self.start('head')
  for s in (-1,1):
   if pork:self.ears(s,.27,.25,.359,-.006,.26,26)
   else:self.ears(s,.163,.363,.603,.32,.249,21,SHADE)
  if pork:
   self.box(0,.584,-.007,.337,.211,.218,NOSE,(-22,0,0))
   self.box(0,.683,-.064,.52,.32,.298,NOSE);self.box(0,.695,-.215,.46,.239,.047,EAR)
   for s in (-1,1):self.box(.127*s,.691,-.24,.081,.127,.027,INK)
   self.start('body')
   if self.age:self.box(0,.39,1.03,.12,.19,.13,NOSE)
   else:
    for x,z,w,h in [(.0,.56,.09,.29),(.077,.676,.2,.08),(.153,.57,.07,.19),(.107,.501,.118,.074)]:self.box(x,1.024,z,w,.071,h,EAR)
  else:
   self.box(0,.744,-.06,.53,.313,.189,LIGHT)
   self.box(0,.689,-.17,.239,.116,.085,NOSE)
   for s in (-1,1):self.box(s*.087,.683,-.218,.069,.032,.027,INK,(0,0,-s*24))
   self.box(0,.825,-.157,.22,.027,.037,SHADE)
  self.hoof(True)

 def pets(self):
  k=self.animal;feline=k in ('cat','ocelot')
  if feline:
   self.furhead(width=.951)
   for s in (-1,1):
    self.ears(s,.325,.28,.333,-.064,.592,17,SHADE)
    self.box(s*.115,.708,-.048,.226,.219,.184,LIGHT,(0,-s*7,0))
    for j in (-1,1):self.box(s*.349,.711+j*.051,-.091,.34,.013,.017,CREAM,(0,s*9,s*j*13))
   self.box(0,.58,-.028,.168,.132,.137,FUR,(-21,0,0))
   self.box(0,.621,-.15,.149,.067,.078,EAR)
   self.box(0,.659,-.152,.086,.038,.071,EAR)
   self.box(0,.716,-.146,.017,.106,.027,INK)
  elif k=='rabbit':
   self.start('head')
   for s in (-1,1):
    self.box(s*.127,.724,-.056,.238,.201,.155,CREAM)
    self.box(s*.045,.855,-.094,.082,.135,.091,TUSK)
    self.box(s*.378,.691,-.083,.362,.024,.024,CREAM,(0,s*8,-s*9))
   self.box(0,.64,-.141,.163,.098,.08,EAR)
   self.start('body');self.box(0,.47,1.063,.45,.63,.24,CREAM,(-8,0,0))
  else:
   if k=='wolf' and not self.age:self.start('head',local=rig[self.k]['bounds']['/head/real_head'][0])
   else:self.start('head')
   if k=='fox':
    for s in (-1,1):
     self.box(s*.463,.712,.196,.222,.311,.419,CREAM,(0,s*8,-s*24))
     self.box(s*.486,.602,.34,.235,.293,.48,FUR,(0,s*8,-s*21))
    self.box(0,.736,-.504 if not self.age else -.38,.203,.146,.092,INK)
   else:
    for s in (-1,1):
     for i in range(3):self.box(s*(.446+i*.029),.436+i*.179,.573+i*.198,.238,.333,.295,[LIGHT,FUR,SHADE][i],(14,s*3,-s*(18+6*i)))
    self.start('body')
    if self.age:self.box(0,.48,-.005,1.13,1.09,.22,MANE)
    else:self.box(0,.075,.53,1.112,.21,1.107,MANE)
 def mammals(self):
  k=self.animal
  if k in ('panda','polar_bear'):
   self.furhead(width=.948);dark=k=='panda'
   for s in (-1,1):
    self.box(s*.393,-.025,.505,.249,.279,.265,INK if dark else SHADE,(0,s*9,-s*21))
    self.box(s*.395,-.031,.382,.143,.151,.06,HOOVES if dark else EAR)
   d=.264 if dark else .416
   self.box(0,.56,-d*.21,.362,.28,d*.701,LIGHT,(-20,0,0))
   self.box(0,.739,-d*.396,.504,.411,d,LIGHT)
   self.box(0,.633,-d*.92,.29,.158,.146,INK)
   self.box(0,.822,-d*.91,.035,.224,.03,HOOVES)
   for s in (-1,1):self.box(s*.084,.892,-d*.915,.196,.028,.04,HOOVES,(0,0,-s*12))
  elif k in ('llama','trader_llama'):
   self.start('head',index=0 if self.age else 1)
   for i in range(3):self.box(0,.081+i*.082,.033,.927-i*.13,.09,.116,CREAM if i==0 else LIGHT,(-4,0,0))
   for s in (-1,1):
    self.box(s*.432,.59,.446,.238,.54,.832,LIGHT,(0,s*5,0))
    if k=='trader_llama':self.box(s*.563,.634,.293,.066,.288,.09,TEAL);self.box(s*.56,.774,.291,.078,.067,.137,GOLD)
   self.start('head',index=1 if self.age else 0)
   self.box(0,.38,-.068,.78,.28,.182,NOSE)
   for s in (-1,1):self.box(s*.213,.36,-.16,.144,.123,.082,INK,(0,0,-s*15))
  elif k=='camel':
   self.start('head',index=2)
   self.box(0,.737,.006,.884,.374,.112,LIGHT)
   for s in (-1,1):
    self.box(s*.226,.63,-.044,.192,.075,.04,HOOVES,(0,0,-s*17))
   self.start('head',index=1)
   for s in (-1,1):
    self.box(s*.484,.164,.324,.137,.071,.438,MANE,(10,s*7,12*s))
   if not self.age:
    self.start('hump');self.box(0,-.041,.499,.85,.247,.863,LIGHT);self.box(0,-.172,.51,.507,.163,.548,FUR)
   self.hoof()
  elif k=='goat':
   if self.age:self.start('head')
   else:self.start('nose')
   for s in (-1,0,1):self.box(.14*s,1.074,.159,.155,.38-abs(s)*.115,.162,CREAM,(-16,0,-s*7))
   for h in ('left_horn','right_horn'):
    if self.path(h) not in self.rig['bounds']:continue
    self.start(h)
    self.box(0,.17,.5,1.051,.15,1.068,HORN)
    self.box(0,-.063,.681,.749,.261,.74,TIP,(-18,0,0))
   self.hoof(True)
  elif self.age and k in ('mule','donkey'):
   for ear in ('left_ear','right_ear'):
    self.start(ear)
    self.box(0,.176,.51,1.19,.442,1.11,SHADE)
    self.box(0,-.077,.54,.754,.182,.935,MANE)
    self.box(0,.371,-.06,.628,.69,.195,EAR)
   self.hoof()
  else:
   self.start('head')
   for j in (-1,0,1):self.box(j*.136,-.022,.123,.145,.235 if not j else .149,.354,MANE,(21,0,j*6))
   if not self.age:
    self.start('mouth')
    self.box(0,.59,-.068,1.04,.709,.173,NOSE if k not in ('zombie_horse','skeleton_horse') else SHADE)
    for s in (-1,1):self.box(s*.304,.394,-.161,.16,.135,.043,INK,(0,0,s*23))
   self.start('neck')
   for j in range(5):self.box(0,.008+j*.165,1.076,.617,.231,.488-j*.023,MANE,(17,0,0))
   self.hoof()
 def birds(self):
  k=self.animal
  if k=='bat':
   self.start('head')
   for s in (-1,1):
    self.box(s*.126,.81,-.15,.082,.237,.115,TUSK,(0,0,-s*8))
    self.box(s*.398,.672,.2,.292,.302,.53,MANE,(8,0,-s*24))
   self.box(0,.655,-.042,.49,.262,.312,EAR)
   self.start('body');self.box(0,.421,-.025,.829,.704,.195,LIGHT,(-7,0,0))
  elif k=='parrot':
   self.start('head')
   for j in range(4):self.box(0,-.144-j*.047,.416+j*.194,.236,.52,.294,[GOLD,RED,FIN,MANE][j],(-23-j*7,0,0))
   for s in (-1,1):self.box(s*.468,.671,.431,.167,.416,.642,CREAM,(11,0,0))
   self.start('body');self.box(0,.988,1.14,.499,.824,.319,FIN,(27,0,0))
  else:
   self.start('body' if self.age else 'head')
   for j in range(3):
    self.box(0,-.029-(j%2)*.062,.282+j*.226,.23,.178 if self.age else .249,.242,LIGHT if self.age else RED,(-16,0,0))
   if not self.age:
    self.start('bill');self.box(0,.526,-.068,.809,.566,.243,GOLD,(9,0,0))
    self.start('body')
    for s in (-1,0,1):self.box(s*.117,1.059,.7,.205,.474,.211,[MANE,FIN,SHADE][s+1],(37,0,-s*15))
   else:self.box(0,.617,-.23,.413,.18,.21,GOLD)
 def wild(self):
  k=self.animal
  if k=='sniffer':
   self.start('body',index=0 if self.age else 1)
   for j in range(5):
    for i in (-1,1):
     self.box(i*(.188+.094*sin(j*4)),-.04,.123+.173*j,.213,.17+.048*cos(j),.197,LEAF if j%2 else FIN,(22,i*18,i*31))
   for x,z in [(-.29,.34),(.126,.72)]:
    self.box(x,-.119,z,.046,.258,.032,LEAF)
    for r in (-1,1):self.box(x+r*.064,-.238,z,.117,.072,.077,GOLD,(0,0,22*r))
    self.box(x,-.252,z,.063,.071,.149,RED)
  elif k=='armadillo':
   for part in ('body','cube'):
    self.start(part)
    for j in range(5):
     z=.107+j*.197
     self.box(0,-.005,z,.965,.111,.158,FUR if j%2 else LIGHT)
     for s in (-1,1):self.box(s*.489,.344,z,.109,.745,.162,SHADE if j%2 else FUR,(0,0,-s*8))
  elif k=='strider':
   self.start('body')
   for s in (-1,1):
    for j in range(3):self.box(s*(.486+.037*j),.511+j*.12,.301+.121*j,.095,.417,.093,[MANE,RED,GOLD][j],(10,0,-s*21))
    self.box(s*.366,.802,-.027,.125,.221,.112,HOOVES)
    self.box(s*.367,.837,-.091,.08,.134,.034,RED)
  else:
   self.start('head')
   r=k=='ravager'
   for s in (-1,1):
    self.box(s*.418,.765,.068,.181,.379,.231,HOOVES,(0,0,s*21))
    for j in range(3):
     self.box(s*(.464+.043*j),.649-j*.151,-.015-j*.04,.141-.032*j,.241,.124-.019*j,HORN if j==0 else TUSK,(11,0,s*(19-j*7)))
   if r:
    self.box(0,.137,-.01,1.067,.142,.156,HOOVES)
    self.box(0,.164,-.097,.153,.143,.071,GOLD,(0,0,45))
   else:
    self.start('body')
    for j in range(5):self.box(0,-.045,.14+j*.16,.152,.27-j*.017,.15,MANE,(-22,0,0))

 def insects(self):
  k=self.animal
  if k=='bee':
   self.start('torso')
   # Velvet bands, pollen tufts, and jointed feelers
   for z in (.48,.823):
    self.box(0,.5,z,1.027,1.028,.105,HOOVES)
   for s in (-1,1):
    self.box(s*.305,-.033,.162,.065,.247,.067,HOOVES,(25,0,s*22))
    self.box(s*.357,-.157,.101,.091,.119,.084,MANE)
    self.box(s*.451,.937,.62,.22,.262,.241,GOLD,(0,0,s*14))
  elif k in ('silverfish','endermite'):
   self.start('body1')
   for s in (-1,1):
    self.box(s*.401,.388,-.174,.083,.086,.687,MANE,(-17,-s*22,0))
    self.box(s*(.401+.213/self.scale[0]),.388-.18/self.scale[1],-.45,.083,.17,.178,TEAL if k=='silverfish' else RED)
   for j in (2,3,4):
    self.start('body'+str(j));self.box(0,-.041,.51,.73,.279,.778,SPOT,(12,0,0))
  else:
   self.start('head')
   for s in (-1,1):
    self.box(s*.217,.842,-.092,.236,.253,.309,MANE,(0,s*13,0))
    self.box(s*.19,1.008,-.15,.101,.27,.11,TUSK,(-12,0,-s*16))
    self.box(s*.472,.587,.086,.117,.37,.22,SHADE,(16,0,0))
   self.start('body')
   for j in range(3):self.box(0,.001,.293+j*.21,.774,.112,.147,FUR if j%2 else MANE,(6,0,0))
 def water(self):
  k=self.animal
  if k.startswith('pufferfish'):
   self.start('body')
   for i in range(3):
    for j in range(4):
     a=j*pi/2
     x,y=.524*cos(a),.5+.524*sin(a)
     self.box(x,y,.228+.28*i,.21,.122,.123,TUSK,(0,0,j*90))
     self.box(x*.94,.5+(y-.5)*.94,.228+.28*i,.116,.18,.18,GOLD)
  elif k=='axolotl':
   self.start('head')
   for s in (-1,1):
    for j in (-1,0,1):
     self.box(s*.57,.45+j*.297,.851,.331,.122,.166,EAR,(0,-s*10,s*j*35))
     self.box(s*.696,.45+j*.438,.865,.113,.148,.154,RED,(0,0,s*j*36))
    self.box(s*.382,.745,-.014,.125,.101,.066,EAR)
  elif k=='frog':
   self.start('head',index=1)
   for s in (-1,1):self.box(s*.456,.71,.22,.16,.512,.329,LIGHT,(0,s*9,0))
   self.box(0,.904,.061,.699,.267,.26,CREAM,(-5,0,0))
  elif k in ('guardian','elder_guardian'):
   self.start('body')
   for s in (-1,1):
    self.box(s*.296,.194,-.02,.52,.139,.118,HORN,(0,0,-s*14))
    for j in range(3):self.box(s*(.381-j*.071),.879,-.024,.072,.149,.111,TUSK,(0,0,-s*10))
  elif k=='turtle':
   self.start('body')
   for j in range(3):
    for i in (-1,0,1):
     if self.age:self.box(i*.29,-.035,.187+.311*j,.271,.188,.281,LEAF if i else FIN,(0,0,6*i))
     else:self.box(i*.298,.183+j*.314,1.032,.281,.281,.257 if i else .359,LEAF if i else FIN,(0,7*i,0))
   self.start('head');self.box(0,.769,-.043,.623,.173,.181,CREAM,(11,0,0))
  elif 'nautilus' in k:
   self.start('shell')
   for s in (-1,1):
    for j in range(11):
     t=j*.603;rad=.093+.031*j
     self.box(s*.506,.729+rad*sin(t),.51+rad*.81*cos(t),.075,.114+j*.016,.073,HORN if j%2 else CREAM,(-degrees(t),0,0))
   self.start('body')
   for i in (-1,1):
    for j in range(2):self.box(i*(.43-.155*j),.918,-.08,.089,.37,.357,FIN,(33,0,18*i))
  elif k in ('squid','glow_squid'):
   self.start('body')
   for s in (-1,1):
    for j in range(3):self.box(s*(.461+.06*j),.209+j*.06,.478,.203,.146,.707-j*.15,FIN,(8,0,s*29))
    for j in range(4):self.box(s*.382,.124+.081*j,-.006,.052,.04,.045,TEAL if k.startswith('glow') else LIGHT)
   self.box(0,-.046,.52,.858,.174,.854,FUR)
   self.box(0,-.144,.55,.603,.119,.616,LIGHT)
  elif k=='dolphin':
   self.start('head');self.box(0,.728,.052,.747,.261,.254,CREAM,(8,0,0))
   self.box(0,.028,.213,.728,.218,.526,LIGHT,(0,0,0))
   self.start('body')
   for s in (-1,1):self.box(s*.476,.615,.399,.086,.229,.69,LIGHT,(7,0,0))
  else:
   self.start('head' if k=='cod' or k.startswith('salmon') else 'body')
   for s in (-1,1):
    self.box(.49*s,.396,.238,.14,.194,.143,INK)
    self.box(.566*s,.357,.223,.026,.067,.054,SHINE)
    self.box(.49*s,.66,.688,.18,.397,.106,FIN,(17,0,s*12))
   if k=='tadpole':self.box(0,.52,1.107,.436,.447,.521,SHADE)
   else:
    if k.startswith('salmon'):self.start('body_front')
    elif k=='cod':self.start('body')
    for j in range(3):
     self.box(0,-.06,.311+j*.17,.173,.273-.044*j,.182,FIN,(-18,0,0))
    for s in (-1,1):self.box(s*.485,.661,.507,.098,.125,.991,CREAM)
 def sky(self):
  if self.animal=='phantom':
   self.start('head')
   for s in (-1,1):
    self.box(.422*s,.219,.225,.214,.423,.556,SHADE,(14,0,s*18))
    self.box(.314*s,.954,.031,.077,.429,.117,TUSK,(18,0,-s*19))
  else:
   self.start('body')
   for s in (-1,1):
    self.box(s*.41,.075,.217,.271,.276,.411,CREAM,(12,0,0))
    self.box(s*.27,.002,.093,.233,.185,.217,LIGHT)
    for i in range(3):self.box(s*(.48+i*.043),.43+i*.101,.518+i*.069,.198,.238,.404-i*.05,CREAM,(12,0,-s*21))
 def make(self):
  a=self.animal
  if 'cow' in a or a=='mooshroom':self.cattle()
  elif a in ('pig','cold_pig','sheep'):self.farm()
  elif a in ('wolf','cat','ocelot','rabbit','fox'):self.pets()
  elif a in ('polar_bear','panda','camel','llama','trader_llama','goat','donkey','mule','horse','skeleton_horse','zombie_horse'):self.mammals()
  elif a in ('parrot','chicken','cold_chicken','bat'):self.birds()
  elif a in ('sniffer','armadillo','hoglin','zoglin','ravager','strider'):self.wild()
  elif a in ('spider','cave_spider','bee','silverfish','endermite'):self.insects()
  elif a in ('happy_ghast','phantom'):self.sky()
  else:self.water()
  return dict(textureSize=[1024,1024],models=list(self.parts.values()))
def generate():
 dest=R/'cem';dest.mkdir(exist_ok=True)
 index={}
 for k in sorted(rig):
  m=Model(k);obj=m.make();files=[model_id(k)]
  if k in ('cow','pig','chicken','cow_baby','pig_baby','chicken_baby'):files+=['temperate_'+k]
  if k in ('pig','chicken','chicken_baby','pig_baby'):files+=['warm_'+k]
  if k in ('pig_baby','chicken_baby'):files+=['cold_'+k]
  if k=='camel':files+=['camel_husk']
  for f in files:
   (dest/(f+'.jem')).write_text(json.dumps(obj,separators=(',',':')))
  index[k]=dict(files=files,bind=m.bind,count=m.count,skins=[t for t,v in textures.items() if v==family(k)])
 (R/'index.json').write_text(json.dumps(index))
 print(len(index),'rigs',len(list(dest.glob('*.jem'))),'files',sum(j['count'] for j in index.values()),'shapes')
if __name__=='__main__':generate()
