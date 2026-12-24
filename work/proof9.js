const fs=require('fs');
eval(fs.readFileSync('portraits7.js','utf8')+'\nglobal.paint=portrait;');
const all=JSON.parse(fs.readFileSync('rev9/viewer.json')),demos=JSON.parse(fs.readFileSync('rev9/demo.json'));
const size=350, stride=size+40,W=size*3,H=stride*demos.length/3,out=Buffer.alloc(8+4*W*H);
out.writeUInt32BE(W,0);out.writeUInt32BE(H,4);
for(let [n,k] of demos.entries()){
 const b=fs.readFileSync('rev9/'+k+'.bin'),skin={width:b.readUInt32BE(0),height:b.readUInt32BE(4),data:b.subarray(8)},mesh=all[k].parts[0],forge=!!mesh.forge;
 const rgba=paint(mesh,skin,size,size,forge?-62:20,forge?24:9,forge?0.97:1);
 for(let y=0;y<size;y++)out.set(rgba.subarray(y*size*4,(y+1)*size*4),8+((Math.floor(n/3)*stride+y)*W+(n%3)*size)*4);
}
fs.writeFileSync('rev9/draw.bin',out);
