"""Update a Runefall pre.1 release. Uses only Python's standard library and JDK 25."""
import argparse
import json
from pathlib import Path
import struct
import subprocess
import tempfile
from zipfile import ZipFile, ZIP_DEFLATED

HERE = Path(__file__).resolve().parent
PROJECT = HERE.parent
TEX = 'assets/minecraft/textures/'
RELEASE = 'v2.0.0-pre.2'


def encode(value):
    return json.dumps(value, ensure_ascii=False, separators=(',', ':')).encode('utf-8')


def assemble(base, changes, target, size):
    target.parent.mkdir(exist_ok=True, parents=True)
    revised = {p.relative_to(changes).as_posix():p for p in changes.rglob('*') if p.is_file()}
    with tempfile.TemporaryDirectory(dir=target.parent) as temp:
        stage = Path(temp) / target.name
        with ZipFile(base) as src, ZipFile(stage, 'w', allowZip64=True) as dst:
            def add(name, data):
                dst.writestr(name, data, compress_type=ZIP_DEFLATED)
            for entry in src.infolist():
                key = entry.filename
                if key in revised:
                    dst.write(revised.pop(key), key)
                elif key == 'pack.mcmeta':
                    meta = json.loads(src.read(entry))
                    meta['pack']['description'] = {
                        'text': f'World of Minecraft – Runefall  •  {size}×',
                        'color':'#eace92',
                        'extra':[{'text':'\nJava 26.3  •  Sanfte Farben  •  2.0 pre.2', 'color':'#95b9ac'}]}
                    add(key, encode(meta))
                elif key == 'Texturen.tsv':
                    lines = src.read(entry).decode('utf-8-sig').splitlines()
                    for i,line in enumerate(lines):
                        path = line.split('\t', 1)[0]
                        if path.startswith('gui/sprites/hud/crosshair'):
                            with (changes / (TEX + path)).open('rb') as png:
                                w,h = struct.unpack('>II', png.read(24)[16:24])
                            lines[i] = f'{path}\t{w}\t{h}'
                    add(key, '\n'.join(lines) + '\n')
                elif key == 'Liesmich.txt':
                    text = src.read(entry).decode('utf-8-sig').replace('Version 2.0  ', 'Version 2.0 pre.2  ')
                    text += """
Zweiter Zwischenstand
Stein, Rinde, Erde und Rasen basieren auf neuen, ruhigeren Vorlagen.
Die Erze sind flacher gefasst. Die Leuchtstärke des Zauberschimmers
ist reduziert. Das kleine Fadenkreuz lässt die Mitte frei.
Die Hungeranzeige zeigt goldbraune Brotlaibe. Beim Hunger-Effekt
ändert sich ihre Farbe zu Olivgrün.
Gegenstände erhalten ihre binäre Transparenz nach der Größenanpassung.
Alle sieben Spitzhacken besitzen eine eigene, geschlossene Kontur.

Ist der bisherige Stand schon aktiv, aktualisiere das Paket im Spiel
mit F3 + T. Eine abweichende Servergrafik kann das Paket überlagern.
"""
                    add(key, text)
                elif key == 'Gestaltung.txt':
                    add(key, src.read(entry).decode('utf-8-sig') + '\n\n' + (HERE/'calm.txt').read_text(encoding='utf-8-sig'))
                else:
                    dst.writestr(key, src.read(entry), compress_type=entry.compress_type)
            for key, file in sorted(revised.items()):
                dst.write(file, key, compress_type=ZIP_DEFLATED if key.endswith('.json') else 0)
        stage.replace(target)
    print(target, flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('sizes', nargs='*', type=int)
    parser.add_argument('--base', type=Path, default=HERE/'github-release')
    parser.add_argument('--out', type=Path, default=PROJECT/'outputs')
    parser.add_argument('--assemble-only', action='store_true', help='Use previously generated work/recast files')
    args = parser.parse_args()
    sizes = args.sizes or [512,256,128,64]
    if not args.assemble_only:
        subprocess.run(['javac','-encoding','UTF-8',*[s+'.java' for s in
                       ('Base','World','Workshop','Forge','Cutout','PickaxeModel','Recast','BreadHud')]], cwd=HERE, check=True)
    for size in sizes:
        if size not in (64,128,256,512):
            parser.error('Expected 64, 128, 256 or 512.')
        base = (args.base/f'Runefall-26.3-{size}x.zip').resolve()
        target = args.out/f'World of Minecraft - Runefall - {size}x.zip'
        if args.assemble_only:
            assemble(base, HERE/'recast'/str(size), target, size)
        else:
            with tempfile.TemporaryDirectory(dir=HERE) as scratch:
                alpha = Path(scratch)/'cutout'
                style = Path(scratch)/'recast'
                run = ['java','-Djava.awt.headless=true','-Xmx4g']
                subprocess.run([*run,'Cutout',base,alpha],cwd=HERE,check=True)
                subprocess.run([*run,'Recast',base,alpha,style,str(size)],cwd=HERE,check=True)
                subprocess.run([*run,'BreadHud',style],cwd=HERE,check=True)
                assemble(base,style,target,size)


if __name__ == '__main__':
    main()
