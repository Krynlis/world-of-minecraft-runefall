from clans10 import *
# Minecraft identity, free-standing fantasy design, skin, hair, cloth, eyes.
roles={
'zombie':('Ork',0x648853,0x38222a,0x8f3930,0xffb345),
'giant':('Orkriese',0x648853,0x38222a,0x8f3930,0xffb345),
'zombie_villager':('Ork im Dorfgewand',0x759254,0x40252a,0x994232,0xffad43),
'drowned':('Ertrunkener Untoter',0x71948e,0x214345,0x255455,0x61ffdc),
'vindicator':('Tauren · Axtwache',0x995632,0x402827,0x77412c,0xeda744),
'skeleton':('Troll · Knochenjäger',0x519298,0x962d23,0xa8302a,0xffbf4a),
'evoker':('Blutelf · Magier',0xe8b080,0xe3aa48,0x902433,0x82ff91),
'pillager':('Goblin · Armbrustschütze',0x84a545,0x2a2424,0x983925,0xf5c454),
'piglin':('Pandaren · Goldsucher',0xd8c6a9,0x30282b,0x922f2e,0xc08637),
'vex':('Dracthyr · Flügelwache',0x426986,0x213451,0x478998,0x73edff),
'illusioner':('Nachtgeborener · Illusionist',0x8263a8,0xcbd6ed,0x492c74,0x91ceff),
'piglin_brute':('Hochbergtauren · Geweihträger',0x754533,0x302127,0x496b77,0xe5ac46),
'husk':('Mag’har · Wüstenork',0xa0613d,0x332427,0x8c3624,0xf7a132),
'parched':('Zandalaritroll · Sonnenjäger',0x628b80,0x27595d,0xb36a24,0xffce53),
'witch':('Vulpera · Alchemistin',0xc56c34,0x643323,0x543165,0x99d86d),
'wither_skeleton':('Irdene · Basaltwache',0x494654,0x2e2635,0xa34b2b,0xff9434),
'bogged':('Haranir · Moorwache',0x79677c,0x253429,0x70863d,0x9add5a),
'stray':('Frosttroll',0x7197af,0x426174,0x425878,0x99eaff),
'zombified_piglin':('Untoter Goldsucher',0x899277,0x393533,0x795141,0x83d994),
'villager':('Zwerg',0xd69369,0x8e4625,0x2d6466,0x6daab0),
'wandering_trader':('Zwerg · Karawanenmeister',0xc78c67,0x625351,0x304c78,0x62adbb)}
monsters={'ghast':'Aschegeist','creeper':'Dornenläufer','warden':'Tiefenwacht','slime':'Mooskern','magma_cube':'Glutkern','creaking':'Dornendruide','ender_dragon':'Dämmerdrache','enderman':'Nachtläufer','shulker':'Runenpanzer','wither':'Basaltfürst','blaze':'Sonnenflamme','breeze':'Sturmkrone'}
beasts={'camel_husk':'Wüstenkarawane','ravager':'Belagerungsbestie','zoglin':'Knocheneber','hoglin':'Kampfeber','guardian':'Riffpanzer','elder_guardian':'Korallenkönig','zombie_nautilus':'Geistermuschel','zombie_nautilus_coral':'Korallenmuschel','zombie_horse':'Totenross','phantom':'Frostschwinge','spider':'Netzwache','cave_spider':'Giftwache','endermite':'Kristallmilbe','silverfish':'Schieferkriecher'}
class Raider(Figure):
 def mask(self,role):
  self.parts.pop('head',None);self.parts.pop('nose',None)
  self.start('head',True)
  self.cranium()
  b=self.box
  troll=role in ('troll','sun','frost')
  elf=role in ('light','night','wood')
  bull=role in ('horn','antler')
  beast=bull or role in ('panda','fox','dragon','deadpanda')
  dead=role in ('dead','stone','deadpanda')
  gob=role=='gob'
  # Cut planes at the temple and under the jaw keep the face legible from the side.
  b(0,.82,.078,.592,.244,.269,SHADE)
  b(0,.09,.478,.819,.201,.75,HAIR if not dead else SHADE)
  if troll or gob or elf or dead:
   b(0,.539,-.068,.148 if elf else .184,.306,.209,SKIN,(-18,0,0))
   b(0,.61,-.162,.166 if elf else .245,.102,.127,LIT)
   b(0,.742,-.093,.228 if elf else .42,.036 if elf else .072,.116,INK)
  if beast:
   d=.43 if bull else .367 if role in ('fox','dragon') else .269
   w=.669 if bull else .45
   b(0,.72,-.06,w,.309,d,LIT if bull or role=='dragon' else IVORY)
   b(0,.653,-.078-d/2,w*.68,.122,.091,HAIR if bull else INK)
   b(0,.799,-.072-d/2,.27,.034,.028,INK)
   if bull:
    for s in (-1,1):
     b(s*.136,.689,-.354,.055,.12,.038,GOLD)
    b(0,.762,-.358,.299,.044,.04,GOLD)
  for s in (-1,1):
   if role in ('panda','deadpanda'):
    b(.413*s,.082,.406,.262,.275,.232,HAIR,(0,0,32*s))
    b(.425*s,.082,.302,.141,.15,.062,EAR,(0,0,32*s))
    b(.23*s,.45,-.005,.261,.306,.104,HAIR,(0,0,-s*28))
   elif bull:
    b(.543*s,.456,.344,.302,.137,.178,SKIN,(0,0,23*s))
    b(.484*s,.176,.394,.245,.224,.267,BRONZE,(0,0,s*26))
    b(.625*s,.12,.394,.274,.193,.19,TOOTH,(0,0,-s*14))
    b(.795*s,-.013,.395,.142,.338,.145,IVORY,(0,0,s*24))
    if role=='antler':
     b(.875*s,-.228,.398,.082,.187,.089,IVORY,(0,0,s*14))
     b(.718*s,-.201,.394,.079,.255,.079,TOOTH,(0,0,-s*29))
    b(s*.36,.635,.019,.168,.469,.245,HAIR,(0,s*18,s*12))
   elif role=='dragon':
    b(s*.364,.174,.521,.183,.609,.17,BRONZE,(-40,0,s*24))
    b(s*.506,-.137,.835,.094,.415,.121,IVORY,(-53,0,s*19))
    for j in range(3):b(.519*s,.434+.126*j,.315+.062*j,.221,.115,.423,ACCENT,(-26,22*s,12*s))
   elif role=='fox':
    b(s*.428,.106,.424,.255,.446,.173,SKIN,(0,0,s*24))
    b(s*.533,-.103,.421,.139,.209,.143,HAIR,(0,0,s*26))
    b(s*.438,.051,.337,.109,.299,.046,EAR,(0,0,s*24))
    b(s*.373,.631,.086,.238,.197,.282,IVORY,(0,22*s,-21*s))
   elif gob or elf or troll or role=='wood':
    length=.49 if gob else .385 if troll else .419
    b(.547*s,.42,.367,length,.178 if gob else .11,.122,SKIN,(0,-s*16,-s*25))
    b(.682*s,.329,.401,length*.65,.098 if gob else .058,.085,LIT,(0,-s*15,-s*29))
    b(.556*s,.425,.309,length*.59,.066,.048,EAR,(0,-s*14,-s*24))
    b(.556*s,.505,.319,.047,.093,.051,GOLD)
   else:
    b(.413*s,.332,.307,.183,.462,.405,HAIR,(0,0,-s*9))
   eye=.469 if beast else .407
   b(.217*s,eye,-.053,.233,.122 if not dead else .202,.085,INK,(0,0,-s*13))
   b(.213*s,eye,-.101,.145 if not dead else .107,.061 if elf else .078,.041,EYE,(0,0,-s*13))
   if not dead and not elf:b(.198*s,eye,-.127,.039,.068,.017,INK)
   b(s*.223,eye-.101,-.048,.328,.085,.141,HAIR if elf or bull else LIT,(0,s*7,-s*16))
   if troll:
    b(s*.24,.749,-.169,.101,.233,.113,TOOTH,(14,0,s*32))
    b(s*.333,.587,-.217,.066,.215,.068,IVORY,(11,0,s*20))
   if elf:
    b(s*.389,.528,.192,.157,.754,.358,HAIR,(-9,s*18,s*7))
    b(s*.387,.796,.117,.161,.06,.237,GOLD)
   if dead:
    for j in range(2):b(s*(.055+j*.112),.764,-.146,.085,.104-.022*j,.075,IVORY if role!='stone' else EDGE)
   if role=='stone':
    b(.354*s,.492,.025,.17,.487,.187,STEEL,(0,s*27,s*9))
    b(.233*s,.889,-.008,.191,.414,.268,SHADE,(8,0,s*12))
   if role=='wood':
    b(s*.508,.244,.637,.115,.528,.121,HAIR,(-27,0,s*37))
    b(s*.626,.094,.739,.156,.286,.102,ACCENT,(0,0,s*28))
   if role in ('dead','deadpanda'):
    b(s*.343,.582,-.002,.154,.217,.203,SHADE,(0,s*17,s*25))
    b(s*.371,.699,.282,.117,.621,.187,HAIR,(-18,0,s*9))
  if role=='dead':
   for j in range(4):b(-.304+.182*j,.178,.24,.148,.313+j*.038,.33,HAIR,(-17,0,24))
   b(0,.94,-.064,.361,.114,.203,SKIN,(12,0,-6))
   b(.097,.82,-.174,.069,.156,.042,GEM,(0,0,10))
  if role=='stone':
   b(0,.975,-.084,.326,.403,.266,SHADE)
   b(0,1.103,-.088,.345,.079,.285,BRONZE)
   self.faceted(0,.201,-.011,.209,STEEL,EYE)
  if gob:
   b(0,.168,.455,1.026,.117,.94,LEATHER)
   for s in (-1,1):
    b(s*.212,.164,-.024,.238,.193,.137,BRONZE)
    b(s*.212,.164,-.109,.158,.121,.052,GEM)
  if troll or bull:
   for j in range(4):b(0,.075,.137+j*.2,.222,.421-j*.035,.214,HAIR,(-29,0,0))
  if elf or role in ('sun','dragon'):
   b(0,.189,.484,.949,.074,.986,GOLD if role!='wood' else BRONZE)
   self.faceted(0,.194,-.042,.162,GOLD,EYE)
   for s in (-1,1):b(.284*s,.136,.021,.077,.297,.091,BRONZE,(0,0,28*s))
  if role=='sun':
   for j in range(-2,3):b(.167*j,-.086,.362,.109,.572-.084*abs(j),.105,GOLD,(-9,0,19*j))
  if role=='frost':
   b(0,.157,.519,1.009,.193,1.023,ACCENT)
  if role=='wood':
   for j in range(3):
    b(.181*j,.018,.27+j*.102,.079,.254,.081,TOOTH)
    b(.181*j,-.097,.27+j*.102,.237,.094,.207,RED if j==0 else ACCENT,(3,0,-j*11))
  if role in ('panda','deadpanda'):
   b(0,.226,.503,.981,.085,1.037,ACCENT)
   self.faceted(0,.212,-.053,.124,BRONZE,RED)
  if role=='fox':
   # Retain the joint used for the potion, but keep the new muzzle unobstructed.
   self.start('nose',True);b(0,-.196,.036,.934,.286,.469,INK)
  elif 'nose' in self.mp:
   self.start('nose',True);b(0,-.333,.447,.64,.325,.614,SKIN)
  if self.kind in ('piglin','piglin_brute','zombified_piglin'):
   for part in ('left_ear','right_ear'):
    if self.path(part) in self.rig['bounds']:
     self.start(part,True);b(0,.126,.487,.731,.231,.588,GOLD)
 def make(self):
  k=self.kind
  if k in ('villager','wandering_trader'):return self.dwarf()
  super().make()
  if self.k.endswith('_no_hat'):return self.finish()
  role=dict(drowned='dead',vindicator='horn',skeleton='troll',evoker='light',pillager='gob',piglin='panda',vex='dragon',illusioner='night',piglin_brute='antler',parched='sun',witch='fox',wither_skeleton='stone',bogged='wood',stray='frost',zombified_piglin='deadpanda').get(k)
  if role:
   self.mask(role)
   # A clan tabard or shoulder mantle ties the face palette into the original moving rig.
   if k!='vex':
    self.start('body')
    self.box(0,.164,.5,1.074,.159,1.211,ACCENT)
    self.box(0,.236,.499,1.086,.034,1.23,BRONZE)
    self.box(0,.388,-.061,.351,.493,.152,ACCENT)
    self.faceted(0,.295,-.166,.152,BRONZE,GEM if role not in ('dead','stone') else EYE)
    if role in ('troll','sun','frost','light','night','wood','gob','dead','stone'):
     for s,part in ((-1,'right_arm'),(1,'left_arm')):
      self.start(part)
      self.box(0,.101,.5,1.093,.218,1.115,STEEL if role=='stone' else ACCENT)
      self.box(0,.189,.5,1.131,.065,1.152,BRONZE)
      self.box(0,.952,.5,1.036,.107,1.061,SKIN)
  if k in ('zombie','husk','giant','zombie_villager'):
   self.start('head')
   for s in (-1,1):
    self.box(s*.337,.541,-.122,.094,.033,.031,RED,(0,0,-s*28))
    self.box(s*.35,.583,-.122,.071,.023,.032,RED,(0,0,-s*28))
   self.start('body')
   self.box(-.192,.357,-.059,.143,.777,.183,LEATHER,(0,0,24))
   self.faceted(-.153,.304,-.14,.135,BRONZE,RED)
  if k in monsters:self.creature(k)
  return self.finish()
 def creature(self,k):
  b=self.box
  if k in ('ender_dragon','creaking','warden','enderman','creeper','blaze','breeze'):
   self.start('head',index=1 if k in ('ender_dragon','breeze') else 0)
   if k in ('creaking','warden','ender_dragon'):
    for s in (-1,1):
     b(.411*s,.072,.571,.135,.504,.147,HAIR if k=='creaking' else STEEL,(-24,0,s*28))
     b(.578*s,-.158,.661,.123,.23,.112,ACCENT if k=='creaking' else GEM,(-13,0,s*54))
   elif k=='enderman':
    for s in (-1,1):
     b(.537*s,.461,.511,.32,.102,.127,SKIN,(0,0,-31*s))
     b(.678*s,.376,.509,.139,.059,.071,GEM,(0,0,-31*s))
   elif k=='creeper':
    self.start('body')
    for s in (-1,1):
     for i in range(3):b(.431*s,.156+.219*i,.934,.149,.27,.227,ACCENT,(-35,0,19*s))
   else:
    for j in range(-2,3):b(.173*j,.029,.55,.113,.47-.081*abs(j),.15,GOLD if k=='blaze' else EDGE,(-19,0,j*17))
  elif k=='wither':
   for j in range(1,4):
    self.start('head'+str(j))
    for s in (-1,1):b(.338*s,.074,.489,.111,.56,.163,STEEL,(-25,0,s*21))
  elif k=='ghast':
   self.start('body')
   for s in (-1,1):
    for j in range(3):b(.525*s,.392+j*.113,.428,.216,.069,.324,TOOTH,(0,-s*22,19*s))
  elif k=='shulker':
   self.start('lid')
   for s in (-1,1):b(.381*s,.831,.499,.124,.125,1.033,BRONZE,(0,0,45))
  elif k=='slime':
   self.start('body')
   for j in (-1,0,1):b(.217*j,.031,.491,.161,.469-.13*abs(j),.187,GEM,(0,0,j*28))
  elif k=='magma_cube':
   for i in range(1,9):
    self.start('segment'+str(i))
    b(.318*(-1)**i,.5,-.009,.152,.88,.041,RUNE)
class Warbeast(wild.Model):
 def make(self):
  super().make();k=self.animal;b=self.box
  if k in ('guardian','elder_guardian'):
   self.start('body')
   for s in (-1,1):
    for j in range(3):b(.319*s,.103,.188+.25*j,.135,.337 if k=='elder_guardian' else .23,.143,wild.TEAL if j==1 else wild.HORN,(17,0,s*21))
  elif k in ('spider','cave_spider','silverfish','endermite'):
   self.start('body' if 'spider' in k else 'body2')
   for s in (-1,1):
    b(.299*s,.037,.5,.198,.157,.627,wild.MANE,(0,0,s*19))
    b(.312*s,-.041,.409,.105,.112,.245,wild.RED if k=='spider' else wild.TEAL,(0,0,s*19))
  elif k=='phantom':
   self.start('head')
   for s in (-1,1):b(s*.455,.16,.75,.188,.579,.899,wild.TIP,(-21,0,s*27))
  elif 'nautilus' in k:
   self.start('shell')
   for s in (-1,1):
    b(.491*s,.495,.438,.092,.408,.261,wild.GOLD,(45,0,0))
    b(.536*s,.495,.438,.039,.244,.17,wild.TEAL,(45,0,0))
  elif k in ('ravager','zoglin','hoglin','camel','zombie_horse'):
   self.start('body')
   for s in (-1,1):
    b(.452*s,.297,.241,.179,.456,.321,wild.HOOVES,(0,0,s*12))
    b(.525*s,.293,.24,.067,.257,.16,wild.GOLD,(45,0,0))
    b(.558*s,.293,.24,.04,.162,.09,wild.RED if k in ('ravager','hoglin') else wild.TEAL,(45,0,0))
  return dict(textureSize=[1024,1024],models=list(self.parts.values()))
def emit():
 out=dest/'cem';out.mkdir(exist_ok=True)
 db={};colours={};bind={}
 def save(name,m,title):
  obj=m.make()
  (out/(name+'.jem')).write_text(json.dumps(obj,separators=(',',':')))
  db[name]=dict(title=title,model=m.k,parts=m.bind)
 for k in rig:
  f=Raider(k)
  if f.kind not in roles and f.kind not in monsters:continue
  name=key(k)
  save(name,f,roles[f.kind][0] if f.kind in roles else monsters[f.kind])
  if f.kind in roles:
   for skin,r in textures.items():
    if r==family(k):
     colours[skin]=dict(palette=roles[f.kind][1:],cells=cells[r],name=f.kind)
     bind[name]=skin
  else:bind[name]=next(t for t,r in textures.items() if r==family(k))
 for k in wild.rig:
  base=k.removesuffix('_baby')
  if base not in beasts:continue
  save(k,Warbeast(k),beasts[base])
  bind[k]=next(t for t,r in wild.textures.items() if r==k)
 save('camel_husk',Warbeast('camel'),beasts['camel_husk'])
 bind['camel_husk']='entity/camel/camel_husk'
 for name,info in db.items():info['skin']=bind[name]
 (dest/'materials.json').write_text(json.dumps(colours))
 (dest/'models.json').write_text(json.dumps(db))
 print('JEM',len(db),'skin palettes',len(colours))
 assert connected({k:v for k,v in wild.rig.items() if k.removesuffix('_baby') in beasts or k=='camel'},Warbeast)
 return db
if __name__=='__main__':emit()
