/* Software orthographic renderer. Box coordinates and UVs come from the JEM file. */
function portrait(mesh,skin,width,height,yaw,pitch,zoom=1){
 const DEG=Math.PI/180
 function turn([x,y,z],[a,b,c]){
  a*=DEG;b*=DEG;c*=DEG
  let C=Math.cos,S=Math.sin
  let y1=y*C(a)-z*S(a),z1=y*S(a)+z*C(a),x2=x*C(b)+z1*S(b),z2=z1*C(b)-x*S(b)
  return [x2*C(c)-y1*S(c),x2*S(c)+y1*C(c),z2]
 }
 const add=(a,b)=>a.map((v,i)=>v+b[i]),sub=(a,b)=>a.map((v,i)=>v-b[i])
 const mult=(a,b)=>a.map(v=>v*b)
 const zero=[0,0,0],faces=[
  ['North',0,1,3,2,[0,0,-1]],['South',5,4,6,7,[0,0,1]],
  ['East',1,5,7,3,[1,0,0]],['West',4,0,2,6,[-1,0,0]],
  ['Up',4,5,1,0,[0,-1,0]],['Down',2,3,7,6,[0,1,0]]]
 const objects=[]
 function visit(j){
   for(const box of (j.boxes||[])){
    let [x,y,z,w,h,d]=box.coordinates
    let pt=Array.from({length:8},(_,i)=>add(turn([x+(i&1?w:0),y+(i&2?h:0),z+(i&4?d:0)],j.rotate||zero),j.translate||zero))
    objects.push({pt,box,r:j.rotate||zero})
   }
   for(const sub of (j.submodels||[]))visit(sub)
 }
 if(mesh.guide)visit({boxes:[{coordinates:mesh.guide,ghost:true}]})
 visit(mesh)
 const all=objects.flatMap(o=>o.pt),span=[0,1,2].map(i=>all.map(p=>p[i]))
 let center=span.map(s=>(Math.min(...s)+Math.max(...s))/2)
 let extent=span.map(s=>Math.max(...s)-Math.min(...s))
 const factor=Math.min(width,height)*.768*zoom/Math.max(...extent)
 const cam=p=>turn(turn(p,[0,yaw,0]),[pitch,0,0])
 const project=p=>add(mult(cam(sub(p,center)),factor),[width*.5,height*.5,0])
 let color=new Uint8ClampedArray(width*height*4),Z=new Float32Array(width*height).fill(Infinity)
 for(let {pt,box,r} of objects){
  let projected=pt.map(project)
  for(let [side,s,t,u,v,normal] of faces){
    const n=cam(turn(normal,r))
    if(n[2]>-.00001)continue
    let [a,b,c,d]=[s,t,u,v].map(i=>projected[i])
    let [x,y,z]=a,[X,Y,U]=sub(b,a),[V,W,H]=sub(d,a),det=X*W-Y*V
    if(Math.abs(det)<1e-6)continue
    let left=Math.max(0,Math.floor(Math.min(x,b[0],c[0],d[0]))),right=Math.min(width,Math.ceil(Math.max(x,b[0],c[0],d[0])))
    let top=Math.max(0,Math.floor(Math.min(y,b[1],c[1],d[1]))),bottom=Math.min(height,Math.ceil(Math.max(y,b[1],c[1],d[1])))
    let [ax,ay,bx,by]=box['uv'+side]||[0,0,10,10]
    const light=.76+.33*Math.max(-.55,-.3*n[0]-.67*n[1]-.676*n[2])
    for(let j=top;j<bottom;j++){
     let row=j+.5-y
     for(let i=left;i<right;i++){
      let col=i+.5-x, f=(W*col-V*row)/det,g=(X*row-Y*col)/det
      if(f<0||g<0||f>1||g>1)continue
      const dep=z+f*U+g*H,idx=j*width+i
      if(dep>Z[idx])continue
      const off=idx*4
      if(box.ghost){
       let rim=Math.min(f,1-f,g,1-g)<.01
       color.set(rim?[117,135,138,210]:[65*light,85*light,93*light,255],off)
      }else{
       let ix=Math.min(skin.width-1,Math.floor((ax+f*(bx-ax))*skin.width/1024))
       let iy=Math.min(skin.height-1,Math.floor((ay+g*(by-ay))*skin.height/1024))
       let pos=(iy*skin.width+ix)*4
       if(skin.data[pos+3]<64)continue
       for(let ch=0;ch<3;ch++)color[off+ch]=skin.data[pos+ch]*light
       color[off+3]=255
      }
      Z[idx]=dep
     }
    }
  }
 }
 // Small contact shadows reveal seams and overhangs.
 const step=Math.max(1,Math.round(width*.006))
 for(let i=0;i<Z.length;i++)if(Z[i]<Infinity){
  let occ=0
  for(let di of [-1,1,-width,width,1-width,-1-width,-1+width,1+width]){
   let gap=Z[i]-Z[i+step*di]
   if(gap>step*1.6&&gap<width*.18)occ++
  }
  for(let ch=0;ch<3;ch++)color[4*i+ch]*=1-.033*occ
 }
 return color
}
