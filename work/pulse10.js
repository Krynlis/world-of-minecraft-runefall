// Orthographic icon pass. Use the same faces and local rotation pivots as the game.
const fs=require('fs'),dir='rev10/pulse/'
const render=new Function(fs.readFileSync('portraits7.js','utf8').replace('const project=p=>add(mult(cam(sub(p,center)),factor),[width*.5,height*.5,0])',`
 const range=[0,1].map(i=>all.map(p=>cam(p)[i]))
 const middle=range.map(a=>(Math.min(...a)+Math.max(...a))/2)
 const zoomToFit=width*Math.min(.93,zoom)/Math.max(...range.map(a=>Math.max(...a)-Math.min(...a)))
 const project=p=>add(mult(sub(cam(p),[...middle,0]),zoomToFit),[width*.5,height*.5,0])`)+'\nreturn portrait')()
const db=JSON.parse(fs.readFileSync(dir+'models.json')),metal=fs.readFileSync(dir+'metal.raw')
function draw(name,n,yaw,pitch,scale){
 const model=db['models/block/'+name],mesh={submodels:[]}
 const uv=model.textures.face
 const skin={width:512,height:1024,data:Buffer.concat([metal,uv?fs.readFileSync(dir+uv.split('/').pop()+'.raw'):metal])}
 for(let p of model.elements){
  const [x,y,z]=p.from,[X,Y,Z]=p.to,rot=p.rotation||{}
  const [a,b,c]=rot.origin||[0,0,0]
  const box={coordinates:[x-a,b-Y,z-c,X-x,Y-y,Z-z]}
  for(let side of ['North','South','West','East','Up','Down']){
   const f=p.faces[side.toLowerCase()]||{texture:'#sheet',uv:[0,0,0,0]}
   const t=f.texture==='#face'?512:0
   let [u,v,U,V]=f.uv
   if(side==='Up'||side==='Down')[v,V]=[V,v]
   box['uv'+side]=[u*64,v*32+t,U*64,V*32+t]
  }
  mesh.submodels.push({translate:[a,16-b,c],rotate:['x','y','z'].map(k=>rot.axis===k?rot.angle*(k==='y'?1:-1):0),boxes:[box]})
 }
 const pixels=render(mesh,skin,n,n,yaw,pitch,scale)
 for(let i=0;i<n;i++)for(let j of [i,n*n-i-1,n*i,n*i+n-1])if(pixels[j*4+3])throw Error('crop '+name)
 return pixels
}
let icons={comparator:['comparator',155,39,.88],repeater:['repeater_3tick',155,39,.88],lever:['lever_on',-57,21,1],redstone_torch:['redstone_torch',-29,13,1.15],tripwire_hook:['tripwire_hook',-42,18,.91]}
icons.redstone_torch_off=['redstone_torch_off',-29,13,1.15]
for(let [k,view] of Object.entries(icons)){
 let [name,...args]=view
 fs.writeFileSync(dir+k+'.rgba',draw(name,1024,...args))
}
fs.writeFileSync(dir+'icons.txt',Object.keys(icons).join('\n'))
const samples=['comparator','comparator_on','comparator_subtract','comparator_on_subtract','repeater_1tick','repeater_2tick_on','repeater_3tick','repeater_4tick_on_locked','lever_on','lever','redstone_torch','tripwire_hook_attached']
for(let [i,k] of samples.entries()){
 let view=i<8?[159,43,.913]:i<10?[-65,23,.9]:i===10?[-28,17,1.05]:[-54,21,.89]
 fs.writeFileSync(dir+'view'+i+'.rgba',draw(k,600,...view))
}
