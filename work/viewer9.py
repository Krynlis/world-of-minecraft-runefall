from legion import *
import base64,subprocess
import anvil9
def forge(k):
 data=json.loads((R/'models'/(k+'.json')).read_text())
 mesh=dict(boxes=[],submodels=[],label='Gesamtansicht',attach=False,forge=True)
 for obj in data['elements']:
  a,b=obj['from'],obj['to']
  width,height,depth=rr([v-u for u,v in zip(a,b)])
  piece=mesh
  x,y,z=a[0],16-b[1],a[2]
  if 'rotation' in obj:
   rot=obj['rotation'];ox,oy,oz=rot['origin']
   piece=dict(translate=[ox,16-oy,oz],rotate=[-rot['angle'],0,0],boxes=[])
   mesh['submodels'].append(piece)
   x,y,z=-width/2,-height/2,-depth/2
  box=dict(coordinates=[x,y,z,width,height,depth])
  for side in sides:
   face=obj['faces'].get(side.lower(),dict(texture='#metal',uv=anvil9.atlas(0)))
   u,v,a1,b1=face['uv'];t=512 if face['texture']=='#plate' else 0
   box['uv'+side]=rr([u*64,v*32+t,a1*64,b1*32+t])
  piece['boxes'].append(box)
 return mesh,len(data['elements'])
labels="""allay Hilfsgeist
blaze Lohe
bogged Sumpfskelett
breeze Böe
copper_golem Kupfergolem
creaking Knarz
creeper Creeper
drowned Ertrunkener
ender_dragon Enderdrache
enderman Enderman
evoker Magier
ghast Ghast
giant Riese
husk Wüstenzombie
illusioner Illusionist
iron_golem Eisengolem
magma_cube Magmawürfel
parched Wüstenskelett
piglin Piglin
piglin_brute Piglin-Barbar
pillager Plünderer
shulker Shulker
skeleton Skelett
slime Schleim
snow_golem Schneegolem
stray Eiswanderer
sulfur_cube Schwefelwürfel
sulfur_cube_small Schwefelwürfel · klein
vex Plagegeist
villager Dorfbewohner
vindicator Diener
wandering_trader Fahrender Händler
warden Wärter
witch Hexe
wither Wither
wither_skeleton Witherskelett
zombie Ork
zombie_villager Ork-Dorfbewohner
zombified_piglin Zombifizierter Piglin"""
titles=dict(row.split(' ',1) for row in labels.splitlines())
parts={'body':'Körper','head':'Kopf','right_arm':'Arm rechts','left_arm':'Arm links','arms':'Arme','nose':'Nase','left_wing':'Flügel links','right_wing':'Flügel rechts','jaw':'Kiefer','torso':'Brust','lid':'Deckel','base':'Sockel','body_bottom':'Unterkörper','body2':'Rippen','cube':'Würfel','left_tendril':'Fühler links','right_tendril':'Fühler rechts'}
def name(k):
 if k in parts:return parts[k]
 for key,title in [('stick','Rute'),('neck','Hals'),('tail','Schweif'),('tentacle','Tentakel'),('head','Kopf'),('segment','Segment'),('leg','Bein')]:
  if k.startswith(key):return title+' '+k[len(key):]
 return k.replace('_',' ').capitalize()
def joint(m,path,mesh):
 # Use a simplified mounting volume for extensions. It is not part of the JEM.
 if not mesh['attach']:return
 group=rig[m]['bounds'][path]
 i=1 if (m=='breeze' or m=='ender_dragon' or m.startswith('piglin_baby') or m.startswith('zombified_piglin_baby')) and path.endswith('/head') else 0
 a,b,c,x,y,z=group[i]
 coords=rr([a,b,c,max(.08,x-a),max(.08,y-b),max(.08,z-c)])
 tex=UV[m]
 if all((path,i,s) in tex and tex[path,i,s][2]>tex[path,i,s][0] and tex[path,i,s][3]>tex[path,i,s][1] for s in directions.values()):
  frame={'coordinates':coords,**{'uv'+s:tex[path,i,di] for s,di in directions.items()}}
  mesh['boxes'].append(frame)
 else:mesh['guide']=coords
from cem import directions
models={};images={}
def add(t,path):images[t]=base64.b64encode(path.read_bytes()).decode()
for k,title in zip(anvil9.names,('Amboss','Angeschlagener Amboss','Beschädigter Amboss')):
 mesh,total=forge(k)
 models[k]=dict(title=title,parts=[mesh],skins=[k],count=total,file=k+'.json')
index=json.loads((R/'index.json').read_text())
for k,m in index.items():
 if k.endswith('_no_hat'):continue
 title=titles[k.split('#')[0].removesuffix('_baby')]+(' · Jungtier' if k.endswith('_baby') else '')+(' · Kern' if '#' in k else '')
 items=json.loads((R/'cem'/(m['files'][0]+'.jem')).read_text())['models']
 for p in items:
  p['label']=name(p['part'])
  joint(k,m['bind'][p['part']],p)
 for t in m['skins']:
  n='512' if k in ['zombie','husk','villager','drowned','pillager','zombie_baby','zombie_villager'] else '256'
  add(t,R/n/'assets/minecraft/textures'/(t+'.png'))
 models[k]=dict(title=title,parts=items,skins=m['skins'],count=m['count'],file=m['files'][0]+'.jem')
demos=['zombie','husk','drowned','villager','pillager','vex','creeper','blaze','wither']+anvil9.names
(R/'labels.txt').write_text('|'.join(models[k]['title'] for k in demos),encoding='utf-8')
(R/'demos.tsv').write_text(''.join(k+'\t'+models[k]['skins'][0]+'\n' for k in demos if k in index))
(R/'viewer.json').write_text(json.dumps(models))
(R/'demo.json').write_text(json.dumps(demos))
subprocess.run(['javac','-encoding','UTF-8','Gallery9.java'],check=True)
subprocess.run(['java','Gallery9','raw'],check=True)
for k in anvil9.names:add(k,R/(k+'.png'))
subprocess.run(['node','proof9.js'],check=True)
subprocess.run(['java','Gallery9'],check=True)
html=Path('portraits7.html').read_text(encoding='utf-8-sig')
html=html.replace('zoom.value=100;loadSkin()', 'yaw=m.parts[0].forge?-62:28; pitch=m.parts[0].forge?25:12;zoom.value=100;loadSkin()')
html=html.replace('Tiermodelle','Schmiede und Mobs').replace('>Tier<','>Modell<').replace('97 Varianten',str(len(models))+' Ansichten').replace('warm_cow','zombie')
html=html.replace("mesh.attach?'Die farbigen Teile ergänzen das Modell. Die graublaue Hilfsform markiert die Befestigung am Körper.'","mesh.forge?'Der Amboss hat eine eigene Form für jede Schadensstufe.':mesh.attach?'Neue Teile auf einer vereinfachten Grundform. Weitere Ebenen wie Berufskleidung oder Rüstung sind ausgeblendet.'")
html=html.replace('/*RENDER*/',Path('portraits7.js').read_text(encoding='utf-8-sig')).replace('/*MODELS*/',json.dumps(models,separators=(',',':'))).replace('/*SKINS*/',json.dumps(images,separators=(',',':')))
path=Path('../outputs/World of Minecraft - Battle of Steve - Schmiede und Mobs.html')
path.write_text(html,encoding='utf-8')
print(path,len(models),len(images),len(html))
