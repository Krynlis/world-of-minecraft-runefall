from pathlib import Path
import base64,json,os,subprocess
from zipfile import ZipFile
from collections import Counter
os.chdir(Path(__file__).resolve().parent)
root=Path('rev6')
subprocess.run(['javac','-encoding','UTF-8','Gallery6.java'],check=True)
subprocess.run(['java','-Xmx1g','Gallery6'],check=True)
def thumb(s):
 return ['data:image/png;base64,'+base64.b64encode((root/d/(s+'.png')).read_bytes()).decode() for d in ['prev','now']]
with ZipFile('../outputs/World of Minecraft - Battle of Steve - 256x.zip') as z:
 changed={k.removesuffix('.png'):int(n) for n,k in [s.split('\t') for s in z.read('Aenderungen.tsv').decode().splitlines()[1:]] if k.endswith('.png')}
cards=[]
for i,row in enumerate(Path('guide6.txt').read_text(encoding='utf-8-sig').splitlines(),1):
 k,title,info=row.split('|')
 cards.append([i,title,info,*thumb('t'+str(i))])
heads=[]
for row in (root/'heads.txt').read_text().splitlines():
 n,key,model=row.split('\t');heads.append([model,key,key in changed,*thumb('m'+n)])
assert len(heads)==311 and len(cards)==38
page="""<!doctype html><html lang="de"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>World of Minecraft: Battle of Steve · Änderungen in pre.6</title>
<style>
*{box-sizing:border-box}body{margin:0;background:#111119;color:#faf1de;font:16px/1.53 system-ui,sans-serif}
main{width:min(1190px,93%);margin:0 auto 72px}header{padding:42px 0 25px;border-bottom:1px solid #504033;display:flex;align-items:center;gap:26px}header>img{width:114px;height:114px;object-fit:contain}
h1,h2,p{margin:0}h1{font:500 clamp(36px,6vw,67px)/1.2 Georgia;letter-spacing:-.03em}h2{font:normal 24px/1.2 Georgia;color:#ffebc5;margin:6px 0 10px}
small,.meta{color:#e4bd7c;text-transform:uppercase;letter-spacing:.13em;font-weight:600;font-size:12px}
p{color:#c6c2c8;max-width:79ch}nav{padding:18px 0;display:flex;gap:8px;flex-wrap:wrap;align-items:center;position:sticky;top:0;background:#111119f5;z-index:2}
button,input{font:inherit;border:1px solid #534a4b;border-radius:6px;background:#22212c;color:#f9eacf;cursor:pointer;padding:9px 16px}
input{cursor:text;margin-left:auto;width:min(270px,100%)}button[aria-pressed=true]{color:#241b11;background:#f2ce90;border-color:#f5d399}button:hover,button:focus-visible{border-color:#f4d7a1}
#note{margin:5px 0 21px;color:#bab6c0;font-size:14px}#grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(min(345px,100%),1fr));gap:18px;align-items:stretch}
article{border:1px solid #3d3540;border-radius:11px;padding:20px;background:#1e1c27;min-width:0}article p{font-size:15px}
.pair{display:flex;gap:6px;margin:0 0 18px;cursor:zoom-in}
figure{margin:0;flex:1;min-width:0;display:flex;align-items:center;flex-direction:column;border-radius:6px;background:radial-gradient(ellipse at 50% 25%,#373543,#171721);overflow:hidden}
figcaption{padding:5px 10px;font-size:12px;font-weight:600;letter-spacing:.04em;color:#d0c8ce}figure+figure figcaption{color:#99e2cc}figure img{width:100%;height:160px;padding:10px;object-fit:contain}
#grid.faces{grid-template-columns:repeat(auto-fill,minmax(230px,1fr));gap:11px}.faces article{padding:12px}.faces h2{font:600 16px system-ui;overflow-wrap:anywhere}.faces .pair{margin-bottom:10px}.faces img{height:110px}.faces p{font-size:12px;overflow-wrap:anywhere}
dialog{background:#211e2c;color:inherit;width:min(750px,96%);border:1px solid #957853;padding:26px;border-radius:14px}dialog::backdrop{background:#070611dc}dialog figure img{height:min(40vw,40vh)}dialog button{float:right}dialog .pair{cursor:default;margin-top:22px}
@media(max-width:680px){nav{position:static}input{width:100%}header>img{width:68px;height:68px}header{gap:12px}button{font-size:14px;padding:8px 11px}figure img{height:134px}h2{font-size:21px}}
</style>
<main><header><img src="CREST_SRC" alt=""><div><small>Minecraft Java 26.3</small>
<h1>World of Minecraft: Battle of Steve <span style="color:#e0bb7a">pre.6</span></h1><p>Vier Auflösungen · 30 Prüfpunkte · acht Ergänzungen</p></div></header>
<nav><button data-tab="0">Zuletzt gemeldet</button><button data-tab="1">Prüfliste · 30</button><button data-tab="2">Gesichter · 311</button><input id="filter" type="search" placeholder="Vergleich durchsuchen" aria-label="Suche"></nav>
<p id="note"></p><section id="grid"></section>
<dialog id="zoom"><button onclick="this.parentNode.close()">Schließen</button><div id="detail"></div></dialog>
</main><script>
const cards=CARD_DATA,heads=HEAD_DATA,byId=s=>document.getElementById(s),grid=byId('grid'),input=byId('filter');
let tab=0;
const aliases={sheep:'Schaf Lamm',cow:'Kuh Kalb',pig:'Schwein Ferkel',chicken:'Huhn Küken',wolf:'Wolf Hund',horse:'Pferd Fohlen',cat:'Katze',bear:'Eisbär',fox:'Fuchs',ghast:'Ghast',llama:'Lama',skeleton:'Skelett',warden:'Wärter',creeper:'Creeper',zombie_villager:'Zombiedorfbewohner',villager:'Dorfbewohner',squid:'Tintenfisch',shulker:'Shulker',frog:'Frosch',rabbit:'Kaninchen',fish:'Fisch',bee:'Biene',goat:'Ziege',camel:'Kamel',turtle:'Schildkröte',parrot:'Papagei',spider:'Spinne',witch:'Hexe',guardian:'Wächter',dolphin:'Delfin',enderdragon:'Enderdrache',bat:'Fledermaus',allay:'Hilfsgeist',tadpole:'Kaulquappe',sulfur_cube:'Schwefelwürfel'};
function show(t){
 if(t!==tab)input.value='';tab=t;
 document.querySelectorAll('nav button').forEach((b,i)=>b.setAttribute('aria-pressed',String(i===t)));
 let data=tab===0?[38,37,33,25,34,35,36,32,31].map(i=>cards[i-1]):tab===1?cards.slice(0,30):heads;
 let q=input.value.trim().toLowerCase();
 grid.className=t===2?'faces':'';grid.replaceChildren();
 let count=0;
 for(const [id,title,info,left,right] of data){
 const face=tab===2,head=face?title.split('/').pop().replaceAll('_',' '):title,body=face?title:info;
 const tag=face?(info?'Überarbeitet':'Geprüft'):(id>30?'Ergänzung ':'Prüfpunkt ')+String(id).padStart(2,'0');
 if(![head,body,id,tag,aliases[title.split('/')[1]]||'',title.includes('baby')?'Jungtier':''].join(' ').toLowerCase().includes(q))continue;
 count++;
 let a=document.createElement('article');
 const pics=[left,right].map((p,i)=>'<figure><img loading="lazy" src="'+p+'" alt="'+head+' '+(i?'neu':'vorher')+'"><figcaption>'+(i?'Neu · pre.6':'Bisher · pre.5')+'</figcaption></figure>').join('');
 a.innerHTML='<div class="pair" tabindex="0" role="button" aria-label="Vergleich vergrößern">'+pics+'</div><small>'+tag+'</small><h2>'+head+'</h2><p>'+body+'</p>';
 function open(){byId('detail').innerHTML='<h2>'+head+'</h2><div class="pair">'+pics+'</div><p>'+body+'</p>';byId('zoom').showModal()}
 a.firstChild.onclick=open;a.firstChild.onkeydown=e=>{if(e.key==='Enter'||e.key===' '){e.preventDefault();open()}};grid.append(a);
 }
 byId('note').textContent=count+' Treffer · '+(tab===2?'Die Ausschnitte zeigen die Grundtexturen aus 256×. Schnauzen, Augen, Wolle und Ausrüstung können im Spiel auf eigenen Modellteilen liegen. Suche nach Tiername oder Datei.':'Texturausschnitte und vereinfachte Modellansichten aus den 256×-Paketen. Klicke auf ein Bild zum Vergrößern. Leere Bereiche zeigen transparente Pixel.');
}
document.querySelectorAll('nav button').forEach((b,i)=>b.onclick=()=>show(i));input.oninput=()=>show(tab);show(0);
</script></html>"""
page=page.replace('CREST_SRC','data:image/png;base64,'+base64.b64encode(Path('build/pack.png').read_bytes()).decode()).replace('CARD_DATA',json.dumps(cards)).replace('HEAD_DATA',json.dumps(heads))
Path('../outputs/World of Minecraft - Battle of Steve - Vergleich pre.6.html').write_text(page,encoding='utf-8')
print(len(cards),len(heads),len(page))
