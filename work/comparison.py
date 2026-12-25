from pathlib import Path
import base64,csv,json
from zipfile import ZipFile
from io import BytesIO

root=Path(__file__).parent.resolve()
dest=root.parent/'outputs'
old=ZipFile(root/'github-pre3'/'Runefall-26.3-128x.zip')
now=ZipFile(dest/'World of Minecraft - Battle of Steve - 128x.zip')
small=ZipFile(dest/'World of Minecraft - Battle of Steve - 64x.zip')
def readtable(p):
    with p.open(encoding='utf-8-sig',newline='') as h:
        return list(csv.DictReader(h,delimiter='\t'))
def picture(z,key):
    return 'data:image/png;base64,'+base64.b64encode(z.read('assets/minecraft/textures/'+key+'.png')).decode()
data=readtable(root/'survey-pre4'/'128.tsv')
edits=readtable(root/'adjustments.tsv')
refs={r['Textur']:r['Referenz'] for r in edits}
notes={r['Textur']:r['Anpassung'] for r in edits}
main=['chiseled_stone_bricks','chiseled_quartz_block','chiseled_deepslate','chiseled_sandstone','chiseled_tuff','chiseled_sulfur','chiseled_cinnabar','chiseled_polished_blackstone','chiseled_nether_bricks','chiseled_red_sandstone']
names=['Gemeißelte Steinziegel','Gemeißelter Quarz','Gemeißelter Tiefenschiefer','Gemeißelter Sandstein','Gemeißelter Tuff','Gemeißelter Schwefel','Gemeißelter Zinnober','Gemeißelter Schwarzstein','Gemeißelte Netherziegel','Gemeißelter roter Sandstein']
pretty=dict(zip(main,names))
tools=['netherite','diamond','iron','golden','copper','stone','wooden']
toolnames=['Netherit','Diamant','Eisen','Gold','Kupfer','Stein','Holz']
sprites={}
for r in data:
    k=r['key']
    choice=now if k in refs or k in refs.values() else small
    sprites[k]=dict(src=picture(choice,'block/'+k),frames=int(r['h'])//int(r['w']),rgb=[round(float(r[a])) for a in 'rgb'])
    if k in refs:
        sprites[k].update(old=picture(old,'block/'+k), ref=refs[k],note=notes[k])
for m,name in zip(tools,toolnames):
    k=m+'_pickaxe'
    pretty[k]=name+'-Spitzhacke'
    sprites[k]=dict(src=picture(now,'item/'+k),old=picture(old,'item/'+k),frames=1,tool=True,note='Direkt aus der HD-Vorlage')
for s in (old,now,small):s.close()
page="""<!doctype html>
<html lang="de"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>World of Minecraft: Battle of Steve · Materialvergleich</title>
<style>
:root{color-scheme:dark;--paper:#efe5cb;--dim:#b3beb9;--gold:#e7bf7c;--rule:#3b4b4c;--bg:#111a1d}
*{box-sizing:border-box}body{margin:0;background:#10171a;color:var(--paper);font:15px/1.5 system-ui,sans-serif}
main{width:min(1120px,93%);margin:clamp(16px,5vh,52px) auto}
header,nav,.selector,.title,footer{display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap}
header{margin-bottom:20px}header b{font:30px Georgia,serif}header span,.kicker{color:var(--gold);font-size:11px;letter-spacing:2px;text-transform:uppercase}
h1{font:clamp(26px,3.8vw,40px)/1.15 Georgia,serif;margin:3px 0 0}
#note{margin:4px 0 0;font-size:14px;color:var(--dim)}
#focus{background:linear-gradient(115deg,#1c292c,#151e22);border:1px solid var(--rule);padding:clamp(12px,2.1vw,30px);border-radius:8px}
.selector{gap:7px;justify-content:flex-start}button,input{font:inherit;background:#182528;border:1px solid #485758;color:inherit;padding:8px 13px;border-radius:4px}button{cursor:pointer}button:focus-visible,input:focus-visible{outline:2px solid #75c4ba;outline-offset:2px}
button:hover{border-color:var(--gold)}button[aria-pressed=true]{color:#102126;background:var(--gold);border-color:var(--gold)}
#preview{display:grid;grid-template-columns:repeat(var(--n),1fr);margin-top:19px;gap:clamp(7px,2.2vw,24px)}
figure{margin:0;min-width:0}figcaption{margin-bottom:8px;color:#c5ccc7;font-size:14px}
figure.now figcaption{color:var(--gold);font-weight:600}.swatch{background-color:#2b3639;background-repeat:repeat;border-radius:3px;box-shadow:0 0 0 1px #05090980;aspect-ratio:1}
figure small{display:block;color:#a8bbb7;overflow-wrap:anywhere;margin-top:8px;font-size:12px}
figure .rgb{margin-top:5px;font:12px ui-monospace,monospace;color:#c0cbc7}
nav{margin:25px 0 15px}#grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(124px,1fr));gap:10px}
#grid button{font-size:12px;padding:7px;min-width:0}#grid span{display:block;text-overflow:ellipsis;white-space:nowrap;overflow:hidden;padding:7px 0 1px}
#grid button[aria-pressed=true]{color:var(--paper);background:#394340;outline:1px solid var(--gold)}
#search{width:clamp(180px,26vw,310px)}#count{color:var(--dim);font-size:13px;margin:10px 0 14px}
footer{border-top:1px solid var(--rule);margin-top:24px;padding-top:14px;font-size:13px;color:var(--dim)}
#paging{margin-top:16px;justify-content:center}.rgb:empty{display:none}
@media(min-width:850px){#preview{max-width:970px;margin-left:auto;margin-right:auto}#preview.two{max-width:625px}}@media(max-width:610px){.selector,nav{gap:5px}input,button{padding:7px;font-size:13px}#search{width:100%}#grid{grid-template-columns:repeat(3,1fr)}figure small,.rgb{font-size:10px!important}figcaption{font-size:12px}}
</style></head>
<body><main><header><b>World of Minecraft: Battle of Steve</b><span>Java 26.3 &nbsp; / &nbsp; pre.3 ↔ pre.4</span></header>
<section id="focus"><div class="title"><div><div class="kicker" id="category"></div><h1 id="label"></h1></div>
<div class="selector"><button id="pattern" aria-pressed="false">Als Fläche</button><button id="back" aria-label="Zurück">←</button><button id="next" aria-label="Weiter">→</button></div></div>
<div id="preview"></div></section>
<nav><div class="selector" id="filters"><button>Dekorstein &amp; Metall</button><button>Alle Änderungen</button><button>Spitzhacken</button><button>Alle Blöcke</button></div><input id="search" type="search" aria-label="Suche" placeholder="Material oder Textur-ID suchen"></nav>
<div id="count"></div><div id="grid"></div><div id="paging" class="selector"></div>
<footer>Originaltexturen aus World of Minecraft: Battle of Steve. Die 62 überarbeiteten Blocktexturen, ihre Referenzen und die sieben Spitzhacken werden in 128× angezeigt. Für die übrigen Motive wird 64× verwendet. Angezeigt wird jeweils das erste Bild ohne Spielbeleuchtung, Biomfärbung und Zauberschimmer. RGB steht für die mittlere Farbe der sichtbaren Bildteile in 128×. Die Prüfung umfasst alle vier Auflösungen.</footer>
</main><script>
const tiles=SPRITES,pretty=TITLES,order=PRIORITY;
const id=x=>document.getElementById(x);
let active=order[0],mode=0,repeat=false,page=0,results=[];
const perPage=28;
const sorted=[...new Set([...order,...Object.keys(tiles).sort()])];
function tileName(k){return pretty[k]||k.replaceAll('_',' ')}
function display(box,k,old=false,grid=false){
 const v=tiles[k],n=repeat&&!grid&&!v.tool?3:1;
 box.style.backgroundImage='url('+(old?v.old:v.src)+')';
 box.style.backgroundSize=100/n+'% '+(100*v.frames/n)+'%';
 if(v.frames>1)box.style.backgroundSize='100% '+(100*v.frames)+'%';
 box.style.backgroundPosition='0 0';
}
function view(k) {
 active=k;const t=tiles[k];id('label').textContent=tileName(k);
 id('category').textContent=t.note||'Geprüfte Textur';
 const samples=[];if(t.old)samples.push(['Vorher',k,true]);samples.push(['Aktuell',k,false]);
 if(t.ref)samples.push(['Grundmaterial',t.ref,false]);
 const section=id('preview');section.replaceChildren();section.style.setProperty('--n',samples.length);
 section.className=samples.length<3?'two':'';
 if(samples.length===1)section.style.maxWidth='340px';else section.style.maxWidth='';
 id('pattern').hidden=t.tool||t.frames>1||(t.ref&&tiles[t.ref].frames>1);
 id('pattern').setAttribute('aria-pressed',String(repeat));
 for(let [title,key,old] of samples) {
  let fig=document.createElement('figure');if(title==='Aktuell')fig.className='now';
  let label=document.createElement('figcaption');label.textContent=title;
  let thumb=document.createElement('div');thumb.className='swatch';display(thumb,key,old);
  let caption=document.createElement('small');caption.textContent=key;
  let rgb=document.createElement('div');rgb.className='rgb';if(!old&&tiles[key].rgb)rgb.textContent='RGB '+tiles[key].rgb.join(' · ');
  fig.append(label,thumb,caption,rgb);section.append(fig);
 }
}
function redraw(){
 const q=id('search').value.toLowerCase().trim();
 results=sorted.filter(k=>(mode===0?tiles[k].note==='Materialgravur':mode===1?tiles[k].ref:mode===2?tiles[k].tool:!tiles[k].tool)&&[k,tileName(k),tiles[k].note].join(' ').toLowerCase().includes(q));
 Array.from(id('filters').children).forEach((btn,i)=>btn.setAttribute('aria-pressed',String(mode===i)));
 if(results.length&&!results.includes(active)){active=results[0];page=0;view(active)}
 id('focus').hidden=!results.length;id('count').textContent=results.length+' Treffer';
 const grid=id('grid');grid.replaceChildren();
 for(let k of results.slice(page*perPage,(page+1)*perPage)){
  let b=document.createElement('button'),v=document.createElement('div'),c=document.createElement('span');
  b.setAttribute('aria-pressed',String(k===active));b.title=k;c.textContent=tileName(k);v.className='swatch';display(v,k,false,true);
  b.append(v,c);grid.append(b);b.onclick=()=>{view(k);redraw();id('focus').scrollIntoView({block:'start'})}
 }
 let p=id('paging');p.replaceChildren();if(results.length>perPage){
  for(let n=0;n<Math.ceil(results.length/perPage);n++){
   if(n!==0&&n!==Math.ceil(results.length/perPage)-1&&Math.abs(n-page)>2)continue;
   let b=document.createElement('button');b.textContent=n+1;b.setAttribute('aria-pressed',String(n===page));
   b.onclick=()=>{page=n;redraw();id('filters').scrollIntoView({block:'start'})};p.append(b)
  }
 }
}
function step(n){let j=(results.indexOf(active)+n+results.length)%results.length;page=Math.floor(j/perPage);view(results[j]);redraw()}
id('back').onclick=()=>step(-1);id('next').onclick=()=>step(1);
id('pattern').onclick=()=>{repeat=!repeat;view(active)};
Array.from(id('filters').children).forEach((b,i)=>b.onclick=()=>{mode=i;page=0;id('search').value='';active='';redraw()});
id('search').oninput=()=>{page=0;redraw()};view(active);redraw();
</script></body></html>"""
page=page.replace('TITLES',json.dumps(pretty)).replace('PRIORITY',json.dumps(main+['netherite_pickaxe'])).replace('SPRITES',json.dumps(sprites,separators=(',',':')))
(dest/'World of Minecraft - Battle of Steve - Blockvergleich.html').write_text(page,encoding='utf-8')

