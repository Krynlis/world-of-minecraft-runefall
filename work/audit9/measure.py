from scan import *
from functools import lru_cache
v=ZipFile(jar);van=set(v.namelist())
mn='assets/minecraft/'
def res(k):return k.removeprefix('minecraft:')
def mk(s):return mn+'models/'+res(s)+'.json'
def walk(o):
 if isinstance(o,list):
  for obj in o:yield from walk(obj)
 if isinstance(o,dict):
  for k,val in o.items():
   if k=='model' and isinstance(val,str):yield val
   else:yield from walk(val)
def test(n):
 z=ZipFile(out/name(n));custom=set(z.namelist());allkeys=custom.union(v.namelist())
 def get(k):return read(z if k in custom else v,k)
 bad=[];stats=Counter();catalog=set();refs=set()
 for k in custom:
  if k.startswith(mn+'items/') or k.startswith(mn+'blockstates/'):
   for model in walk(get(k)):
    stats['modelRef']+=1
    if mk(model) not in allkeys:bad.append([k,model])
    refs.add(mk(model))
  if k.startswith(mn+'models/'):
   obj=get(k)
   if 'parent' in obj:
    stats['parentRef']+=1
    if mk(obj['parent']) not in allkeys:bad.append([k,obj['parent']])
   for t in obj.get('textures',{}).values():
    if t.startswith('#'):continue
    stats['textureRef']+=1
    if prefix+res(t)+'.png' not in allkeys:bad.append([k,t])
    catalog.add(t)
 node=get(mn+'items/enchanted_book.json')['model'];en=[]
 while 'on_true' in node:
  e=res(node['value'][0]['enchantments']);en.append(e)
  assert node['on_true']['model']=='minecraft:item/runefall/'+e
  assert 'levels' not in node['value'][0]
  node=node['on_false']
 assert set(en)=={k.split('/')[-1][:-5] for k in v.namelist() if k.startswith('data/minecraft/enchantment/') and k.endswith('.json')}
 assert len({z.read(prefix+'item/runefall/'+e+'.png') for e in en})==len(en)
 for group in ('clock','compass','recovery_compass'):
  seq=[z.read(k) for k in custom if re.fullmatch(prefix+'item/'+group+r'_\d+\.png',k)]
  print(group,len(seq),len(set(seq)),end=' ')
 print(n,stats,bad[:10],len(en),'enchants')
 (base/f'ref{n}.json').write_text(json.dumps({'stats':stats,'bad':bad,'en':en}))

 @lru_cache(None)
 def resolve(k):
  ob=get(k)
  par=mk(ob.get('parent',''))
  tex,parts=resolve(par) if par in allkeys else ({},[])
  return {**tex,**ob.get('textures',{})},ob.get('elements',parts)
 @lru_cache(140)
 def alpha(k,client):
  f=v if client else z
  return loadpng(f.read(k)).getchannel(3)
 def fraction(k,uv,client):
  a=alpha(k,client);w,h=a.size
  x,y,t,u=uv
  x,t=sorted([round(x*w/16),round(t*w/16)])
  y,u=sorted([round(y*w/16),round(u*w/16)])
  if min(x,y)<0 or t>w or u>h or t<=x or u<=y:return None
  hist=a.crop((x,y,t,u)).histogram()
  return sum(hist[128:])/sum(hist)
 found=defaultdict(list);counts=defaultdict(list)
 for k in sorted(allkeys):
  if not k.startswith(mn+'models/block/') or not k.endswith('.json'):continue
  t,els=resolve(k)
  for el in els:
   for s,f in el.get('faces',{}).items():
    if 'uv' not in f:continue
    key=f.get('texture','')
    for _ in range(10):
     if isinstance(key,dict):key=key['sprite']
     if key.startswith('#'):key=t.get(key[1:],'')
     else:break
    path=prefix+res(key)+'.png'
    if path not in custom or path not in van or not key or path+'.mcmeta' in custom and 'animation' in get(path+'.mcmeta'):continue
    expected=fraction(path,f['uv'],True)
    now=fraction(path,f['uv'],False)
    if expected is None or now is None:continue
    counts[k.split("/")[-1][:-5]].append((res(key),expected,now))
    if expected>.45 and now<.05 or expected<.45 and now>.98:
     found[res(key)].append([k.split('/')[-1][:-5],s,f['uv'],round(expected,3),round(now,3)])
 (base/f'alluv{n}.json').write_text(json.dumps(counts))
 (base/f'uv{n}.json').write_text(json.dumps(found))
for size in sizes:test(size)
