from inventory import *
from zipfile import ZipFile, ZIP_STORED, ZIP_DEFLATED
import os,struct,sys,concurrent.futures,shutil
modes=[64,128,256,512]
add=['item/'+k+'torch' for k in ('','soul_','redstone_','copper_')]
scaled={size:{str(p.relative_to('scaled/'+str(size))).replace('\\','/')[:-4]:p for p in Path("scaled",str(size)).rglob("*.png")} for size in modes}
texture='assets/minecraft/textures/'
prefix='World of Minecraft - Echoes of the Overworld'
def assemble(size):
 files={}
 for d in modes:
  if d<=size:files.update(scaled[d])
 assert set(files)==set(data)|set(add),set(data)-set(files)
 head=f'{prefix} - {size}x.zip'
 out=Path('../outputs')/head
 tmp=Path('stage')/head;tmp.parent.mkdir(exist_ok=True)
 count=Counter()
 manifest=[]
 with ZipFile(tmp,'w',compression=ZIP_STORED,allowZip64=True) as zip:
  def put(k,x):
   if isinstance(x,dict):x=json.dumps(x,ensure_ascii=False,indent=2)
   zip.writestr(k,x,compress_type=ZIP_DEFLATED)
  put("pack.mcmeta",{"pack":{"min_format":[97,1],"max_format":[97,1],"description":{"text":f"Echoes of the Overworld  •  {size}×","color":"#f5c46b","extra":[{"text":"\nFantasy  •  Java 26.3  •  v2.0","color":"#79e5ee"}]}}})
  zip.write("build/pack.png","pack.png")
  for n,p in sorted(files.items()):
   name=texture+n+".png";typ=n.split('/')[0]
   with open(p,"rb") as png:w,h=struct.unpack('>II',png.read(24)[16:24])
   if typ in ['block','item']:
    assert w==size and h%size==0,(size,n,w,h,p)
   meta={}
   if n in data:
    vw,vh,old,m=data[n]
    for k in ['texture','gui','villager']:
     if k in m:meta[k]=m[k]
    if typ=='gui' and 'animation' in m:
     anim=m['animation'].copy()
     if 'width' in anim:anim['width']=int(anim['width']*w/vw)
     if 'height' in anim:anim['height']=int(anim['height']*h/vh)
     meta['animation']=anim
    if typ=='particle' and 'animation' in m:meta['animation']=m['animation']
    for src in ('build','expanded'):
     custom=Path(src,name+'.mcmeta')
     if custom.exists():meta.update(json.loads(custom.read_text(encoding="utf-8-sig")))
   if typ in ['block','item'] and h!=w:assert 'animation' in meta,(n,p,w,h)
   if 'animation' in meta:
    count['anim']+=1
    anim=meta['animation'];ww=anim.get('width',min(w,h) if not 'height' in anim else w);hh=anim.get('height',min(w,h) if not 'width' in anim else h)
    assert w%ww==0 and h%hh==0,(n,w,h,ww,hh)
    for i in anim.get('frames',[]): assert (i['index'] if isinstance(i,dict) else i)<(w//ww)*(h//hh)
   if meta:put(name+'.mcmeta',meta)
   zip.write(p,name)
   count[typ]+=1
   manifest.append(f'{n}.png\t{w}\t{h}')
  for p in Path("build/assets/minecraft/models").rglob("*.json"):zip.write(p,p.relative_to('build').as_posix())
  for p in Path("expanded/assets/realms").rglob("*.png"):zip.write(p,p.relative_to('expanded').as_posix())
  put('Gestaltung.txt',Path('Notes.txt').read_text(encoding='utf-8-sig'))
  put('Texturen.tsv','Datei\tBreite\tHöhe\n'+'\n'.join(manifest))
  hint='Die Ausgabe mit 512× benötigt einen Texturatlas mit 32.768 Pixeln Seitenlänge und sehr viel Grafik- und Arbeitsspeicher. Wenn sie sich nicht laden lässt, verwende 256×.' if size==512 else ''
  put('Liesmich.txt',f"""WORLD OF MINECRAFT – ECHOES OF THE OVERWORLD
Version 2.0  •  Java Edition 26.3  •  {size}×

Diese ZIP enthält das gesamte Paket. Wähle genau eine Auflösung aus.
Eine Installation der ersten Ausgabe, Mods oder Shader sind nicht erforderlich.

1. Lege die ZIP unverändert in den Ordner „resourcepacks“.
2. Öffne in Minecraft „Optionen“ und dann „Ressourcenpakete“.
3. Aktiviere die Ausgabe mit {size}× und verschiebe sie ganz nach oben.
4. Deaktiviere andere Ausgaben des Pakets und bestätige mit „Fertig“.

{hint}

Enthalten sind alle 3.964 PNG-Pfade unter assets/minecraft/textures der
Java Edition 26.3, vier zusätzliche Fackelbilder mit eigenen Modellen
und 15 Motive für die Realms-Galerie. Alle 1.300 Block- und 831
Gegenstandstexturen nutzen {size} × {size} Pixel je Einzelbild.
Für Animationen stehen die Einzelbilder in Streifen untereinander.
Figuren, Oberflächen, Schrift und Spezialeffekte nutzen eigene Bildmaße.
Die Datei Texturen.tsv listet die jeweiligen Abmessungen auf.

Eigene Fantasy-Motive für die vorhandenen Spielmodelle. Verschiedene
Farben, Zustände und Tierarten verwenden gemeinsame Grundmotive.
Persönliche Skins und Inhalte von Mods oder Servern können Vorrang haben.
Inoffizielles Fanprojekt. Kein offizielles Minecraft- oder Blizzard-Produkt.
""")
 assert count['block']==1300 and count['item']==835 and count['entity']==743
 assert not out.exists(),str(out)
 tmp.replace(out)
 print(size,out.stat().st_size,count,flush=True)
if __name__=='__main__':
 with concurrent.futures.ThreadPoolExecutor(3) as pool:list(pool.map(assemble,[int(i) for i in sys.argv[1:]] or modes))
