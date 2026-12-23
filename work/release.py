from pathlib import Path
import zipfile as z,json,sys,struct
out=Path('../outputs')
rows=[line.split('|') for line in Path('enchants.txt').read_text(encoding='utf-8-sig').splitlines() if line.strip()]
for s in sys.argv[1:]:
 old=out/f'World of Minecraft - Echoes of the Overworld - {s}x.zip'
 name=f'World of Minecraft - Runefall - {s}x.zip'
 dest=Path('stage')/name
 t='assets/minecraft/textures/'
 replacements={t+k+'.png':Path('scaled/64')/(k+'.png') for k in ('font/ascii','font/accented','font/nonlatin_european','gui/title/edition')}
 for k in ['snowball','sulfur_cube_bucket']:replacements[t+'item/'+k+'.png']=Path('scaled',s,'item',k+'.png')
 glow=Path('etf',s)
 extras={t+p.relative_to(glow).as_posix():p for p in sorted(glow.rglob('*.png'))}
 for key,*_ in rows:
    file='item/runefall/'+key+'.png'
    extras[t+file]=Path('scaled',s,file)
 with z.ZipFile(old) as src,z.ZipFile(dest,'w',allowZip64=True) as dst:
  def put(k,x): dst.writestr(k,json.dumps(x,ensure_ascii=False,separators=(',',':')) if isinstance(x,dict) else x, compress_type=z.ZIP_DEFLATED)
  for entry in src.infolist():
   k=entry.filename
   if k in replacements: dst.write(replacements[k],k)
   elif k=='pack.mcmeta': put(k,{'pack':{'min_format':[97,1],'max_format':[97,1],'description':{'text':f'World of Minecraft – Runefall  •  {s}×','color':'#ffd477','extra':[{'text':'\nJava 26.3  •  43 Zauberfarben  •  v2.0','color':'#71dedb'}]}}})
   elif k=='Texturen.tsv':
      lines=src.read(entry).decode('utf-8-sig').splitlines()
      table={a.split('\t')[0]:a for a in lines[1:]}
      for fn,p in {**replacements,**extras}.items():
       with p.open('rb') as png:w,h=struct.unpack('>II',png.read(24)[16:24])
       tbl=fn[len(t):]
       table[tbl]=f'{tbl}\t{w}\t{h}'
      put(k,lines[0]+'\n'+'\n'.join(sorted(table.values()))+'\n')
   elif k in ('Liesmich.txt','Gestaltung.txt'):
     text=src.read(entry).decode('utf-8-sig').replace('Echoes of the Overworld','Runefall').replace('ECHOES OF THE OVERWORLD','RUNEFALL')
     if k=='Liesmich.txt':
      text+="""
Runefall
Die Schrift ist eine eigene Fantasy-Serifenschrift mit hochauflösenden
lateinischen Zeichen. Der Schneeball und der Eimer mit Schwefelwürfel
haben eigene Symbole. Die 43 Buchfarben und ihre Reihenfolge stehen in
Zauberfarben.txt. Bei einer Kombination entscheidet der erste Treffer.
Jede Stufe derselben Verzauberung hat die gleiche Farbe und das gleiche Wappen.
Die Modelle gelten für die in einem verzauberten Buch gespeicherten Zauber.

Mit Entity Texture Features (ETF) und aktivierten Leuchttexturen erscheinen
zusätzliche leuchtende Details an ausgewählten Kreaturen. Ohne ETF bleibt
das normale Erscheinungsbild erhalten. Eigene Mobmodelle sind nicht nötig.
https://github.com/Traben-0/Entity_Texture_Features/blob/ETF-Main/.github/README-assets/EMISSIVE_GUIDE.md

Ein Teil der 512×-Motive wurde aus kleineren Vorlagen mit ergänzter
Feinstruktur berechnet. Die Spielmodelle behalten ihre gewohnten Formen.
"""
     else:
      additional=Path('Zusatz.txt').read_text(encoding='utf-8-sig')
      for note in additional.split('\n\n'):
       if note and note not in text:text+='\n\n'+note
     put(k,text)
   else:dst.writestr(k,src.read(entry),compress_type=entry.compress_type)
  for path,img in extras.items(): dst.write(img,path)
  put("assets/minecraft/optifine/emissive.properties","suffix.emissive=_e\n")
  tree={'type':'minecraft:model','model':'minecraft:item/enchanted_book'}
  for key,de,co,icon in reversed(rows):
    path='item/runefall/'+key
    put('assets/minecraft/models/'+path+'.json',{'parent':'minecraft:item/generated','textures':{'layer0':'minecraft:'+path}})
    tree={'type':'minecraft:condition','property':'minecraft:component','predicate':'minecraft:stored_enchantments','value':[{'enchantments':'minecraft:'+key}],'on_true':{'type':'minecraft:model','model':'minecraft:'+path},'on_false':tree}
  put('assets/minecraft/items/enchanted_book.json',{'model':tree})
  put('Zauberfarben.txt','World of Minecraft – Runefall  |  Java 26.3\n\nDie Farbe gilt für alle Stufen. Trägt ein Buch mehrere Verzauberungen,\nbestimmt der erste passende Eintrag in dieser Liste den Einband.\nSchärfe ist blau, Reparatur grün und Effizienz gelb.\nDie Farbcodes bezeichnen den Grundton vor Licht und Schatten.\n\n'+'\n'.join(f'{i:2}. {de:<29}   #{co.upper()}   minecraft:{key}' for i,(key,de,co,icon) in enumerate(rows,1))+'\n')
 dest.replace(out/name)
 print('Fertig',name,flush=True)

