"""Pack titles are ZIP basenames. Only the two lines below belong in pack.mcmeta."""
from pathlib import Path
from zipfile import ZipFile
from PIL import Image
import base64,json,io,os,re
here=Path(__file__).resolve().parent
output=here.parent/'outputs/Pre10-Vorschau'
defaults={'name':'Runefall','mc':'26.3','version':'pre10','size':'512','line2':'World of Minecraft','line3':'3D-Modelle mit EMF & ETF','gold':'#eace92','teal':'#95b9ac'}
def title(n,d=defaults):return f"{d['name']}-{d['mc']}-{n}x-{d['version']}.zip"
def description(n,d=defaults):
 def text(k):
  values={**d,'size':str(n)+'x'}
  return re.sub(r'\{(name|mc|version|size)\}',lambda m:values[m[1]],d[k].strip())
 return {'text':text('line2'),'color':d['gold'],'extra':[{'text':'\n'+text('line3'),'color':d['teal']}]}
def metrics():
 mc=Path(os.environ['APPDATA'])/'.minecraft'
 with ZipFile(mc/'versions/26.3/26.3.jar') as jar,ZipFile(here.parent/'outputs/Kiesvorschau/Runefall-Kies-26.3-128x.zip') as pack:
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
 for key,obj in [('METRICS',chars),('DEFAULTS',defaults),('TEMPLATE',meta)]:
  page=page.replace('/*'+key+'*/',json.dumps(obj,ensure_ascii=True))
 (output/'Packgenerator.html').write_text(page.replace('LOGO64',icon),encoding='utf-8')
 for n in (64,128,256,512):
  d=description(n)
  widths=[width(t,chars) for t in (title(n),d['text'],d['extra'][0]['text'][1:])]
  print(title(n),widths)
  assert max(widths)<=151
if __name__=='__main__':build()
