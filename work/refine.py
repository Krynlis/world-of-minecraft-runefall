"""Build pre.4 from the four public pre.3 releases. Works offline after download."""
import argparse, json, subprocess, tempfile
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED

HERE=Path(__file__).resolve().parent
SIZES=[512,256,128,64]
SOURCES='Base World Workshop Forge Recast PickaxeModel ToolForge Masonry'.split()
tex='assets/minecraft/textures/'
def pack(size, src, adjust, folder, target):
    edits={f.relative_to(folder).as_posix():f for f in folder.rglob('*') if f.is_file()}
    target.parent.mkdir(exist_ok=True,parents=True)
    name=f'World of Minecraft - Battle of Steve - {size}x.zip'
    with tempfile.TemporaryDirectory(dir=HERE) as tmp:
        result=Path(tmp)/name
        with ZipFile(src) as old,ZipFile(result,'w',allowZip64=True) as new:
            if len([k for k in edits if k.startswith(tex+'block/')])!=62:
                raise RuntimeError('Missing block changes')
            if len([k for k in edits if k.startswith(tex+'item/')])!=7:
                raise RuntimeError('Missing tools')
            def put(k,x):
                new.writestr(k,json.dumps(x,ensure_ascii=False) if isinstance(x,dict) else x,compress_type=ZIP_DEFLATED)
            for e in old.infolist():
                k=e.filename
                if k in edits:
                    f=edits.pop(k)
                    if k.endswith('.png'):
                        with old.open(e) as before, f.open('rb') as after:
                            if before.read(24)[16:24]!=after.read(24)[16:24]:
                                raise ValueError(f'Frame dimensions changed at {k}')
                        new.write(f,k)
                    else:
                        put(k,json.loads(f.read_text(encoding='utf-8')))
                elif k=='pack.mcmeta':
                    meta=json.loads(old.read(e))
                    meta['pack']['description']['extra'][0]['text']='\nJava 26.3  •  Gravuren  •  2.0 pre.4'
                    put(k,meta)
                elif k=='Liesmich.txt':
                    text=old.read(e).decode('utf-8-sig').replace('Version 2.0 pre.3','Version 2.0 pre.4')
                    text=text.replace('Dritter Zwischenstand','''Vierter Zwischenstand
62 Blocktexturen sind an ihre Materialfamilie angeglichen. Die Gravuren
verwenden die Farbe des jeweiligen Bausteins. Blockaenderungen.tsv enthält
die vollständige Liste. Alle sieben Spitzhacken entstehen direkt aus einer
1.254 × 1.254 Pixel großen Vorlage. In der Ego-Perspektive verwenden sie
ein eigenes flaches Modell ohne seitliche Streifen.

Dritter Zwischenstand''')
                    put(k,text)
                elif k=='Gestaltung.txt':
                    put(k,old.read(e).decode('utf-8-sig')+'\n\n'+(HERE/'pickaxe-master.txt').read_text(encoding='utf-8-sig'))
                else:
                    new.writestr(k,old.read(e),compress_type=e.compress_type)
            for k,f in sorted(edits.items()):
                if not k.endswith('.json'):raise ValueError(k)
                put(k,json.loads(f.read_text(encoding='utf-8')))
            put('Blockaenderungen.tsv',adjust.read_bytes())
        result.replace(target/name)
    print(size,'ready',flush=True)

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--base',type=Path,default=HERE/'github-pre3')
    parser.add_argument('--out',type=Path,default=HERE.parent/'outputs')
    parser.add_argument('--assemble-only',action='store_true')
    args=parser.parse_args()
    base=args.base.resolve()
    def source(size):return base/f'Runefall-26.3-{size}x.zip'
    with tempfile.TemporaryDirectory(dir=HERE) as tmp:
        root=HERE/'rev4' if args.assemble_only else Path(tmp)
        changes=HERE/'adjustments.tsv' if args.assemble_only else root/'adjustments.tsv'
        if not args.assemble_only:
            subprocess.run(['javac','-encoding','UTF-8',*[c+'.java' for c in SOURCES]],cwd=HERE,check=True)
            params=[v for n in SIZES for v in (str(root/str(n)),str(n))]
            j=['java','-Djava.awt.headless=true','-Xmx2g']
            subprocess.run(j+['Masonry',source(512),changes,*params],cwd=HERE,check=True)
            subprocess.run(j+['ToolForge',*params],cwd=HERE,check=True)
        for size in SIZES:
            pack(size,source(size),changes,root/str(size),args.out)
if __name__=='__main__':main()
