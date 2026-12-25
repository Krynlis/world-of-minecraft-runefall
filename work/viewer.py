"""Bundle the actual World of Minecraft: Battle of Steve models and a small software renderer for offline use."""
from pathlib import Path
import base64, json
from zipfile import ZipFile
from toolsmith import TIERS, KINDS, EXTRA, catalog, ref, stages

HERE=Path(__file__).resolve().parent
DYES="white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black".split()
DYE_LABELS="Weiß Orange Magenta Hellblau Gelb Hellgrün Rosa Grau Hellgrau Türkis Violett Blau Braun Grün Rot Schwarz".split()
NAMES='Spitzhacke Axt Schaufel Hacke Schwert Speer Schere Feuerzeug Pinsel Angel Karottenrute Wirrpilzrute Streitkolben Bogen Armbrust Fernrohr'.split()
CHESTS="normal christmas trapped ender copper copper_exposed copper_weathered copper_oxidized".split()

# All preview coordinates are in Minecraft units. UV rectangles use the 64x64 entity layout.
def block(x,y,z,w,h,d,tex,faces):
    return {'from':[x,y,z],'to':[x+w,y+h,z+d],
            'tex':tex,'faces':{k:dict(uv=[i/4 for i in v]) for k,v in faces.items()}}
def chest(key,large):
    parts=[]
    for i in range(1+large):
        w=15 if large else 14
        x=8-w*(1+large)/2+w*i
        tex=key+(['_right','_left'][i] if large else '')
        for row,y,h in [(19,1,10),(0,10,5)]:
            k=row+14
            f=dict(up=[14+w,row,14+2*w,row+14],down=[14,row,14+w,row+14],
                   north=[14,k+h,14+w,k],south=[28+w,k+h,28+2*w,k])
            if not large or i==0:f['west']=[0,k+h,14,k]
            if not large or i==1:f['east']=[14+w,k+h,28+w,k]
            parts.append(block(x,y,1,w,h,14,tex,f))
        w=1 if large else 2
        parts.append(block(7+i,8,15,w,4,1,tex,dict(up=[1+w,0,1+2*w,1],down=[1,0,1+w,1],
                            west=[0,5,1,1],east=[1+w,5,2+w,1],south=[2+w,5,2+2*w,1])))
    return parts

def textile(key):
    if key=='bed':
        return [block(0,0,i*16,16,2,16,k,dict(up=[0,0,64,64],down=[0,0,64,64],
            **{s:[0,54,64,62] for s in ('south','east','west','north')}))
            for i,k in enumerate(['head','foot'])]
    def section(y,h,row):
        f=dict(up=[16,row,32,row+16],down=[32,row,48,row+16])
        for i,k in enumerate(['west','north','east','south']):f[k]=[16*i,row+16,16*i+16,row+16+h]
        return block(0,y,0,16,h,16,key,f)
    if key=='seat':return [section(0,4,0)]
    return [section(0,8,28),section(4,12,0)]

def data(root,src):
    tex=root/'256/assets/minecraft/textures'
    models=root/'common/assets/minecraft/models/item'
    db={};imgs={};groups={}
    def picture(key,name,raw=None):
        d=(tex/(name+'.png')).read_bytes() if raw is None else raw
        imgs[key]=base64.b64encode(d).decode()
    for tier in TIERS:picture('forge_'+tier,'item/runefall/forge/'+tier)
    for name,tier,kind in catalog():
        # All lower tiers share a profile, but trim slots vary. Keep every generated mesh.
        for stage in stages(kind):
            obj=json.loads((models/(ref(name+stage,kind)+'.json')).read_text(encoding='utf-8'))
            db[name+stage]=obj['elements']
    for kind,label in zip(KINDS+list(EXTRA),NAMES):
        choices={}
        for name,tier,k in catalog():
            if kind!=k:continue
            t='Holz Stein Kupfer Eisen Gold Diamant Netherit'.split()[TIERS.index(tier)]
            choices[t]=[[name+stage,{'skin':'forge_'+tier}] for stage in stages(kind)]
        groups[label]=[choices,12,-24]
    chestLabels=['Holz','Winterfest','Redstone','Ender','Kupfer','Angelaufen','Verwittert','Oxidiert']
    for large in [False,True]:
        options={}
        for tag,label in zip(CHESTS,chestLabels):
            if large and tag=='ender':continue
            key=tag+('_double' if large else '')
            db[key]=chest(tag,large)
            for s in (['_left','_right'] if large else ['']):picture(tag+s,'entity/chest/'+tag+s)
            options[label]=[[key,{}]]
        groups['Doppeltruhe' if large else 'Truhe']=[options,23,-25]
    with ZipFile(src) as z:
        for key,label in [('shell','Shulkerkiste'),('seat','Sitzkissen'),('bed','Bettwäsche')]:
            options={};db[key]=textile(key)
            if key=='shell':
                picture('plain','entity/shulker/shulker')
                options['Natur']=[[key,{'shell':'plain'}]]
            for dye,clr in zip(DYES,DYE_LABELS):
                if key=='bed':
                    picture('head'+dye,'block/'+dye+'_bed_head_up')
                    picture('foot'+dye,'',z.read('assets/minecraft/textures/block/'+dye+'_bed_foot_up.png'))
                    maps={'head':'head'+dye,'foot':'foot'+dye}
                else:
                    name='entity/cushion/'+dye+'_cushion' if key=='seat' else 'entity/shulker/shulker_'+dye
                    picture(key+dye,name)
                    maps={key:key+dye}
                options[clr]=[[key,maps]]
            groups[label]=[options,{'shell':25,'seat':33,'bed':64}[key],-20 if key!='bed' else -14]
    return dict(models=db,imgs=imgs,groups=groups)

def build(root,src,out):
    obj=data(root,src)
    template=(HERE/'atelier.html').read_text(encoding='utf-8-sig')
    out.write_text(template.replace('/*DATA*/null',json.dumps(obj,ensure_ascii=False,separators=(',',':'))),encoding='utf-8')
    print(out.name,out.stat().st_size)
if __name__=='__main__':build(HERE/'rev5',HERE/'github-pre4/Runefall-26.3-256x.zip',HERE.parent/'outputs/World of Minecraft - Battle of Steve - Atelier.html')
