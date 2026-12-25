"""World of Minecraft: Battle of Steve 26.3. Sculpted in-hand meshes and independent view/state routing."""
from pathlib import Path
from math import hypot, degrees, atan2, cos, sin, pi
import json
TIERS='wooden stone copper iron golden diamond netherite'.split()
KINDS='pickaxe axe shovel hoe sword spear'.split()
EXTRA={'shears':'iron','flint_and_steel':'iron','brush':'copper','fishing_rod':'wooden',
       'carrot_on_a_stick':'wooden','warped_fungus_on_a_stick':'wooden','mace':'netherite',
       'bow':'wooden','crossbow':'iron','spyglass':'copper'}
HANDS=[v+'person_'+s+'hand' for v in ('first','third') for s in ('right','left')]
HEAD,EDGE,SHADE,JEWEL,GOLD,BRONZE,GRIP,OAK,STEEL,DARK,CORD,TEAL,RED,EMBER,LEAF,BONE=range(16)

def vec(*v):return [round(x,4) for x in v]
def face(slot):
    u,v=4*(slot%4),4*(slot//4)
    return {'texture':'#skin','uv':vec(u+.21,v+.21,u+3.79,v+3.79)}
def save(root,name,data):
    f=root/(name+'.json')
    f.parent.mkdir(parents=True,exist_ok=True)
    f.write_text(json.dumps(data,separators=(',',':')),encoding='utf-8')

class Mesh:
    def __init__(self,tier,kind):
        self.tier=tier
        self.kind=kind
        self.rich=TIERS.index(tier)>=4 or kind=='mace'
        self.trim=BRONZE if tier=='wooden' else STEEL if tier=='stone' else GOLD
        self.parts=[]
    def box(self,x,y,w,h,d,m,rot=0,z=0,axis='z',top=None,side=None):
        x+=8;z+=8
        lo=vec(x-w/2,y-h/2,z-d/2);hi=vec(x+w/2,y+h/2,z+d/2)
        assert all(-16<=a<b<=32 for a,b in zip(lo,hi)),(lo,hi)
        faces={k:face(m) for k in ('north','south','east','west','up','down')}
        if top!=None:faces['up']=face(top)
        if side!=None:faces['east']=faces['west']=face(side)
        obj={'from':lo,'to':hi,'faces':faces}
        if rot:obj['rotation']=dict(origin=vec(x,y,z),axis=axis,angle=round(rot,4))
        self.parts.append(obj)
    def line(self,a,b,w,d,m,z=0,top=None,joint=.06):
        x,y=a;dx,dy=b[0]-x,b[1]-y
        ang=degrees(atan2(dy,dx))
        if ang>90:ang-=180
        if ang<-90:ang+=180
        self.box(x+dx/2,y+dy/2,hypot(dx,dy)+joint,w,d,m,ang,z,top=top)
    def seal(self,x,y,size,depth,gem=JEWEL):
        # The rhombus projects through the socket on both faces.
        self.box(x,y,size,size,depth,DARK,45)
        self.box(x,y,size*.85,size*.85,depth+.12,self.trim,45)
        self.box(x,y,size*.58,size*.58,depth+.22,gem,45)
        if self.rich:self.box(x,y,size*.28,size*.28,depth+.3,EDGE,45)
    def haft(self,top,grip=5.8,low=0,diam=1.08):
        b=self.box;t=self.trim
        b(0,(low+top)/2,diam,top-low,diam*.93,OAK if self.tier!='netherite' else DARK)
        b(0,grip/2+.63,diam+.19,grip-.82,diam+.16,GRIP)
        for y in [1.01,grip+.14,top-.69]:
            b(0,y,diam+.49,.36,diam+.47,t,top=BRONZE)
        for y in [1.36,grip-.19]:b(0,y,diam+.28,.23,diam+.24,DARK)
        for i in range(1,5):
            b(0,1.35+(grip-1.6)*i/5,diam+.29,.13,diam+.25,BRONZE if not self.rich else DARK,15)
        b(0,low+.49,diam+.4,.68,diam+.42,BRONZE,top=t)
        b(0,low+.15,diam+.07,.3,diam+.05,t)
        if top-grip>3:
            b(0,top-1.57,diam+.17,1.56,diam+.18,GRIP)
            b(0,top-2.31,diam+.34,.28,diam+.33,t)
    def hub(self,y):
        b=self.box
        b(0,y,2.38,2.8,2.16,BRONZE,side=self.trim)
        for i in (-1,1):
            b(0,y+1.24*i,2.61,.39,2.38,self.trim)
            b(1.05*i,y,.29,2.36,2.31,self.trim)
        b(0,y+1.56,1.42,.42,1.62,HEAD,top=EDGE)
        self.seal(0,y,1.61,2.5)
    def fang(self,s,y,reach=1):
        # Taper the silhouette and thickness independently along the curved tine.
        points=[(.79,.12),(2.14,.20),(3.36,.12),(4.46,-.20),(5.47,-.74),
                (6.31,-1.47),(6.95,-2.20),(7.36,-2.85)]
        for j,(p,q) in enumerate(zip(points,points[1:])):
            a=(s*p[0]*reach,y+p[1]);c=(s*q[0]*reach,y+q[1])
            width=(2.06,2,1.82,1.56,1.19,.79,.38)[j]
            depth=1.86-j*.227
            self.line(a,c,width,depth,HEAD,top=EDGE,joint=.18)
            dx=c[0]-a[0];dy=c[1]-a[1];r=hypot(dx,dy)
            off=(-dy/r*s*width*.33,dx/r*s*width*.33)
            self.line((a[0]+off[0],a[1]+off[1]),(c[0]+off[0],c[1]+off[1]),
                      width*.18,depth+.043,EDGE,joint=.12)
        if self.rich:
            self.line((s*1.35,y-.61),(s*2.7,y-.52),.31,1.98,SHADE)
            self.box(2.03*s,y-.12,.39,.39,2.04,self.trim,45)
    def pickaxe(self):
        self.haft(13.13)
        for s in [-1,1]:self.fang(s,13.42)
        self.hub(13.42)
    def axe(self):
        b=self.box;self.haft(12.42)
        b(1.83,13.04,2.62,1.89,1.84,HEAD,top=EDGE)
        b(3.08,13.04,.68,2.09,2.03,SHADE,top=EDGE)
        b(-1.69,13.07,2.67,2.03,1.68,HEAD,top=EDGE)
        # Bearded edge with a horn above the eye.
        for i,(high,low) in enumerate([(14.42,11.63),(14.78,11.5),(15.11,11.09),
            (15.5,10.32),(15.85,9.24),(15.38,8.52),(14.7,9.06),(13.8,10.11)]):
            x=-1.98-i*.55
            b(x,(high+low)/2,.61,high-low,1.56-.102*i,HEAD if i<6 else EDGE,top=EDGE)
        self.line((-5.95,13.94),(-6.34,12.41),.45,.61,EDGE)
        self.line((-6.34,12.46),(-5.96,10.1),.47,.56,EDGE)
        self.line((-1.12,12.91),(-3.49,13.16),.52,1.85,SHADE)
        self.line((-3.42,13.16),(-4.22,14.18),.34,1.55,self.trim)
        self.line((-3.42,13.16),(-4.55,11.17),.28,1.51,self.trim)
        self.hub(13)
    def shovel(self):
        self.haft(11.26)
        b=self.box
        for i,w in enumerate([4.3,5.4,5.58,5.34,4.87,4.16,3.18,1.87,.78]):
            y=11.4+i*.69
            b(0,y,w,.73,1.26-.086*i,HEAD if i<7 else EDGE,side=EDGE)
            if i<7:
                for s in (-1,1):b(s*(w/2-.14),y,.37,.71,1.285-.086*i,EDGE)
        b(0,12.46,1.5,3.55,1.63,SHADE)
        b(0,14.46,.63,2.59,1.34,EDGE)
        b(0,11.1,2.03,.54,1.99,self.trim)
        self.seal(0,12.59,1.18,1.9)
    def hoe(self):
        self.haft(13)
        b=self.box
        b(1.59,13.44,2.18,1.18,1.41,HEAD,top=EDGE)
        b(2.55,13.44,.55,1.57,1.7,self.trim)
        self.fang(-1,13.23,.86)
        self.line((-6.19,10.62),(-6.59,9.39),.37,.46,EDGE)
        self.line((-6.59,9.43),(-6.52,8.77),.25,.33,EDGE)
        self.hub(13.23)
    def blade(self,y,span,width):
        b=self.box;t=self.trim
        for i,k in enumerate([1,.97,.94,.91,.89,.86,.81,.76,.71,.64,.46,.24]):
            w=width*k;step=span/12;h=y+(i+.5)*step;d=.98-.042*i
            b(0,h,w,step+.022,d,HEAD,side=EDGE,top=EDGE)
            for s in [-1,1]:b(s*w*.44,h,w*.14,step+.012,d+.018,EDGE)
        b(0,y+span*.405,width*.19,span*.81,1.09,SHADE)
        b(0,y+span*.35,width*.06,span*.7,1.14,HEAD)
        for i in range(3 if self.rich else 1):
            w=.43-i*.09;b(0,y+1.76+i*.83,w,w,1.2,t,45)
    def sword(self):
        self.haft(5.2,4.92,diam=.95)
        self.blade(5.6,13.21,2.54)
        for s in [-1,1]:
            self.line((0,5.61),(2.36*s,5.26),.8,1.63,self.trim)
            self.line((2.29*s,5.28),(3.5*s,6.17),.71,1.44,self.trim)
            self.box(3.47*s,6.18,.74,.74,1.58,HEAD,45)
            self.line((.66*s,5.83),(1.29*s,7.01),.31,1.53,self.trim)
        self.seal(0,5.72,1.93,2.03)
        self.seal(0,.37,1.14,1.58)
    def spear(self):
        self.haft(18,9.66,-9.41,.84)
        self.blade(18.14,8.55,2.32)
        for s in [-1,1]:
            self.line((0,18.05),(1.93*s,19.29),.39,1.17,self.trim)
            self.line((1.89*s,19.25),(2.07*s,20.69),.34,1,EDGE)
        self.seal(0,18.22,1.76,1.88)
        self.box(0,-8.44,1.33,.4,1.32,self.trim)
        for j in range(3):self.box(0,11+j*.7,1.04,.32,1.07,GRIP)

    def mace(self):
        self.haft(11.9)
        b=self.box
        b(0,13,4.9,4.96,4.9,DARK)
        for i in [-1,1]:
            b(0,13+i*2.35,5.23,.69,5.23,BRONZE,top=GOLD)
            b(0,13+i*1.78,5,.36,5,GOLD)
            for j in [-1,1]:
                b(i*2.22,13,1.1,4.3,1.1,STEEL,z=j*2.22)
                b(i*2.22,13,.83,1.8,.83,GOLD,z=j*2.22,axis='y',rot=45)
        b(0,15.92,2.4,.72,2.4,STEEL)
        self.seal(0,13,2.53,5.43,TEAL)
        b(0,13,5.36,2.5,2.5,GOLD,45,axis='x')
        b(0,13,5.62,1.91,1.91,TEAL,45,axis='x')
    def shears(self):
        b=self.box
        for s in [-1,1]:
            # Closed finger loops and two shearing arms in distinct depth planes.
            loop=[(.77,5.54),(1.72,6.43),(3.36,5.99),(3.9,4.1),(3.31,2.37),
                  (1.72,2.14),(.76,3.54),(.77,5.54)]
            for j,(p,q) in enumerate(zip(loop,loop[1:])):
                self.line((s*p[0],p[1]),(s*q[0],q[1]),.78,.98+.018*j,GRIP if j<3 else RED,joint=.32)
            self.line((s*1.6,6.07),(-s*.65,9.28),1.1,.59,STEEL,s*.34)
            self.line((-s*.56,9.13),(-s*2.55,13.3),1.63,.69,HEAD,s*.36,top=EDGE)
            self.line((-s*2.53,13.16),(-s*2.99,14.61),.81,.61,EDGE,s*.36)
        self.seal(0,8.34,1.47,1.53,BRONZE)
    def flint_and_steel(self):
        b=self.box
        chain=[(-2.44,6.03),(-3.85,5.72),(-4.81,7.53),(-4.6,10.87),(-3.17,12.05),
               (.62,11.91),(1.94,10.69),(1.48,9.17),(.19,9.46)]
        for i,(p,q) in enumerate(zip(chain,chain[1:])):
            self.line(p,q,1.2,1.56+i*.04,STEEL if i not in (2,3) else GRIP,joint=.43,top=EDGE)
        b(1.81,6.09,4,4.52,2.4,DARK,-28)
        b(2.74,5.71,2.78,3.22,2.52,SHADE,32)
        b(.53,6.87,1.47,2.91,2.69,DARK,-23)
        b(2.22,5.56,5.16,.65,2.75,BRONZE,-18)
        self.seal(2.41,5.53,1.08,2.84,EMBER)
    def brush(self,stage):
        self.haft(9.77,5.55)
        b=self.box
        b(0,10.47,3.52,2,1.9,HEAD,top=EDGE)
        for y in [9.58,11.33]:b(0,y,3.77,.41,2.07,GOLD)
        self.seal(0,10.5,1.05,2.04,TEAL)
        bend=(0,.37,1.28,-.43)[stage]
        for j in range(-4,5):
            self.line((.352*j,11.53),(.54*j+bend,15.47-.108*abs(j)-.38*abs(bend)),.56,
                      1.65-.087*abs(j),BONE if j%2 else CORD)
    def rod(self,cast):
        self.haft(8.15,5.23,diam=.84)
        b=self.box
        self.line((0,8),(-1.12,13.1),.75,.79,OAK,top=BRONZE)
        self.line((-1.12,13.02),(-3.84,17.33),.52,.62,OAK,top=GOLD)
        self.line((-3.75,17.23),(-6.48,18.55),.39,.45,OAK)
        for x,y in [(0,7.93),(-1.12,13.08),(-3.81,17.29),(-6.43,18.53)]:
            b(x,y,.72,.72,.86,GOLD,45)
        if self.kind=='fishing_rod':
            self.seal(.77,6.66,1.9,2.22,STEEL)
        if cast:return
        x=-6.43
        b(x,14.89,.18,7.22,.19,CORD)
        if self.kind=='fishing_rod':
            b(x,11.79,1.21,.95,1.28,BONE)
            b(x,11.18,1.18,.61,1.25,RED)
            self.line((x,10.97),(x,9.32),.25,.25,STEEL)
            self.line((x,9.32),(x+.79,9.6),.25,.32,STEEL)
            self.line((x+.79,9.6),(x+.85,10.25),.25,.31,STEEL)
        elif self.kind=='carrot_on_a_stick':
            for j in range(5):b(x,10.51-j*.7,2.05-j*.37,.73,1.96-j*.33,EMBER)
            for s in [-1,1]:b(x+.46*s,11.54,.8,1.72,.79,LEAF,-34*s)
        else:
            b(x,9.51,1.1,2.4,1.2,EMBER,-8);b(x,10.72,3.55,1.31,2.41,TEAL)
            b(x,11.63,2.04,.56,1.53,TEAL);b(x-.83,10.69,.55,.49,2.47,EMBER)
    def bow(self,stage):
        b=self.box
        b(0,8,1.22,4.44,1.28,GRIP)
        for s in (-1,1):
            b(0,8+s*1.99,1.54,.45,1.56,GOLD)
            arc=[(0,2.1),(.41+stage*.22,4.48),(1.51+stage*.36,7.12),
                 (3.17+.59*stage,9.12-stage*.33),(3.05+.68*stage,10.31-stage*.51)]
            for i,(p,q) in enumerate(zip(arc,arc[1:])):
                self.line((p[0],8+p[1]*s),(q[0],8+q[1]*s),1.2-i*.19,1.27-i*.19,
                          OAK if i<3 else BRONZE,top=GOLD,joint=.17)
            self.seal(arc[1][0],8+arc[1][1]*s,.77,1.41,TEAL)
            self.line((arc[-1][0],8+s*arc[-1][1]),(3.05+stage*1.93,8),.152,.163,CORD,joint=.01)
        if stage:
            n=3.05+stage*1.93
            b(n-7.37,8,14.74,.35,.34,OAK,z=.93)
            b(n-14.76,8,1.29,1.29,.57,STEEL,45,.93)
            b(n-1,8,1.82,.81,.41,RED,z=.93)
    def crossbow(self,stage):
        b=self.box;pull=min(3,stage)
        b(0,8,1.96,14.83,1.71,OAK,top=GOLD)
        b(0,2.73,2.21,4.4,1.98,GRIP)
        b(0,.63,2.43,.57,2.17,BRONZE)
        b(0,10.57,.79,9.2,1.82,DARK)
        b(0,13.34,3.18,2.1,1.92,GOLD)
        for s in (-1,1):
            self.line((s*1.21,13.43),(s*5.31,12.54-pull*.17),1.31,1.43,STEEL,top=EDGE)
            self.line((s*5.2,12.53-pull*.17),(s*7.58,10.54-pull*.47),.91,1.21,BRONZE)
            self.line((s*7.58,10.54-pull*.47),(0,10.54-pull*1.89),.183,.192,CORD,z=1.05)
            b(s*7.58,10.54-pull*.47,.65,.65,2.37,GOLD,45)
            b(s*.75,9.02,.37,7.47,.38,BRONZE,z=-.95)
        self.seal(0,5.01,1.37,2.25,TEAL)
        if stage>=4:
            b(0,10.95,.38,11.91,.37,OAK,z=1.31)
            if stage==4:
                b(0,16.79,1.39,1.39,.67,STEEL,45,1.31)
                b(0,6.31,.91,2.13,.53,RED,z=1.31)
            else:
                b(0,13.24,2.37,5.62,2.19,BONE,z=2.31)
                for i in range(3):b(0,11.42+i*1.5,2.41,.7,2.24,RED,z=2.31)
                b(0,16.1,2.91,1,2.52,RED,z=2.31)
                b(0,17.12,1.71,1.11,1.76,RED,z=2.31)
    def spyglass(self):
        b=self.box
        b(0,7.9,2.34,11.2,2.34,HEAD);b(0,6.31,2.5,5.22,2.5,GRIP)
        b(0,12.07,2.85,3.27,2.85,BRONZE)
        for y,w in [(2.56,2.89),(3.62,2.7),(8.88,2.8),(10.53,3.13),(13.51,3.42)]:
            b(0,y,w,.56,w,GOLD)
        b(0,13.85,2.53,.21,2.53,TEAL)
        self.seal(0,8.02,.93,2.67,TEAL)
    def displays(self,stage):
        views={}
        for name in HANDS:
            sign=-1 if 'left' in name else 1
            first=name.startswith('first')
            rx,ry,rz=0,-84,-19 if first else 10
            scale=.595 if first else .835
            shift=[1.13,2.68,1.13] if first else [0,3.68,.5]
            if self.kind=='spear':
                rx,ry,rz=(-13,90,10) if first else (5,-90,5)
                shift=[2.6,.65,.06] if first else [0,1.2,1]
                scale=.675 if first else .91
            elif self.kind=='crossbow':
                rx,ry,rz=-90,0,-8 if first else 0
                shift=[1.13,2,0] if first else [0,.5,-2.61]
            elif self.kind=='bow':
                rx,ry,rz=(0,-90,-8) if first else (-88,-90,0)
                shift=[.22,1.58,.42] if first else [-.4,-.23,1.26]
            elif self.kind=='brush':
                rz+= (0,12,-14,-5)[stage]
            elif self.kind=='fishing_rod' or 'on_a_stick' in self.kind:
                ry,rz=(88,21) if first else (90,-10)
                scale=.54 if first else .76
            elif self.kind in ('shears','flint_and_steel'):
                shift=[1.13,1.81,1.13] if first else [0,1.77,.46]
                ry=-66 if first else -77
            elif self.kind=='sword' and first:scale=.55
            elif self.kind=='mace' and first:scale=.53
            views[name]={'rotation':[rx,sign*ry,sign*rz],'translation':shift,'scale':[scale]*3}
        return views
    def build(self,stage=0):
        if self.kind in ('fishing_rod','carrot_on_a_stick','warped_fungus_on_a_stick'):self.rod(stage)
        elif self.kind in ('bow','crossbow','brush'):getattr(self,self.kind)(stage)
        else:getattr(self,self.kind)()
        return dict(textures=dict(skin='minecraft:item/runefall/forge/'+self.tier,particle='#skin'),
                    display=self.displays(stage),elements=self.parts)


def stages(kind):
    if kind=='brush':return ['']+['_brushing_'+str(i) for i in range(3)]
    if kind in ('bow','crossbow'):
        return ['']+['_pulling_'+str(i) for i in range(3)]+(['_arrow','_firework'] if kind=='crossbow' else [])
    return ['','_cast'] if kind=='fishing_rod' else ['']

def view(prop,options,default):
    return dict(type='minecraft:select',property='minecraft:'+prop,
                cases=[dict(when=k,model=v) for k,v in options],fallback=default)
def routing(kind,links):
    def at(i):return dict(type='minecraft:model',model='minecraft:item/'+links[i])
    def cond(prop,yes):
        return dict(type='minecraft:condition',property='minecraft:'+prop,on_true=yes,on_false=at(0))
    def choose(prop,start,steps,**kw):
        return dict(type='minecraft:range_dispatch',property='minecraft:'+prop,fallback=at(start),
                    entries=[dict(threshold=x,model=at(i)) for i,x in enumerate(steps,start+1)],**kw)
    if kind=='brush':return choose('use_cycle',0,[.25,.5,.75],scale=.1,period=10.)
    if kind=='fishing_rod':return cond('fishing_rod/cast',at(1))
    if kind=='bow':return cond('using_item',choose('use_duration',1,[.65,.9],scale=.05))
    if kind=='crossbow':
        pulling=cond('using_item',choose('crossbow/pull',1,[.58,1.]))
        return view('charge_type',[('arrow',at(4)),('rocket',at(5))],pulling)
    return at(0)

def catalog():
    for kind in KINDS:
        for tier in TIERS:yield tier+'_'+kind,tier,kind
    for kind,tier in EXTRA.items():yield kind,tier,kind

def ref(name,kind):
    return 'runefall/'+name+'_hand' if kind=='pickaxe' else 'runefall/forge/'+name

def produce(folder):
    root=folder/'assets/minecraft'
    count=0
    for name,tier,kind in catalog():
        originals=[name+s for s in stages(kind)]
        keys=[ref(file,kind) for file in originals]
        for stage,key in enumerate(keys):
            save(root,'models/item/'+key,Mesh(tier,kind).build(stage))
            count+=1
        switch=view('display_context',[(HANDS,routing(kind,keys))],routing(kind,originals))
        item={'model':switch}
        if kind=='spear':item['swap_animation_scale']=1.95
        save(root,'items/'+name,item)
    print(len(list(catalog())),'items,',count,'meshes')
if __name__=='__main__':produce(Path(__file__).parent/'rev5/common')
