"""Build the four standalone World of Minecraft: Battle of Steve pre.5 packs from pre.4."""
import argparse, json, struct, tempfile, subprocess, hashlib
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import toolsmith, viewer
HERE=Path(__file__).resolve().parent
SIZES=[512,256,128,64]
TEX='assets/minecraft/textures/'
TOOLS='Base World Workshop Storage Materials Seat'.split()

def assemble(size,source,root,out):
    edits={f.relative_to(tree).as_posix():f for tree in (root/'common',root/str(size))
           for f in tree.rglob('*') if f.is_file() and f.suffix in ('.png','.json')}
    expected={'items/':52,'models/item/':64,'textures/block/':33,'textures/entity/':55,'textures/item/':23}
    for path,count in expected.items():
        assert sum(k.startswith('assets/minecraft/'+path) for k in edits)==count,(path,count)
    filename=f'World of Minecraft - Battle of Steve - {size}x.zip'
    with tempfile.TemporaryDirectory(dir=HERE) as tmp:
        result=Path(tmp)/filename
        with ZipFile(source) as old,ZipFile(result,'w',allowZip64=True) as new:
            metadata=json.loads(old.read('pack.mcmeta'))
            assert 'pre.4' in metadata['pack']['description']['extra'][0]['text']
            metadata['pack']['description']['extra'][0]['text']='\nJava 26.3  •  3D-Werkzeuge  •  2.0 pre.5'
            def read(name):return old.read(name).decode('utf-8-sig')
            def text(name,s):new.writestr(name,s,compress_type=ZIP_DEFLATED)
            notes=read('Liesmich.txt').replace('Version 2.0 pre.4','Version 2.0 pre.5')
            notes=notes.replace('Die Spielmodelle behalten ihre gewohnten Formen.','')
            notes=notes.replace('Vierter Zwischenstand','''Fünfter Zwischenstand
52 Gegenstände mit 64 dreidimensionalen Handmodellen und 7 Materialbögen.
Die Symbole in der Gegenstandsübersicht bleiben erhalten. Bogen, Armbrust,
Pinsel und Angel wechseln in der Hand je nach Benutzung ihr Modell.
Überarbeitete Truhen und Shulkerkisten haben aufeinander abgestimmte
Deckel und Unterteile. Die 16 Sitzkissen haben einen Samtbezug und eigene
Symbole. Die 16 Bettfarben haben bestickte Leinenkissen.

Vierter Zwischenstand''')
            notes=notes.replace('In der Ego-Perspektive verwenden sie\nein eigenes flaches Modell ohne seitliche Streifen.','Seit pre.5 werden die Spitzhacken\nin beiden Händen mit räumlichen Modellen dargestellt.')
            table=read('Texturen.tsv').splitlines()
            rows={s.split('\t')[0]:s for s in table[1:] if s.strip()}
            for k,f in edits.items():
                if k.startswith(TEX):
                    with f.open('rb') as fp:w,h=struct.unpack('>II',fp.read(24)[16:])
                    if k.startswith((TEX+'item/',TEX+'block/')):assert w==h==size
                    path=k[len(TEX):];rows[path]=f'{path}\t{w}\t{h}'
            text('Texturen.tsv',table[0]+'\n'+'\n'.join(rows[k] for k in sorted(rows))+'\n')
            text('pack.mcmeta',json.dumps(metadata,ensure_ascii=False))
            text('Liesmich.txt',notes)
            text('Gestaltung.txt',read('Gestaltung.txt')+'\n'+(HERE/'pillow-source.txt').read_text(encoding='utf-8-sig'))
            for oldfile in old.infolist():
                k=oldfile.filename
                if k in ('pack.mcmeta','Texturen.tsv','Liesmich.txt','Gestaltung.txt') or k in edits:continue
                new.writestr(k,old.read(oldfile),compress_type=oldfile.compress_type)
            for k,f in sorted(edits.items()):
                if k.endswith('.json'):text(k,f.read_bytes())
                else:new.write(f,k)
        with ZipFile(result) as final:
            assert len(set(final.namelist()))==len(final.namelist())
            assert all(final.read(k)==f.read_bytes() for k,f in edits.items())
        result.replace(out/filename)
    with (out/filename).open('rb') as fp:digest=hashlib.file_digest(fp,'sha256').hexdigest()
    print(size,'ready',digest,flush=True)
    return digest+'  '+source.name

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--base',type=Path,default=HERE/'github-pre4')
    parser.add_argument('--out',type=Path,default=HERE.parent/'outputs')
    parser.add_argument('--assemble-only',action='store_true')
    args=parser.parse_args()
    base=args.base.resolve()
    def source(size):return base/f'Runefall-26.3-{size}x.zip'
    args.out.mkdir(exist_ok=True,parents=True)
    with tempfile.TemporaryDirectory(dir=HERE) as tmp:
        root=HERE/'rev5' if args.assemble_only else Path(tmp)
        if not args.assemble_only:
            subprocess.run(['javac','-encoding','UTF-8',*[c+'.java' for c in TOOLS]],cwd=HERE,check=True)
            params=[v for n in SIZES for v in (str(root/str(n)),str(n))]
            j=['java','-Djava.awt.headless=true','-Djava.util.concurrent.ForkJoinPool.common.parallelism=4','-Xmx2g']
            for cmd in ('Storage','Materials','Seat'):
                subprocess.run(j+[cmd]+([] if cmd=='Seat' else [source(512)])+params,cwd=HERE,check=True)
            toolsmith.produce(root/'common')
        checks=[assemble(n,source(n),root,args.out) for n in SIZES]
        (HERE/'checks-pre5.txt').write_text('\n'.join(checks)+'\n',encoding='utf-8')
        viewer.build(root,source(256),args.out/'World of Minecraft - Battle of Steve - Atelier.html')

if __name__=='__main__':main()
