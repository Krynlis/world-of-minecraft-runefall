const fs=require('fs'),dir='rev10/show/'
global.models=require('./'+dir+'models.json')
const render=require('./'+dir+'paint.js')
function image(k){
 let buf=fs.readFileSync(dir+models[k].skin.replaceAll('/','_')+'.bin')
 return {data:buf.subarray(8),width:buf.readUInt32BE(0),height:buf.readUInt32BE(4)}
}
function proof(file,rows){
 for(let [i,[k,yaw,head,size,time=0,speed=0]] of rows.entries()){
  let data=render(k,image(k),size,yaw,7,time,speed,head)
  fs.writeFileSync(dir+file+i+'.rgba',data)
 }
}
proof('dwarf',[['villager',-15,false,480],['villager',24,true,480],['villager_baby',8,false,480],['wandering_trader',-32,false,480]])
proof('clan','zombie drowned husk pillager vindicator evoker skeleton piglin piglin_brute witch vex illusioner bogged wither_skeleton parched'.split(' ').map(k=>[k,20,false,320]))
proof('tool','netherite_pickaxe diamond_sword golden_axe iron_shovel copper_hoe stone_spear bow_pulling_2 crossbow_arrow brush mace shears fishing_rod'.split(' ').map(k=>[k,24,false,340]))
for(let k in models){
 let tex=image(k)
 for(let yaw of [0,54,112,180]){
  let img=render(k,tex,125,yaw,5,14,.86)
  if(img.filter((v,j)=>j%4===3&&v>0).length<30)throw Error('Empty '+k)
 }
}
console.log(Object.keys(models).length+' models at four angles')
