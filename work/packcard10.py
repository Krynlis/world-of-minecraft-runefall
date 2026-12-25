"""Pack titles are ZIP basenames. Only the two lines below belong in pack.mcmeta."""
from pathlib import Path
from zipfile import ZipFile
from PIL import Image
import base64,json,io,os,re
here=Path(__file__).resolve().parent
output=here.parent/'outputs/Pre10-Vorschau'
brand='World of Minecraft: Battle of Steve'
def rebrand_legacy(text):
 # Historical GitHub archives still have the original headings and resource paths.
 return (text.replace('World of Minecraft – Runefall',brand)
             .replace('WORLD OF MINECRAFT – RUNEFALL',brand)
             .replace('den Runefall-Texturen','den Texturen des Pakets')
             .replace('Runefall',brand))

defaults={'name':brand,'mc':'26.3','version':'pre10','size':'512','gold':'#ffcb61','teal':'#95b9ac'}
# These same segments drive the pack build and the offline editor, including reset.
# None follows the line's base color so the name and subtitle remain editable.
separator=(' - ','#ffffff')
presets=[
 [[('{mc}','#ff6464'),separator,('{head}',None)],
  [(subtitle,None),separator,('By Krynlis','#ff94ce')]]
 for subtitle in ('{subtitle}','Redstone','Zwergenhallen','Runenmagie','EMF + ETF')
]
def title(n,d=defaults):
 name=re.sub(r'\s*:\s*',' - ',d['name'])
 return f"{name}-{d['mc']}-{n}x-{d['version']}.zip"
def archived(directory,n):
 current=directory/title(n)
 return current if current.exists() else directory/f'World of Minecraft-26.3-{n}x-pre10.zip'
def description(n,d=defaults):
 main,colon,sub=d['name'].partition(':')
 values={**d,'size':str(n)+'x','head':main.strip()+colon,'subtitle':sub.strip() or 'Battle of Steve'}
 runs=[]
 for i,parts in enumerate(presets[0]):
  for j,(text,color) in enumerate(parts):
   content=re.sub(r'\{(name|mc|version|size|head|subtitle)\}',lambda m:values[m[1]],text)
   runs.append({'text':('\n' if i and not j else '')+content,'color':color or d[('gold','teal')[i]]})
 return {**runs[0],'extra':runs[1:]}
def render_lines(desc):
 return (desc['text']+''.join(part['text'] for part in desc['extra'])).split('\n')
def metrics():
 mc=Path(os.environ['APPDATA'])/'.minecraft'
 with ZipFile(mc/'versions/26.3/26.3.jar') as jar,ZipFile(here.parent/'outputs/Kiesvorschau/World-of-Minecraft-Battle-of-Steve-Kies-26.3-128x.zip') as pack:
  metrics={' ':[4,4]}
  for spec in json.loads(jar.read('assets/minecraft/font/include/default.json'))['providers']:
   if not spec.get('file','').endswith('.png'):continue
   name='assets/minecraft/textures/'+spec['file'].split(':')[-1]
   sheets=[Image.open(io.BytesIO(f.read(name))).convert('RGBA').getchannel(3) for f in (jar,pack)]
   for j,line in enumerate(spec['chars']):
    for i,c in enumerate(line):
     if c in metrics or ord(c)<32 or ord(c)>383 and c not in '•–—×·§♥◆★✦→':continue
     advances=[]
     for sheet in sheets:
      w,h=sheet.width//len(line),sheet.height//len(spec['chars'])
      box=sheet.crop((i*w,j*h,(i+1)*w,(j+1)*h)).getbbox()
      advances.append(int((box[2] if box else w)*spec.get('height',8)/h+.5)+1)
     metrics[c]=advances
  icon=base64.b64encode(pack.read('pack.png')).decode()
  meta=json.loads(pack.read('pack.mcmeta'))
  return metrics,icon,meta
def width(s,chars):return max(sum(chars.get(c,[9,9])[a] for c in s) for a in range(2))
def build():
 chars,icon,meta=metrics()
 output.mkdir(parents=True,exist_ok=True)
 page=(here/'packcard10.html').read_text(encoding='utf-8')
 meta['pack']['description']=description(int(defaults['size']))
 for key,obj in [('METRICS',chars),('DEFAULTS',defaults),('TEMPLATE',meta),('PRESETS',presets)]:
  page=page.replace('/*'+key+'*/',json.dumps(obj,ensure_ascii=True).replace('<',r'\u003c'))
 (output/'Packgenerator.html').write_text(page.replace('LOGO64',icon),encoding='utf-8')
 for n in (64,128,256,512):
  d=description(n)
  widths=[width(t,chars) for t in [title(n),*render_lines(d)]]
  print(title(n),widths)
  # Minecraft truncates the separate ZIP title, only the description can wrap.
  assert len(widths)==3 and max(widths[1:])<=151
if __name__=='__main__':build()
