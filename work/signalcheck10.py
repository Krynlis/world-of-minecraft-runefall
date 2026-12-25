"""Check the real 26.3 dispatch table, item icons, signal modes and offline generator."""
import json,os,subprocess,io
from pathlib import Path
from zipfile import ZipFile
from PIL import Image
from packcard10 import output,title,description,metrics,width,render_lines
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
  assert title(size)==f'World of Minecraft - Battle of Steve-26.3-{size}x-pre10.zip'
  assert render_lines(desc)==['26.3 - World of Minecraft:','Battle of Steve - By Krynlis']
  assert max(width(s,chars) for s in render_lines(desc))<=151
  for k in ('Liesmich.txt','Gestaltung.txt','Zauberfarben.txt'):
   text=pack.read(k).decode()
   assert text.startswith('World of Minecraft: Battle of Steve') and 'Runefall' not in text
  assert pack.read(prefix+'textures/gui/title/edition.png')==Path('rev10/finish',str(size),'gui/title/edition.png').read_bytes()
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
new Function(h)
const body=h.slice(0,h.indexOf('let last='))+h.slice(h.indexOf('function width'),h.indexOf('function fit'))+h.slice(h.indexOf('function describe'),h.indexOf("$('save').onclick"))+'\nreturn {repackage,defaults,width,presets,describe,formatLine,rangeOf,editInk,presetLine,fileTitle,template}'
const {repackage,defaults,width,presets,describe,formatLine,rangeOf,editInk,presetLine,fileTitle,template}=new Function(body)()
const assert=require('node:assert/strict')
const d={...defaults,size:'64x'},gold=d.gold,teal=d.teal
for(const size of [64,128,256,512])assert.equal(fileTitle({...d,size:size+'x'}),'World of Minecraft - Battle of Steve-26.3-'+size+'x-pre10.zip')
assert.equal(fileTitle({...d,name:'Test: Titel'}),'Test - Titel-26.3-64x-pre10.zip')
assert.equal(presetLine(presets[0][1],{...d,name:'Test: Titel'}).text,'Titel - By Krynlis')
const cards=presets.map(pair=>pair.map((parts,i)=>{
 const {text,colors}=presetLine(parts,d)
 const rendered=formatLine(text,colors,i?teal:gold,d)
 assert.ok(width(rendered.text)<=151)
 return rendered
}))
for(const [second,third] of cards){
 assert.equal(second.text,'26.3 - World of Minecraft:')
 assert.ok(third.text.endsWith(' - By Krynlis'))
}
assert.deepEqual(JSON.parse(new TextDecoder().decode(describe({pack:{}},{formatted:cards[0]}))).pack.description,template.pack.description)
const head=presetLine(presets[0][0],d)
head.colors.fill('#123456',head.text.indexOf('World'),head.text.indexOf('World')+5)
const linked=presetLine(presets[0][0],{...d,mc:'26.3.1'},head.chunks,head.colors)
assert.equal(linked.text,'26.3.1 - World of Minecraft:')
assert.equal(linked.colors[linked.text.indexOf('World')],'#123456')
assert.equal(linked.colors[0],'#ff6464')
linked.colors.fill('#0fa9bc',0,linked.text.indexOf(' '))
assert.equal(presetLine(presets[0][0],d,linked.chunks,linked.colors).colors[0],'#0fa9bc')
const line='  Stein und Stein  ',a=Array(line.length).fill(null),blue='#66adff',rose='#cb4579'
const range=rangeOf(line,11,18)
assert.deepEqual(range,{start:12,end:17})
a.fill(rose,range.start,range.end)
const longer='  Stein, Erz und Stein  ',changed=editInk(line,longer,a,7)
assert.deepEqual(formatLine(longer,changed,gold,d).runs,[{text:'Stein, Erz und ',color:gold},{text:'Stein',color:rose}])
assert.deepEqual(editInk(longer,line,changed,7),a)
assert.equal(rangeOf(line,0,2),null)
assert.deepEqual(rangeOf('{size} · {mc}',1,4),{start:0,end:6})
const b=Array(13).fill(null).fill(blue,0,6).fill(rose,9,13)
const makeSecond=size=>formatLine('{size} · {mc}',b,teal,{...d,size})
assert.deepEqual(makeSecond('512x').runs,[{text:'512x',color:blue},{text:' · ',color:teal},{text:'26.3',color:rose}])
assert.equal(makeSecond('64x').text,'64x · 26.3')
const painted={formatted:[formatLine(longer,changed,gold,d),makeSecond('64x')]}
assert.equal(width(painted.formatted[0].text),width('Stein, Erz und Stein'))
assert.deepEqual(formatLine(line,a.fill(null),gold,d).runs,[{text:line.trim(),color:gold}])
async function test(){
 let file=await fs.openAsBlob(path+fileTitle(d))
 let edited=await repackage(file,painted)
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
 original=json.loads(z.read('pack.mcmeta'))
 original['pack']['description']={'text':'Stein, Erz und ','color':'#ffcb61','extra':[
  {'text':'Stein','color':'#cb4579'},{'text':'\n64x','color':'#66adff'},
  {'text':' · ','color':'#95b9ac'},{'text':'26.3','color':'#cb4579'}]}
 assert json.loads(edited.read('pack.mcmeta'))==original
 print('ZIP export OK',len(edited.namelist())-1,'unchanged entries')
