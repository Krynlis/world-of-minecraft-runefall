"""Check the real 26.3 dispatch table, item icons, signal modes and offline generator."""
import json,os,subprocess,io
from pathlib import Path
from zipfile import ZipFile
from PIL import Image
from packcard10 import output,title,description,metrics,width
from redstone10 import generate,prefix
os.chdir(Path(__file__).parent)
expected=generate()
root=Path(os.environ['APPDATA'])/'.minecraft'
mc=ZipFile(root/'versions/26.3/26.3.jar')
chars,_,_=metrics()
for size in (512,256,128,64):
 with ZipFile(output/title(size)) as pack:
  for path,body in expected.items():assert pack.read(path)==body,path
  def read(k):return json.loads(pack.read(prefix+k+'.json'))
  def png(k):
   im=Image.open(io.BytesIO(pack.read(prefix+'textures/'+k+'.png'))).convert('RGBA')
   assert im.size==(size,size)
   return im
  desc=json.loads(pack.read('pack.mcmeta'))['pack']['description']
  assert desc==description(size)
  assert max(width(s,chars) for s in (title(size),desc['text'],desc['extra'][0]['text'][1:]))<=151
  count=0
  for k in ('lever','comparator','repeater','redstone_torch','redstone_wall_torch','tripwire_hook','observer'):
   states=json.loads(mc.read(prefix+'blockstates/'+k+'.json'))['variants']
   count+=len(states)
   for state,ref in states.items():
    model=read('models/'+ref['model'].split(':')[-1])
    for texture in model['textures'].values():
     if texture.startswith('#'):continue
     assert prefix+'textures/'+texture.split(':')[-1]+'.png' in pack.namelist()
    elements=model['elements']
    def slot(i):
     u,v=elements[i]['faces']['north']['uv'][:2]
     return int(u//4)+4*int(v//4)
    if k=='comparator':
     assert (slot(-1)==5)==('mode=subtract' in state)
     assert (slot(3)==5)==('powered=true' in state)
     assert slot(3)==slot(6)
    if k=='repeater':
     assert (slot(3)==5)==('powered=true' in state)
     assert (slot(-1)==14)==('locked=true' in state)
     assert abs((elements[-1]['from'][2]+elements[-1]['to'][2])/2-(5+int(state[6])*2))<.001
    if k=='lever':assert (slot(-1)==5)==('powered=true' in state)
    if 'torch' in k:assert (slot(-1)==5)==('lit=true' in state)
  for k in ('lever','comparator','repeater','redstone_torch','tripwire_hook'):
   h=png('item/'+k).getchannel(3).histogram()
   assert h[0]>0 and h[255]>0 and not sum(h[1:255])
   switch=read('items/'+k)['model']
   for key in (switch['cases'][0]['model'],switch['fallback']):read('models/'+key['model'].split(':')[1])
  for i in [0,1]:
   trace=png('block/redstone_dust_line'+str(i))
   assert trace.getbbox()[1::2]==(0,size)
   assert trace.crop((0,0,size,1)).tobytes()==trace.crop((0,size-1,size,size)).tobytes()
  print(size,count,'state mappings, 5 icons, 2 dust lines OK')
# Exercise browser-independent portions of the exported HTML in Node, using a real pack.
script=r"""
const fs=require('fs'),path='../outputs/Pre10-Vorschau/',h=fs.readFileSync(path+'Packgenerator.html','utf8').split('<script>')[1].split('</script>')[0]
const body=h.slice(0,h.indexOf('let last='))+h.slice(h.indexOf('function width'),h.indexOf('function fit'))+h.slice(h.indexOf('function describe'),h.indexOf("$('save').onclick"))+'\nreturn {repackage,defaults,width,presets}'
const {repackage,defaults,width,presets}=new Function(body)()
for(let pair of presets)for(let text of pair)if(width(text.replace('{name}','Runefall').replace('{size}','512x').replace('{mc}','26.3').replace('{version}','pre10'))>151)throw Error(text)
async function test(){
 let file=await fs.openAsBlob(path+'Runefall-26.3-64x-pre10.zip')
 let edited=await repackage(file,{d:defaults,a:'Für die Zwerge',b:'Die Runen leuchten'})
 fs.writeFileSync('rev10/pulse/roundtrip.zip',new Uint8Array(await edited.arrayBuffer()))
}
test().catch(e=>{console.error(e);process.exitCode=1})
"""
subprocess.run(['node','-e',script],check=True)
test=Path('rev10/pulse/roundtrip.zip')
with ZipFile(output/title(64)) as z,ZipFile(test) as edited:
 assert edited.testzip() is None
 assert edited.namelist()==z.namelist()
 for entry in z.infolist():
  if entry.filename!='pack.mcmeta':assert entry.CRC==edited.getinfo(entry.filename).CRC
 assert json.loads(edited.read('pack.mcmeta'))['pack']['description']['text']=='Für die Zwerge'
 print('ZIP export OK',len(edited.namelist())-1,'unchanged entries')
