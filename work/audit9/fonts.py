from scan import *
v=ZipFile(jar)
for n in sizes:
 z=ZipFile(out/name(n));missing=[];count=0;cats=[]
 for k in v.namelist():
  if k.startswith('assets/minecraft/font/') and k.endswith('.json'):
   for p in read(v,k)['providers']:
    if not p.get('file','').endswith('.png'):continue
    key=prefix+p['file'].replace('minecraft:',''); chars=p['chars']
    def scanfont(f):
     im=loadpng(f.read(key)).getchannel(3);w=im.width//len(chars[0]);h=im.height//len(chars)
     return {ch for y,line in enumerate(chars) for x,ch in enumerate(line) if ch!='\0' and im.crop((x*w,y*h,(x+1)*w,(y+1)*h)).getbbox()}
    old=scanfont(v);new=scanfont(z);count+=len(old);missing+=sorted(old-new)
    cats.append((key,len(old),len(new),len(old-new)))
 print(n,count,len(missing),ascii(''.join(missing)[:20]),cats if n==128 else '')
 (base/f'fonts{n}.json').write_text(json.dumps({'missing':missing,'cats':cats}))
