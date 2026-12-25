from menagerie import *
import base64
labels="""armadillo Gürteltier
axolotl Axolotl
bat Fledermaus
bee Biene
camel Kamel
cat Katze
cave_spider Höhlenspinne
chicken Huhn
cod Kabeljau
cold_chicken Huhn · kalt
cold_cow Kuh · kalt
cold_pig Schwein · kalt
cow Kuh · gemäßigt
dolphin Delfin
donkey Esel
elder_guardian Großer Wächter
endermite Endermite
fox Fuchs
frog Frosch
glow_squid Leuchttintenfisch
goat Ziege
guardian Wächter
happy_ghast Glücklicher Ghast
hoglin Hoglin
horse Pferd
llama Lama
mooshroom Mooshroom
mule Maultier
nautilus Nautilus
ocelot Ozelot
panda Panda
parrot Papagei
phantom Phantom
pig Schwein
polar_bear Eisbär
pufferfish_big Kugelfisch · groß
pufferfish_medium Kugelfisch · mittel
pufferfish_small Kugelfisch · klein
rabbit Kaninchen
ravager Verwüster
salmon Lachs
salmon_large Lachs · groß
salmon_small Lachs · klein
sheep Schaf
silverfish Silberfischchen
skeleton_horse Skelettpferd
sniffer Schnüffler
spider Spinne
squid Tintenfisch
strider Schreiter
tadpole Kaulquappe
trader_llama Händlerlama
tropical_fish_large Tropenfisch · groß
tropical_fish_small Tropenfisch · klein
turtle Schildkröte
warm_cow Kuh · warm
wolf Wolf
zoglin Zoglin
zombie_horse Zombiepferd
zombie_nautilus Zombie-Nautilus
zombie_nautilus_coral Korallen-Nautilus"""
names=dict(row.split(' ',1) for row in labels.splitlines())
parts={'head':'Kopf','body':'Körper','mouth':'Maul','nose':'Schnauze','neck':'Hals','leg1':'Rechts hinten','leg2':'Links hinten','leg3':'Rechts vorn','leg4':'Links vorn','hump':'Höcker','cube':'Eingerollt','left_ear':'Ohr links','right_ear':'Ohr rechts','torso':'Rumpf','shell':'Gehäuse','left_horn':'Horn links','right_horn':'Horn rechts','bill':'Schnabel','body_front':'Vorderkörper','back_right_leg':'Rechts hinten','back_left_leg':'Links hinten','front_right_leg':'Rechts vorn','front_left_leg':'Links vorn'}
index=json.loads((R/'index.json').read_text())
models={};images={}
for k,val in index.items():
 key=k.removesuffix('_baby')
 title=names[key]+(' · Jungtier' if k!=key else '')
 model=json.loads((R/'cem'/(val['files'][0]+'.jem')).read_text())['models']
 for m in model:
  bone=m['part'];path=val['bind'][bone]
  m['label']=parts.get(bone,bone.replace('body','Segment ').replace('_',' ').capitalize())
  if not m['attach']:continue
  # Only an untextured, approximate volume for the animated mounting surface.
  if k=='wolf' and bone=='head':path+='/real_head'
  group=rig[k]['bounds'][path]
  if key=='fox' and bone=='head' and k==key:group=group+rig[k]['bounds']['/head/nose']
  if key in ['chicken','cold_chicken','goat','armadillo','turtle','pig','cold_pig','sniffer']:group=group[:1]
  lo=[min(b[i] for b in group) for i in range(3)]
  m['guide']=rr(lo+[max(b[i+3] for b in group)-lo[i] for i in range(3)])
  assert min(m['guide'][3:])>0
 models[k]=dict(title=title,parts=model,skins=val['skins'],count=val['count'],file=val['files'][0]+'.jem')
 for t in val['skins']:
  n='512' if key in ('cow','warm_cow','cold_cow','pig','cold_pig','mooshroom') else ('256' if not model[0]['attach'] else '128')
  images[t]=base64.b64encode((R/n/'assets/minecraft/textures'/(t+'.png')).read_bytes()).decode()
html=Path('portraits7.html').read_text(encoding='utf-8-sig')
html=html.replace('/*RENDER*/',Path('portraits7.js').read_text(encoding='utf-8-sig')).replace('/*MODELS*/',json.dumps(models,separators=(',',':'))).replace('/*SKINS*/',json.dumps(images,separators=(',',':')))
path=Path('../outputs/World of Minecraft - Battle of Steve - Tiermodelle.html')
path.write_text(html,encoding='utf-8')
print(path,len(models),len(images),len(html))
