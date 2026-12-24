"""Low-element 3D models. Surface relief is encoded in the seven shared tool atlases."""
import toolsmith as old,anvil9
from toolsmith import *
from cem import touches,obb
class Simple(Mesh):
 def haft(self,top,grip=5.8,low=0,diam=1.04):
  self.box(0,(low+top)/2,diam,top-low,diam*.96,OAK if self.tier!='netherite' else DARK)
  self.box(0,grip*.5+.42,diam+.24,grip-.64,diam+.21,GRIP)
  self.box(0,low+.22,diam+.48,.67,diam+.43,self.trim)
 def hub(self,y):
  self.box(0,y,2.4,2.62,2.12,self.trim)
  self.box(0,y,1.52,1.52,2.29,JEWEL,45)
 def tine(self,s,y,hoe=False):
  p=[(.82,y),(3.48,y-.09),(5.73,y-1.11),(7.41,y-3.04)]
  if hoe:p=[(.76,y),(3.37,y-.15),(5.54,y-1.55),(6.51,y-4.25)]
  for i,(a,b) in enumerate(zip(p,p[1:])):
   self.line((s*a[0],a[1]),(s*b[0],b[1]),[2,1.43,.68][i],[1.73,1.22,.59][i],HEAD,top=EDGE,joint=.19)
 def pickaxe(self):
  self.haft(13.45);self.hub(13.43)
  for s in (-1,1):self.tine(s,13.43)
 def hoe(self):
  self.haft(13.36);self.hub(13.2);self.tine(-1,13.29,True)
  self.box(1.76,13.25,2.26,1.32,1.47,HEAD,top=EDGE)
 def axe(self):
  self.haft(13.6);self.hub(13)
  self.box(.09,13.02,6.51,1.88,1.75,HEAD,top=EDGE)
  self.box(-3.67,12.83,2.91,3.98,1.44,HEAD,-15,top=EDGE)
  self.box(-4.94,12.28,1.86,6.14,1.19,HEAD,-7,top=EDGE)
  self.box(-5.84,12.39,.62,5.32,.78,EDGE,-7)
  self.box(-4.83,9.54,1.53,1.58,.89,HEAD,-38)
 def shovel(self):
  self.haft(12)
  self.box(0,12.97,5.18,3.5,1.11,HEAD,side=EDGE)
  self.box(0,14.04,3.67,3.67,.95,HEAD,45,side=EDGE,top=EDGE)
  self.box(0,12.48,1.26,3.82,1.46,SHADE)
  self.box(0,11.21,2.24,.76,1.92,self.trim)
  self.box(0,12.71,1.22,1.22,1.59,JEWEL,45)
 def point(self,y,h,w):
  self.box(0,y+h*.338,w,h*.693,1.04,HEAD,side=EDGE)
  self.box(0,y+h*.77,w*.68,h*.204,.87,HEAD,side=EDGE)
  self.box(0,y+h*.87,w*.485,w*.485,.73,EDGE,45)
  self.box(0,y+h*.345,w*.161,h*.644,1.092,SHADE)
 def sword(self):
  self.haft(5.62,5,.05,.96);self.point(5.65,13.68,2.51)
  for s in (-1,1):
   self.line((0,5.61),(2.33*s,5.26),.81,1.641,self.trim,z=s*.013)
   self.line((2.29*s,5.26),(3.49*s,6.18),.696,1.42,self.trim)
  self.box(0,5.66,1.69,1.69,1.89,JEWEL,45)
 def spear(self):
  self.haft(18.14,9.62,-9.41,.84);self.point(18.06,8.71,2.28)
  for s in (-1,1):self.line((.42*s,18.05),(1.96*s,20.44),.425,1.17,self.trim,z=s*.012)
  self.box(0,18.24,1.62,1.62,1.77,JEWEL,45)
 def mace(self):
  self.haft(12);b=self.box
  b(0,13,4.92,4.92,4.92,DARK)
  for i in [-1,1]:
   b(0,13+2.35*i,5.35,.74,5.35,self.trim)
   b(0,13,2.49,2.49,5.04,JEWEL,45) if i==1 else b(0,13,5.04,2.49,2.49,JEWEL,45,axis='x')
  b(0,15.92,2.46,.75,2.46,STEEL)
 def shears(self):
  for s in [-1,1]:
   loop=[(.79,5.61),(3.58,6.03),(3.78,2.68),(.84,2.32),(.79,5.61)]
   for j,(p,q) in enumerate(zip(loop,loop[1:])):
    self.line((s*p[0],p[1]),(s*q[0],q[1]),.76,.91+j*.031,GRIP if j==0 else RED,joint=.49)
   self.line((1.71*s,5.78),(-.74*s,9.53),1.08,.61,STEEL,s*.336)
   self.line((-.58*s,9.18),(-2.87*s,14.44),1.39,.68,HEAD,s*.36,top=EDGE)
  self.box(0,8.39,1.33,1.33,1.59,BRONZE,45)
 def flint_and_steel(self):
  chain=[(-2.09,5.87),(-4.57,6.45),(-4.49,11.62),(.89,11.87),(1.49,9.33),(.21,9.48)]
  for i,(a,b) in enumerate(zip(chain,chain[1:])):self.line(a,b,1.18,1.57+i*.04,GRIP if i==1 else STEEL,top=EDGE,joint=.55)
  self.box(1.21,6.47,4.56,4.46,2.29,DARK,-28)
  self.box(1.31,5.83,5.11,.57,2.38,BRONZE,-18)
  self.box(1.54,5.92,1.07,1.07,2.52,EMBER,45)
 def brush(self,stage):
  self.haft(10)
  self.box(0,10.48,3.72,2.12,1.96,HEAD,top=EDGE)
  self.box(0,10.51,1.08,1.08,2.11,JEWEL,45)
  bend=(0,.37,1.28,-.43)[stage]
  for j in [-1,0,1]:
   self.line((j*1.14,11.39),(j*1.61+bend,15.63-.29*abs(j)-.38*abs(bend)),1.54,1.69-abs(j)*.25,CORD if j else BONE)
 def rod(self,cast):
  self.haft(8.15,5.23,diam=.84)
  p=[(0,8),(-1.12,13.1),(-3.82,17.29),(-6.48,18.55)]
  for i,(a,b) in enumerate(zip(p,p[1:])):self.line(a,b,.77-.19*i,.76-.17*i,OAK,top=BRONZE,joint=.18)
  if self.kind=='fishing_rod':self.box(.72,6.64,1.85,1.85,2.17,STEEL,45)
  if cast:return
  x=-6.43;b=self.box
  b(x,14.81,.18,7.44,.19,CORD)
  if self.kind=='fishing_rod':
   b(x,11.79,1.21,.95,1.28,BONE);b(x,11.18,1.18,.61,1.25,RED)
   self.line((x,10.97),(x,9.32),.25,.25,STEEL)
   self.line((x,9.32),(x+.79,9.6),.25,.32,STEEL)
  elif self.kind=='carrot_on_a_stick':
   for j in range(3):b(x,10.46-j*1.11,2.03-j*.63,1.16,1.88-j*.54,EMBER)
   b(x,11.69,1.31,1.42,1.28,LEAF,31)
  else:
   b(x,9.51,1.07,2.46,1.19,EMBER,-8);b(x,10.85,3.53,1.58,2.43,TEAL)
 def bow(self,stage):
  b=self.box;b(0,8,1.29,4.44,1.37,GRIP)
  n=3.05+stage*1.93
  for s in (-1,1):
   arc=[(0,2.1),(1+stage*.32,6.15),(3.05+.68*stage,10.31-stage*.51)]
   for i,(p,q) in enumerate(zip(arc,arc[1:])):
    self.line((p[0],8+p[1]*s),(q[0],8+q[1]*s),1.16-i*.43,1.23-i*.37,OAK,top=GOLD,joint=.25)
   b(arc[1][0],8+s*arc[1][1],1.19,1.19,1.39,JEWEL,45)
   self.line((arc[-1][0],8+s*arc[-1][1]),(n,8),.152,.163,CORD,joint=0)
  if stage:
   b(n-7.37,8,14.74,.35,.34,OAK,z=.121)
   b(n-14.76,8,1.29,1.29,.57,STEEL,45,.121)
 def crossbow(self,stage):
  b=self.box;pull=min(3,stage)
  b(0,8,1.96,14.83,1.71,OAK,top=GOLD)
  b(0,2.73,2.21,4.43,1.98,GRIP)
  b(0,13.34,3.18,2.1,1.92,GOLD)
  for s in (-1,1):
   self.line((s*1.21,13.43),(s*5.31,12.54-pull*.17),1.31,1.43,STEEL,top=EDGE)
   self.line((s*5.2,12.53-pull*.17),(s*7.58,10.54-pull*.47),.91,1.21,BRONZE)
   self.line((s*7.58,10.54-pull*.47),(0,10.54-pull*1.89),.183,.192,CORD,z=1.05,joint=0)
   b(s*7.58,10.54-pull*.47,.65,.65,2.37,GOLD,45)
  if stage>=4:
   b(0,10.95,.38,11.91,.37,OAK,z=1.05)
   if stage==4:b(0,16.79,1.39,1.39,.67,STEEL,45,1.05)
   else:
    b(0,13.24,2.37,5.62,2.19,BONE,z=2.124)
    b(0,16.44,2.91,1.32,2.52,RED,z=2.124)
 def spyglass(self):
  b=self.box;b(0,7.9,2.34,11.2,2.34,HEAD);b(0,6.31,2.5,5.22,2.5,GRIP)
  b(0,12.07,2.85,3.27,2.85,BRONZE)
  for y,w in [(2.56,2.89),(13.51,3.42)]:b(0,y,w,.56,w,GOLD)
  b(0,13.85,2.53,.21,2.53,TEAL)
def anvil(stage):
 result=anvil9.block(stage);pieces=[];result['elements']=pieces
 def form(x,y,z,X,Y,Z,i,plate=False):
  faces={s:dict(texture='#metal',uv=anvil9.atlas(i)) for s in 'up down east west north south'.split()}
  if plate:faces['up']=dict(texture='#plate',uv=[0,0,16,16])
  pieces.append({'from':[x,y,z],'to':[X,Y,Z],'faces':faces})
 form(2,0,2,14,1.86,14,0);form(2.9,1.86,2.9,13.1,3.01,13.1,4)
 form(4.95,3.01,5.15,11.05,9.63,10.85,1)
 form(4.43,9.63,4.09,11.57,11.68,12,9)
 form(3.84,11.68,.37,12.16,14.29,11.68,1)
 form(4.93,12.32,11.68,11.07,14.97,13.31,0)
 form(6.11,13.48,13.31,9.89,15.25,14.74,1)
 form(7.16,14.36,14.74,8.84,15.42,16,3)
 form(4.1 if stage==2 else 3.49,14.29,.14,11.9 if stage else 12.51,16,11.57,3,True)
 if stage:form(11.9,14.29,.14,12.51,15.84,5.84,8)
 if stage:form(11.9,14.29,7.67,12.51,15.84,11.57,8)
 if stage==2:form(3.49,14.29,3.88,4.1,15.84,11.57,8)
 return result
def validate(name,obj):
 solids=[]
 for e in obj['elements']:
  a,b=e['from'],e['to'];r=e.get('rotation',{});ang=r.get('angle',0)
  solids.append(obb(a+[v-u for u,v in zip(a,b)],[ang if r.get('axis')==axis else 0 for axis in 'xyz']))
 seen=[solids[0]]
 while True:
  extra=[s for s in solids if s not in seen and any(touches(s,q) for q in seen)]
  if not extra:break
  seen.extend(extra)
 assert len(seen)==len(solids),(name,'isolated geometry',[v[0] for v in solids if v not in seen])
def meshes(z):
 models={};stats=[]
 def add(k,obj,kind):
  model='assets/minecraft/models/'+k+'.json'
  before=len(json.loads(z.read(model))['elements'])
  validate(k,obj)
  after=len(obj['elements'])
  assert after<before
  models[model]=obj;stats.append((k,before,after,kind))
 for name,tier,kind in catalog():
  for stage,suffix in enumerate(stages(kind)):
   add('item/'+ref(name+suffix,kind),Simple(tier,kind).build(stage),'Hand')
  if kind=='pickaxe':
   k='item/'+name;obj=json.loads(z.read('assets/minecraft/models/'+k+'.json'))
   obj['elements']=obj['elements'][:1]
   add(k,obj,'Symbol')
 for i,k in enumerate(anvil9.names):add('block/'+k,anvil(i),'Amboss')
 assert len(models)==74
 for cat in ('Hand','Symbol','Amboss'):
  rows=[t for t in stats if t[3]==cat]
  print(cat,len(rows),sum(t[1] for t in rows),sum(t[2] for t in rows))
 return models,stats
if __name__=='__main__':
 from zipfile import ZipFile
 with ZipFile('github-pre9/Runefall-26.3-128x.zip') as z:meshes(z)
