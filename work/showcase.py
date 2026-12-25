from pathlib import Path
import base64,json,zipfile
def uri(b):return 'data:image/png;base64,'+base64.b64encode(b).decode()
def load(path):
    d={}
    with zipfile.ZipFile(path) as z:
        def add(key):
            d[key.split('/')[-1]]=uri(z.read('assets/minecraft/textures/'+key+'.png'))
        for k in 'stone copper_ore iron_ore gold_ore oak_planks oak_log stone_bricks cobblestone dirt grass_block_side grass_block_top'.split():add('block/'+k)
        if 'assets/minecraft/textures/block/runefall/stone_1.png' in z.namelist():
            for k in ['grass_block','stone','dirt']:
                for v in range(1,4):add('block/runefall/'+k+'_'+str(v))
        for k in 'netherite_pickaxe bread snowball sulfur_cube_bucket runefall/efficiency runefall/mending runefall/sharpness'.split():add('item/'+k)
        for k in 'crosshair food_full food_half food_empty food_full_hunger food_half_hunger food_empty_hunger'.split():add('gui/sprites/hud/'+k)
        d['logo']=uri(z.read('pack.png'))
    return d
resources=[load('github-release/Runefall-26.3-128x.zip'),load('../outputs/World of Minecraft - Battle of Steve - 128x.zip')]
page="""<!doctype html>
<html lang="de"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>World of Minecraft: Battle of Steve · Texturvergleich</title>
<style>
*{box-sizing:border-box}body{margin:0;background:#101718;color:#f4e3bf;font:15px/1.5 system-ui,sans-serif}
main{width:min(1010px,94%);margin:clamp(16px,5vh,68px) auto}
header,nav,.row,.switch,footer{display:flex;align-items:center;gap:12px;flex-wrap:wrap}
header,nav,footer{justify-content:space-between}header{margin-bottom:20px}
h1{font:normal clamp(27px,4.8vw,50px)/1.08 Georgia,serif;letter-spacing:.025em;margin:3px 0}
small{font-size:11px;letter-spacing:.16em;color:#d4ad71;font-weight:650}header img{width:clamp(54px,9vw,88px)}
button{font:inherit;color:#dddacf;border:1px solid #536464;background:#172627;padding:8px 15px;cursor:pointer;border-radius:4px}
button[aria-pressed=true]{color:#1d211e;background:#e4c283;border-color:#e4c283}button:hover{border-color:#f5dcad}
button:focus-visible,input:focus-visible{outline:2px solid #88e4cf;outline-offset:3px}.switch{gap:4px}
figure{margin:12px 0 16px;position:relative;display:grid;grid-template-columns:repeat(7,1fr);border:1px solid #8a7959;overflow:hidden;background:#262829}
figure>.tile{display:block;width:100%;aspect-ratio:1;background-size:100% 100%}
figure>.lawn{background-blend-mode:multiply}
#aim{width:clamp(30px,5.5vw,60px);position:absolute;top:50%;left:50%;transform:translate(-50%,-50%);mix-blend-mode:difference;image-rendering:pixelated}
#food{position:absolute;display:flex;right:2%;bottom:4%;gap:0;filter:drop-shadow(0 2px 2px #150f12);width:min(48%,355px)}
#food span{flex:1;aspect-ratio:1;background-size:100%}#food span img{display:block;width:100%}
label{color:#d9d3c4;display:flex;align-items:center;gap:8px}input{accent-color:#e4c283;max-width:31vw}
#tray{display:grid;grid-template-columns:repeat(7,1fr);margin:26px 0 12px;border-top:1px solid #425050;padding-top:20px}
#tray img{width:76%;max-width:89px}#tray div{text-align:center;color:#d4ccb9;font-size:clamp(10px,1.56vw,14px)}
#tray span{display:block}footer{margin-top:24px;color:#aab8b3;font-size:13px}
@media(max-width:600px){button{padding:7px 10px;font-size:13px}#tray{grid-template-columns:repeat(4,1fr);gap:14px}#tray div{font-size:12px}#tray img{width:65%}nav{gap:8px}header{gap:16px}}
</style></head><body>
<main><header><div class="row"><img id="crest" alt=""><div><small>Texturvergleich</small><h1>World of Minecraft: Battle of Steve</h1></div></div>
<div class="switch" id="version"><button>Vorher</button><button>Aktuell</button></div></header>
<nav><div class="switch" id="scene"><button>Von oben</button><button>Steinbruch</button><button>Holzbau</button><button>Feldweg</button></div>
<label><input type="checkbox" id="hunger"> Hunger-Effekt</label></nav>
<figure id="surface" aria-label="Texturflächen mit Fadenkreuz und Hungeranzeige"></figure>
<nav><span id="state" aria-live="polite"></span><label>Hunger <input type="range" min="0" max="20" value="15" id="value"><output id="number"></output></label></nav>
<div id="tray"></div>
<footer><span>128× · Java 26.3 · Drehungen und Biomfarbe schematisch</span><span>Ohne Spielbeleuchtung und Zauberschimmer</span></footer>
</main>
<script>
const files=ASSETS,el=id=>document.getElementById(id);
let version=1,scene=0;
const mappings={s:'stone',c:'copper_ore',i:'iron_ore',g:'gold_ore',p:'oak_planks',b:'oak_log',m:'stone_bricks',r:'cobblestone',d:'dirt',a:'grass_block_side'};
const layouts=['sscssissssssssisssgss','bppbppbbppbppbmmmmmmm','aaaaaaadddddddddrddrr'];
function icon(src,cls=''){let i=new Image();i.src=src;i.className=cls;i.alt='';return i}
function select(id,n){Array.from(el(id).children).forEach((b,k)=>b.setAttribute('aria-pressed',String(n===k)))}
function food(){let f=el('food'),tex=files[version],extra=el('hunger').checked?'_hunger':'',count=parseInt(el('value').value);
f.replaceChildren();el('number').value=count+'/20';
for(let n=9;n>=0;n--){let slot=document.createElement('span');slot.style.backgroundImage='url('+tex['food_empty'+extra]+')';
if(count>n*2)slot.append(icon(tex['food_'+(count===n*2+1?'half':'full')+extra]));f.append(slot)}}
function paint(){
let t=files[version];select('version',version);select('scene',scene);
el('crest').src=t.logo;let s=el('surface');s.replaceChildren();
s.style.gridTemplateColumns='repeat('+(scene===0?15:7)+',1fr)';
if(scene===0){
 for(let i=0;i<105;i++){
   let group=Math.floor((i%15)/5),material=['stone','dirt','grass_block'][group];
   let v=Math.floor(100000*Math.abs(Math.sin(.37+i*7.932)))%4;
   let base=group===2?'grass_block_top':material;
   let tile=document.createElement('span');tile.className='tile';
   if(group===2){tile.classList.add('lawn');tile.style.backgroundColor=version?'#88bd60':'#77d747'}
   tile.style.backgroundImage='url('+t[version&&v?material+'_'+v:base]+')';
   if(!version)tile.style.transform=group===0?'rotate('+(v>1?180:0)+'deg) scaleX('+(v%2?-1:1)+')':'rotate('+(v*90)+'deg)';
   s.append(tile)
 }
}else for(let k of layouts[scene-1])s.append(icon(t[mappings[k]],'tile'));
let aim=icon(t.crosshair);aim.id='aim';s.append(aim);
let bar=document.createElement('div');bar.id='food';s.append(bar);food();
el('state').textContent=version?'04   ·   Feste Ausrichtung und Brotanzeige':'01   ·   Gedrehte Flächen und Keulen';
let tray=el('tray');tray.replaceChildren();
for(let [k,label] of Object.entries({netherite_pickaxe:'Netherit',bread:'Brot',sharpness:'Schärfe',mending:'Reparatur',efficiency:'Effizienz',snowball:'Schneeball',sulfur_cube_bucket:'Schwefelwürfel'})){
let div=document.createElement('div'),name=document.createElement('span');name.textContent=label;div.append(icon(t[k]),name);tray.append(div)}}
for(let id of ['version','scene'])Array.from(el(id).children).forEach((b,n)=>b.onclick=()=>{if(id==='version')version=n;else scene=n;paint()});
el('hunger').onchange=food;el('value').oninput=food;paint();
</script></body></html>"""
Path('../outputs/World of Minecraft - Battle of Steve - Vergleich.html').write_text(page.replace('ASSETS',json.dumps(resources)),encoding='utf-8')
