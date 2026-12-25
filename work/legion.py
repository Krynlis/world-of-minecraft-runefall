"""World of Minecraft: Battle of Steve pre.9. Local-space custom models for the remaining Java 26.3 mobs."""
from pathlib import Path
from collections import defaultdict, Counter
from math import *
import json,os,sys
from cem import Geometry,rr,sides,connected
os.chdir(Path(__file__).parent)
R=Path('rev9')
rig=json.loads((R/'rig.json').read_text())
mapping=json.loads((R/'parts.json').read_text())
textures=dict(row.split() for row in Path('bindings9.tsv').read_text().splitlines())
def family(k):
 if k=='giant':return 'zombie'
 return k.removesuffix('_no_hat')
def key(k):
 if k=='ender_dragon':return 'dragon'
 return k.replace('#','_')
UV=defaultdict(dict)
for row in Path('layout.tsv').read_text().splitlines():
 k,b,i,s,*v=row.split()
 UV[k.removesuffix('#main')][b,int(i),s]=[round(float(x)*1024,3) for x in v]
def areas(k):
 group=[m for m in rig if family(m)==k]
 # Protect surfaces used by other renderers that share the image.
 group+=dict(slime=['slime#outer'],shulker=['shulker_box'],creeper=['creeper_head'],zombie=['zombie_head'],piglin=['piglin_head'],skeleton=['skeleton_skull'],wither_skeleton=['wither_skeleton_skull'],ender_dragon=['dragon_skull']).get(k,[])
 return [q for m in group for q in UV[m].values() if q[0]<q[2] and q[1]<q[3]]
def slots(k):
 rectangles=areas(k)
 for n in (112,96,80,64,48,32,24,16):
  out=[]
  for j in range(1024-n,-1,-n):
   for i in range(1024-n,-1,-n):
    if all(i+n<=x or j+n<=y or i>=u or j>=v for x,y,u,v in rectangles):out.append([i,j,n])
    if len(out)==20:return out
 raise ValueError(k)
assert set(map(family,rig))==set(textures.values())
cells={k:slots(k) for k in sorted(set(textures.values()))}
(R/'cells.json').write_text(json.dumps(cells))
SKIN,SHADE,LIT,IVORY,BRONZE,STEEL,EDGE,LEATHER,EAR,EYE,INK,SHINE,GOLD,GEM,RED,RUNE,HAIR,TOOTH,DARK,ACCENT=range(20)
class Mob(Geometry):
 def __init__(self,k):
  self.k=k;self.age='_baby' in k;self.kind=k.removesuffix('_no_hat').removesuffix('_baby')
  self.rig=rig[k];self.parts={};self.bind={};self.count=0
  self.mp=mapping.get(key(k.removesuffix('_no_hat')),{p.split('/')[-1]:p.split('/')[-1] for p in self.rig['joints'] if p})
 def uv(self,c):
  if isinstance(c,list):return c
  x,y,n=cells[family(self.k)][c]
  return [x+n*.2,y+n*.2,x+n*.8,y+n*.8]
 def ears(self,s,long=False):
  # Three cuts taper toward the ear tips. The inner fold stays under the rim.
  self.box(s*.536,.492,.368,.197,.224,.164,SKIN,(0,11*s,-17*s))
  self.box(s*.626,.428,.355,.175,.146,.119,SKIN,(0,5*s,-31*s))
  self.box(s*.668,.362,.358,.191 if long else .107,.079,.087,LIT,(0,4*s,-42*s))
  self.box(s*.579,.469,.291,.176,.093,.041,EAR,(0,8*s,-28*s))
 def faceted(self,x,y,z,size,metal=GOLD,stone=GEM):
  self.box(x,y,z,size,size,.083,metal,(0,0,45))
  self.box(x,y,z-.048,size*.56,size*.56,.045,stone,(0,0,45))
 def belt(self,orc=False):
  self.start('body')
  d=1.162 if self.kind in ('villager','wandering_trader','witch','evoker','pillager','vindicator','illusioner','zombie_villager') else 1.091
  self.box(0,.82,.5,1.077,.116,d,LEATHER)
  self.box(0,.768,.5,1.099,.022,d+.023,BRONZE)
  self.box(0,.874,.5,1.099,.019,d+.023,BRONZE)
  self.box(0,.822,.476-.5*d,.245,.152,.108,BRONZE)
  self.faceted(0,.821,.417-.5*d,.109,GOLD,RED if orc else GEM)
  self.box(.334,.891,.458-.5*d,.207,.219,.172,LEATHER)
  self.box(.332,.838,.381-.5*d,.229,.092,.057,DARK)
  self.box(.334,.862,.345-.5*d,.048,.036,.027,GOLD)
 def guards(self,metal=STEEL):
  for s,part in ((-1,'right_arm'),(1,'left_arm')):
   self.start(part)
   self.box(0,.77,.5,1.107,.231,1.117,LEATHER)
   for y in (.672,.864):self.box(0,y,.5,1.137,.041,1.161,metal)
   self.box(s*.53,.774,.5,.127,.14,.696,metal)
 def shoulder(self,s,metal=STEEL,spikes=False):
  self.start('left_arm' if s>0 else 'right_arm')
  self.box(s*.108,.083,.50,1.086,.278,1.228,metal)
  self.box(s*.155,-.048,.50,1.014,.089,1.064,EDGE)
  self.box(s*.36,.222,.5,.742,.106,1.162,DARK,(0,0,s*13))
  self.box(s*.63,.168,.50,.119,.122,1.238,BRONZE,(0,0,-s*19))
  if spikes:
   for j in range(2):
    self.box(s*.424,-.131,.27+j*.46,.248,.197,.255,TOOTH,(0,0,s*28))
    self.box(s*.534,-.217,.27+j*.46,.136,.092,.126,IVORY,(0,0,s*27))

 def orc(self):
  k=self.kind;young=self.age;old=k=='zombie_villager';sand=k=='husk';sea=k=='drowned'
  self.start('head',True)
  # Recessed eye sockets and a sloped brow. The lower jaw projects beyond the upper lip.
  self.box(0,.485,.512,.94,.93,.966,SKIN)
  self.box(0,.1,.521,.788,.232,.83,HAIR if not sand else LEATHER)
  self.box(0,.345,.034,.91,.182,.094,DARK)
  self.box(0,.61,-.028,.596,.215,.263,SKIN)
  self.box(0,.808,-.042,.72,.284,.329,SHADE)
  self.box(0,.924,-.157,.421,.123,.179,LIT)
  self.box(0,.708,-.201,.595,.096,.083,INK)
  self.box(0,.856,-.18,.615,.169,.164,SKIN)
  self.box(0,.947,-.06,.53,.107,.253,SHADE)
  self.box(0,.454,-.052,.168,.294,.209,SKIN,(-18,0,0))
  self.box(0,.532,-.17,.267,.122,.168,LIT)
  self.box(0,.508,-.191,.125,.11,.14,SKIN,(-18,0,0))
  self.box(0,.234,-.025,.155,.216,.122,SKIN,(0,0,45))
  for s in (-1,1):
   self.ears(s,True)
   self.box(s*.434,.574,.24,.161,.365,.494,SHADE,(0,s*7,-s*6))
   self.box(s*.312,.514,-.021,.312,.158,.185,SKIN,(0,-s*7,-s*11))
   self.box(s*.247,.359,-.03,.282,.129,.054,INK,(0,0,-s*14))
   self.box(s*.233,.371,-.062,.172 if not young else .197,.065 if not young else .09,.028,EYE,(0,0,-s*14))
   self.box(s*.218,.367,-.078,.034,.052,.016,INK)
   self.box(s*.237,.347,-.083,.022,.021,.014,SHINE)
   self.box(s*.224,.243,-.043,.416,.146,.173,SHADE,(0,s*5,-s*17))
   self.box(s*.227,.222,-.105,.413,.085,.075,LIT,(0,s*3,-s*17))
   self.box(s*.097,.558,-.26,.062,.032,.026,INK,(0,0,s*31))
   self.box(s*.347,.755,-.066,.127,.242,.267,SKIN,(0,s*21,s*8))
   self.box(s*.063,.696,-.244,.086,.055,.034,TOOTH)
   self.box(s*.135,.703,-.238,.049,.043,.039,IVORY)
   # Split, inward-curving lower canines, smaller on young orcs.
   f=.62 if young else 1
   self.box(s*.254,.809,-.226,.141*f,.087,.134*f,BRONZE,(4,0,s*9))
   self.box(s*.263,.79-.069*f,-.25,.109*f,.169*f,.111*f,TOOTH,(12,0,s*9))
   self.box(s*.26,.79-.19*f,-.279,.076*f,.131*f,.079*f,IVORY,(11,0,-s*11))
   self.box(s*.23,.79-.281*f,-.29,.041*f,.084*f,.045*f,IVORY,(4,0,-s*24))
   if not young:self.box(s*.552,.603,.373,.068,.107,.069,GOLD)
  if old:
   # Leave the profession hat and robe layers clear.
   for i in (-1,0,1):self.box(.105*i,.99,-.166,.109,.195-.07*abs(i),.138,HAIR,(12,0,9*i))
  elif sand:
   self.box(0,.07,.45,1.016,.183,1.059,TOOTH)
   self.box(0,.122,.406,1.04,.08,1.027,LEATHER,(0,0,-5))
   self.faceted(0,.129,-.128,.128,BRONZE,GEM)
  elif sea:
   for s in (-1,1):
    for j in range(3):self.box(.42*s,.154+j*.093,.48+j*.123,.152,.531-j*.103,.151,GEM,(-24,0,s*35))
  else:
   self.box(0,.112,.49,1.002,.097,1.016,LEATHER)
   for s in (-1,1):
    self.box(s*.438,.229,.69,.106,.236,.495,HAIR,(12,0,0))
    for j in range(3):self.box(s*(.384-j*.162),.52+.063*j,.947,.201,.692,.141,HAIR,(8,0,s*4))
   self.faceted(0,.113,-.028,.128,BRONZE,RED)
   for j in range(5):self.box(0,-.021,.203+j*.164,.133+.021*j,.216-.025*j,.204,HAIR,(-24,0,0))
   if not young:
    self.box(0,-.116,.553,.179,.106,.227,GOLD)
    self.box(0,-.209,.683,.192,.197,.379,HAIR,(25,0,0))
  self.belt(True)
  self.guards(BRONZE)
  self.shoulder(1,BRONZE if sand else STEEL,not young)
  if k=='giant' or sea:self.shoulder(-1,STEEL,True)
 def town(self):
  k=self.kind;child=self.age;good=k in ('villager','wandering_trader')
  witch=k=='witch';trader=k=='wandering_trader'
  self.start('head')
  for s in (-1,1):
   self.box(.502*s,.54,.369,.126,.226,.159,SKIN,(0,0,-8*s))
   self.box(.543*s,.539,.282,.064,.125,.043,EAR,(0,0,-12*s))
   if not child and (good or witch):self.box(s*.547,.665,.298,.05,.093,.058,GOLD)
   if not child:
    self.box(.225*s,.147,.019,.283,.063,.071,HAIR,(0,0,s*(7 if good else -14)))
    self.box(.409*s,.674,.066,.123,.27,.189,HAIR if good else SHADE,(0,0,8*s))
  if good and not child:
   for s in (-1,1):
    self.box(.207*s,.651,-.06,.245,.093,.187,HAIR,(0,s*13,14*s))
    self.box(.32*s,.728,-.042,.117,.146,.158,HAIR,(0,0,-s*21))
    for j in range(2):self.box(s*(.29-.124*j),.911+.074*j,.056,.195,.234,.259,HAIR,(0,-6*s,9*s))
   self.box(0,1.013,.064,.226,.225,.279,HAIR)
   self.box(0,1.1,.04,.235,.065,.253,GOLD if trader else BRONZE)
   self.box(0,1.168,.059,.167,.116,.169,HAIR)
   if trader:
    self.box(0,.113,.511,1.155,.109,1.138,ACCENT)
    self.faceted(0,.12,-.079,.163,GOLD,GEM)
  if child:
   self.box(0,.052,.232,.215,.147,.278,HAIR,(-23,0,0))
   self.box(.1,.057,.167,.193,.117,.173,HAIR,(10,0,27))
  if witch:
   self.box(0,.076,.497,1.063,.109,1.039,DARK)
   self.faceted(-.157,.092,-.041,.133,GOLD,RUNE)
   self.start('nose')
   self.box(0,.846,-.019,1.086,.352,1.065,SHADE,(9,0,0))
  elif not good:
   if k=='pillager':
    self.box(0,.103,.5,1.078,.152,1.107,LEATHER)
    self.box(.225,.285,-.029,.251,.188,.083,DARK,(0,0,-8))
    self.box(.25,.187,-.035,.051,.294,.051,LEATHER,(0,0,41))
   elif k=='vindicator':
    for j in range(4):self.box(0,-.023,.197+j*.18,.191,.19,.218,HAIR,(-20,0,0))
   else:
    self.box(0,.091,.5,1.024,.072,1.052,BRONZE)
    self.faceted(0,.102,-.043,.12,GOLD,RUNE if k=='illusioner' else GEM)
    for s in (-1,1):self.box(s*.393,.021,.245,.114,.354,.112,GOLD,(0,0,s*13))
  self.belt()
  if not child:
   self.start('arms',index=2 if good or witch else 1)
   for s in (-1,1):
    self.box(s*.409,.5,.5,.168,1.07,1.14,LEATHER)
    self.box(s*.409,.507,-.079,.099,.411,.077,BRONZE)
   if not good and not witch:self.guards()
 def overlay(self):
  # Common tunic pleats follow the active biome or trade overlay.
  self.start('body')
  a,b,u,v=UV[self.k][self.path0,0,'front']
  for s in (-1,1):
   x=(a+u)/2+s*.327*(u-a)
   self.box(.34*s,.922,.07,.124,.347,.241,[x-.052*(u-a),b+.7*(v-b),x+.052*(u-a),b+.99*(v-b)],(0,0,-s*7))

 def undead(self):
  k=self.kind;w=k=='wither_skeleton'
  self.start('head')
  self.box(0,.919,-.012,.669,.173,.181,SHADE)
  for s in (-1,1):
   self.box(.393*s,.704,.079,.151,.322,.292,SKIN,(0,0,9*s))
   for j in range(2):
    self.box((.063+j*.15)*s,.832,-.093,.103,.119,.084,SKIN if w else IVORY)
  if k=='bogged':
   for i in range(3):
    x=.296-i*.264;y=.05*(i%2);z=.186+i*.223
    self.box(x,y-.07,z,.087,.234,.088,IVORY)
    self.box(x,y-.197,z,.292,.112,.309,RED if i!=1 else ACCENT,(7,0,11*i-9))
    self.box(x,y-.248,z,.17,.073,.197,BRONZE)
  elif k in ('parched','stray'):
   self.box(0,.188,.5,1.119,.123,1.158,LEATHER if k=='parched' else STEEL)
   self.box(-.489,.481,.21,.168,.651,.233,LEATHER if k=='parched' else ACCENT,(0,0,-13))
   self.faceted(.354,.139,-.086,.1,BRONZE,RED if k=='parched' else GEM)
  elif w:
   self.crown(5,STEEL,EDGE)
  else:
   self.box(.46,.252,.35,.137,.4,.673,LEATHER,(0,-11,0))
   self.box(.49,.267,.096,.073,.104,.161,BRONZE)
  self.start('body')
  for s in (-1,1):
   for j in range(4):self.box(.233*s,.181+j*.152,-.041,.411,.077,.181,SKIN,(0,0,-s*7))
  self.box(0,.393,-.064,.098,.602,.164,SKIN)
  self.belt();self.guards(EDGE if w else BRONZE)
 def crown(self,count,mat,crest):
  self.box(0,.083,.466,1.075,.136,1.081,mat)
  for i in range(count):
   x=i-(count-1)/2
   self.box(.194*x,-.027,.007,.123,.233+.077*(x==0),.126,crest,(0,0,x*8))
  self.faceted(0,.083,-.108,.135,BRONZE,GEM)
 def pig(self):
  brute=self.kind=='piglin_brute';z=self.kind=='zombified_piglin'
  self.start('head',index=int(self.age))
  for s in (-1,1):
   f=.72 if self.age else 1
   self.box(s*.258,.797,-.102,.125*f,.173,.16,BRONZE if not z else DARK)
   self.box(s*.286,.696,-.169,.107*f,.206,.105,TOOTH,(0,0,s*21))
   self.box(s*.328,.568,-.177,.074*f,.127,.067,IVORY,(0,0,s*8))
  self.box(0,.679,-.123,.443,.241,.077,SKIN)
  for s in (-1,1):self.box(s*.119,.686,-.163,.066,.123,.037,INK,(0,0,s*17))
  if brute:
   self.box(0,.188,.501,1.017,.157,1.053,DARK)
   self.box(-.282,.35,-.042,.239,.23,.073,LEATHER,(0,0,13))
   self.faceted(-.28,.343,-.096,.099,GOLD,INK)
  if z:
   self.box(.395,.252,.019,.163,.467,.112,IVORY,(0,0,-23))
   self.box(.277,.142,.017,.19,.208,.127,TOOTH)
  self.guards(GOLD if not z else BRONZE);self.belt()
  self.shoulder(1,GOLD if brute else BRONZE,brute)
  if brute:self.shoulder(-1,STEEL,True)
 def constructs(self):
  k=self.kind
  if k=='snow_golem':
   self.start('body')
   self.box(0,.105,.499,1.061,.188,1.064,RED)
   self.box(.305,.474,-.051,.183,.706,.126,RED,(0,0,-11))
   self.box(.355,.756,-.074,.211,.085,.134,GOLD,(0,0,-11))
   self.faceted(.223,.102,-.049,.174,BRONZE,GEM)
   for j in range(2):self.box(0,.39+j*.374,-.021,.123,.121,.092,INK,(0,0,45))
   self.start('body_bottom');self.box(0,.35,-.022,.091,.092,.064,INK,(0,0,45))
  elif k=='creaking':
   self.start('head')
   for s in (-1,1):
    for j in range(3):
     self.box(s*(.339+.157*j),-.291-.147*j,.48,.176,.282,.192,HAIR,(0,0,33*s))
    self.box(s*.692,-.638,.477,.123,.196,.137,ACCENT,(-15,0,-s*12))
   self.start('body')
   for j in range(4):
    self.box(.023+.114*j,.209+.151*j,-.029,.11,.41,.153,DARK,(0,0,-17))
   self.faceted(-.149,.222,-.095,.272,HAIR,RUNE)
   for s in (-1,1):
    self.start('right_arm' if s<0 else 'left_arm')
    for j in range(3):self.box((j-1)*.247,1.009,.45,.211,.158,.39,HAIR,(11,0,4*(j-1)))
  else:
   copper=k=='copper_golem'
   self.start('head')
   self.box(0,.145,.49,1.069,.172,1.045,SHADE)
   for s in (-1,1):
    self.box(s*.493,.574,.491,.173,.437,.399,SKIN)
    self.box(s*.563,.571,.493,.102,.267,.245,BRONZE)
    self.box(s*.274,.289,-.029,.419,.101,.144,LIT,(0,0,-s*8))
   self.start('body')
   self.faceted(0,.392,-.016,.246,BRONZE,GEM)
   for s in (-1,1):
    for j in range(2):self.box(s*(.211+.058*j),.421+.098*j,-.019,.271,.066,.077,SKIN,(0,0,-s*32))
    self.start('left_arm' if s>0 else 'right_arm')
    self.box(0,.122,.495,1.255,.283,1.241,SKIN)
    self.box(0,.251,.495,1.286,.051,1.258,SHADE)
    self.box(0,.783,.5,1.105,.106,1.109,BRONZE if copper else STEEL)
    self.box(s*.608,.126,.5,.131,.098,.457,BRONZE)
    self.start('body')
 def spirit(self):
  k=self.kind;v=k=='vex'
  self.start('head')
  for s in (-1,1):
   self.box(s*.514,.418,.464,.239,.158,.29,SKIN,(0,0,-s*36))
   self.box(s*.606,.317,.444,.166,.096,.169,LIT,(0,0,-s*53))
   if v:
    self.box(s*.347,.022,.46,.138,.316,.122,DARK,(0,0,s*24))
    self.box(s*.399,-.143,.45,.077,.146,.091,RED,(0,0,-s*12))
   else:
    self.box(.18*s,.098,.111,.139,.328,.307,LIT,(7,0,s*32))
  self.faceted(0,.172,.003,.149,STEEL if v else GOLD,RED if v else GEM)
  self.start('body');self.box(0,.236,.51,1.19,.198,1.17,DARK if v else GEM)
  self.faceted(0,.26,-.091,.23,BRONZE if v else GOLD,RUNE)
  for s in (-1,1):
   part='left_wing' if s>0 else 'right_wing'
   b=list(self.rig['bounds'][self.path(part)][0]);b[0]-=.12;b[3]+=.12
   self.start(part,local=b)
   self.box(0,.041,.506,1.11,.092,1.026,SHADE)
   for j in range(3):self.box(0,.137+.053*j,.952-.22*j,.937,.349+.106*j,.083,LIT if j==0 else SKIN,(16,0,0))
 def elements(self):
  k=self.kind
  if k=='blaze':
   self.start('head');self.crown(5,DARK,GOLD)
   for s in (-1,1):
    self.box(.44*s,.712,.194,.211,.456,.446,BRONZE,(0,0,-s*21))
    for j in range(2):self.box(s*(.082+.167*j),.816,-.023,.097,.192,.118,RUNE)
   for i in range(12):
    self.start('stick'+str(i+1))
    self.box(0,.212,.499,1.163,.199,1.158,BRONZE)
    self.box(0,.797,.499,1.09,.126,1.099,RED)
    self.box(0,1.018,.5,.671,.244,.658,RUNE)
  elif k=='breeze':
   self.start('head',index=1)
   for s in (-1,1):
    for j in range(4):
     self.box(s*(.42+.061*j),.32+.081*j,.35+.14*j,.189,.154,.779-.082*j,LIT if j%2 else SKIN,(-25,0,-s*18))
   self.faceted(0,.222,.008,.173,EDGE,GEM)
   self.box(0,.044,.52,.71,.199,.765,SHADE,(-9,0,0))
  elif k=='ghast':
   self.start('body')
   for s in (-1,1):
    self.box(s*.438,.067,.407,.138,.187,.648,SHADE,(3,s*12,s*18))
    for j in range(3):self.box(s*(.37+.037*j),.774+j*.087,.02+.11*j,.091,.228,.113,LIT,(10,0,-s*7))
   for j in range(9):
    self.start('tentacle'+str(j+1));self.box(0,.832,.5,1.18,.143,1.18,STEEL)
    self.box(0,1.058,.497,.718,.223,.726,SHADE,(13,0,0))
  elif k=='magma_cube':
   for i in range(8):
    self.start('segment'+str(i+1))
    for s in (-1,1):
     self.box(s*.478,.531,.48,.099,.924,.558,DARK)
     self.box(s*(.392-.038*(i%3)),.496,-.026,.092,.685,.084,RUNE)
  elif k=='slime':
   self.start('body')
   for j in range(3):self.box(.214-j*.157,-.067,.593-j*.111,.177,.27+j*.021,.219,LIT if j%2 else SKIN,(0,0,j*15))
   for s in (-1,1):self.box(s*.457,.785,.219,.213,.282,.339,SKIN,(0,0,-s*16))
  elif k.startswith('sulfur_cube'):
   self.start('cube')
   inner='#' in k
   for j in range(5):
    x=(j-2)*.159
    self.box(x,.044,.436+.13*cos(j*3),.149,.282+.08*sin(j),.193,TOOTH if inner else GOLD,(0,0,9*(j-2)))
   for s in (-1,1):self.box(s*.461,.686,.193,.137,.316,.298,SKIN if inner else BRONZE,(21,0,0))

 def deep(self):
  k=self.kind
  if k=='creeper':
   self.start('head')
   for s in (-1,1):
    for j in range(3):self.box(s*(.339+.085*j),.063-j*.065,.492+j*.126,.124,.236,.192,ACCENT if j%2 else SKIN,(24,0,s*33))
    self.box(.432*s,.773,.18,.196,.366,.377,SHADE,(0,s*8,-s*19))
   self.start('body')
   for j in range(3):self.box(0,.224+.208*j,1.08,.352-.036*j,.193,.351,ACCENT,(24,0,0))
   self.faceted(0,.312,-.024,.213,SHADE,RUNE)
   for i in range(4):
    self.start('leg'+str(i+1))
    for j in (-1,1):self.box(j*.246,.854,-.045,.402,.221,.29,DARK,(16,0,0))
  elif k=='enderman':
   self.start('head')
   for s in (-1,1):
    for j in range(3):self.box(s*(.442+.06*j),.252-.164*j,.51+.068*j,.103,.313-.069*j,.197,DARK if j!=2 else RUNE,(-17,0,s*25))
    self.start('left_arm' if s>0 else 'right_arm')
    for j in range(3):self.box((j-1)*.321,1.012,.351,.271,.102,.473,HAIR,(12,0,3*(j-1)))
    self.box(0,.894,.5,1.16,.037,1.144,RUNE)
    self.start('head')
   self.start('body');self.faceted(0,.25,-.026,.176,STEEL,RUNE)
  elif k=='shulker':
   self.start('lid')
   for s in (-1,1):
    for h in (-1,1):
     self.box(.427*s,.165,.5+.426*h,.176,.354,.173,SHADE)
     self.box(.431*s,.128,.5+.429*h,.179,.119,.182,BRONZE)
   self.box(0,.91,.5,1.016,.103,1.016,DARK)
   self.start('base');self.box(0,.892,.5,1.018,.13,1.018,SHADE)
   self.start('head');self.faceted(0,.183,.017,.163,BRONZE,GEM)
  elif k=='warden':
   self.start('head')
   for s in (-1,1):
    self.box(s*.431,.676,.236,.222,.412,.631,DARK,(0,0,s*17))
    for j in range(3):self.box(s*(.352-.113*j),.89+.016*j,-.015,.082,.231-.05*j,.129,TOOTH,(0,0,-s*16))
    name='right_tendril' if s<0 else 'left_tendril'
    x=list(self.rig['bounds'][self.path(name)][0]);x[2]-=.5;x[5]+=.5
    self.start(name,local=x)
    for j in range(3):
     self.box(s*(.121+.152*j),.469-.093*j,.48,.133,.216,1.37,LIT if j==2 else GEM,(0,0,s*23))
    self.start('head')
   self.start('torso')
   for s in (-1,1):
    for j in range(3):self.box(s*.367,.281+.155*j,.048,.282,.076,.238,TOOTH,(0,0,s*22))
   self.guards(GEM)
  else:
   for j in (1,2,3):
    self.start('head'+str(j))
    self.crown(5 if j==1 else 3,DARK,STEEL)
    self.box(0,.875,-.017,.691,.156,.198,SKIN)
    for s in (-1,1):
     self.box(.33*s,.784,-.113,.088,.286,.129,TOOTH,(0,0,s*13))
     self.box(s*.475,.446,.483,.157,.353,.625,SHADE,(18,0,0))
   self.start('body2')
   for i in range(3):
    self.start('body2',index=i+1)
    for s in (-1,1):self.box(s*.489,.413,.391,.131,1.229,1.259,STEEL,(0,0,-s*22))
 def dragon(self):
  self.start('head',index=1)
  for s in (-1,1):
   for j in range(4):
    self.box(s*(.312+j*.084),.128-.115*j,.545+.189*j,.224-.039*j,.244-.03*j,.441-.03*j,STEEL if j==0 else (DARK if j<3 else RUNE),(30,s*14,s*19))
   self.box(s*.361,.325,.068,.377,.09,.296,STEEL,(0,0,-s*16))
  self.faceted(0,.098,.077,.196,DARK,RUNE)
  self.start('head',index=0)
  for s in (-1,1):
   for j in range(4):
    self.box(s*.438,1.107,.145+.187*j,.109,.417 if not j else .306,.087,TOOTH,(-12,0,-s*7))
  self.start('jaw')
  for s in (-1,1):
   for j in range(3):self.box(s*.348,-.119,.229+j*.198,.088,.382,.078,IVORY,(11,0,0))
   wing='right_wing' if s<0 else 'left_wing'
   self.start(wing)
   for j in range(3):self.box(s*(.411-.149*j),.411,-.069,.084,.813,.867,STEEL if j!=1 else RUNE,(-7,s*31,0))
   self.start(wing+'_tip')
   self.box(s*.483,.517,.249,.137,1.39,1.644,STEEL)
   self.box(s*.526,.436,-.343,.206,.814,1.145,TOOTH,(0,s*-38,0))
   self.start('jaw')
  for part in ('back_left_foot','back_right_foot','front_left_foot','front_right_foot'):
   self.start(part)
   for j in (-1,0,1):self.box(.312*j,.64,-.042,.16,.532,.293,TOOTH,(-9,-11*j,0))
  for j in range(1,18):
   self.start('neck'+str(j) if j<=5 else 'tail'+str(j-5))
   self.box(0,.003,.417,.294,.335,.384,STEEL,(-19,0,0))
   if j%3==0:self.box(0,-.196,.416,.135,.312,.166,RUNE,(-11,0,0))
 def make(self):
  k=self.kind
  if self.k.endswith('_no_hat'):self.overlay()
  elif k in ('zombie','husk','drowned','zombie_villager','giant'):self.orc()
  elif k in ('villager','wandering_trader','witch','evoker','illusioner','pillager','vindicator'):self.town()
  elif k in ('bogged','parched','skeleton','stray','wither_skeleton'):self.undead()
  elif 'piglin' in k:self.pig()
  elif k in ('snow_golem','iron_golem','copper_golem','creaking'):self.constructs()
  elif k in ('vex','allay'):self.spirit()
  elif k in ('creeper','enderman','shulker','warden','wither'):self.deep()
  elif k=='ender_dragon':self.dragon()
  else:self.elements()
  assert self.count and all(p['boxes'] or p['submodels'] for p in self.parts.values()),self.k
  return dict(textureSize=[1024,1024],models=list(self.parts.values()))
def generate():
 dest=R/'cem';dest.mkdir(exist_ok=True)
 index={}
 for k in sorted(rig):
  m=Mob(k)
  obj=m.make();files=[key(k)]
  if k=='sulfur_cube_small#inner':files.append('sulfur_cube_inner_small')
  for f in files:(dest/(f+'.jem')).write_text(json.dumps(obj,separators=(',',':')))
  index[k]=dict(files=files,bind=m.bind,count=m.count,skins=[t for t,v in textures.items() if v==family(k)])
 (R/'index.json').write_text(json.dumps(index))
 print(len(index),'rigs',len(list(dest.glob('*.jem'))),'files',sum(j['count'] for j in index.values()),'shapes')
 if not connected(rig,Mob):raise ValueError('Floating parts')
if __name__=='__main__':generate()
