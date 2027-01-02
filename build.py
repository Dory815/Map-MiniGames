"""Build a standalone Bed Wars Fabric mod from the source tree. Requires Python 3.10+ and JDK 25."""
import argparse
import hashlib
import json
import os
import shutil
import subprocess
import tempfile
import zipfile
from pathlib import Path

HERE=Path(__file__).resolve().parent
DIST=HERE/'build'
VERSION="2.2.0"


def compile_mod(server, jdk, check):
    server=server.resolve()
    game=server/'versions/26.3/server-26.3.jar'
    loader=next(server.glob('libraries/net/fabricmc/fabric-loader/0.20*/*.jar'))
    libs=[game,*sorted((server/'libraries').rglob('*.jar'))]
    if not game.is_file():
        raise SystemExit('Launch the Fabric 26.3 server once to populate versions and libraries.')
    DIST.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(dir=DIST) as tmp:
        tmp=Path(tmp)
        out=tmp/'classes'
        out.mkdir()
        with zipfile.ZipFile(loader) as z:
            extras=next(k for k in z.namelist() if 'mixinextras-fabric' in k and k.endswith('.jar'))
            libs.append(Path(z.extract(extras,tmp)))
        javac=jdk/'bin'/('javac.exe' if os.name=='nt' else 'javac')
        java=javac.with_name('java.exe' if os.name=='nt' else 'java')
        cp=os.pathsep.join(map(str,libs))
        def compile_to(sources, folder, classpath):
            subprocess.run([str(javac),'--release','25','-proc:none','-encoding','UTF-8',
                            '-cp',classpath,'-d',str(folder),*map(str,sorted(sources))],check=True)
        compile_to((HERE/'java').rglob('*.java'),out,cp)
        for f in (HERE/'resources').rglob('*'):
            if not f.is_file():
                continue
            if f.suffix not in ('.json','.mcfunction','.bw','.properties') or f.is_symlink():
                raise ValueError(f'Unexpected asset: {f}')
            target=out/f.relative_to(HERE/'resources')
            target.parent.mkdir(exist_ok=True,parents=True)
            shutil.copyfile(f,target)
        shutil.copyfile(HERE/'LISENCE',out/'LISENCE')
        if any(s.strip() and not s.startswith(b'#') for s in (out/'legacy-bed-targets.properties').read_bytes().splitlines()):
            raise ValueError('Private corrections are not part of a public build.')
        if len(list((out/'arenas').glob('*.bw')))!=18:
            raise ValueError('Need 17 arenas and the waiting room.')
        metadata=json.loads((out/'fabric.mod.json').read_text('utf8'))
        if metadata['version']!=VERSION or metadata['environment']!='server':
            raise ValueError('Unexpected metadata')
        jar=DIST/f'bedwars-server-{VERSION}.jar'
        with zipfile.ZipFile(jar,'w') as z:
            for f in sorted(out.rglob('*'),key=lambda p:p.relative_to(out).as_posix()):
                if f.is_file():
                    name=f.relative_to(out).as_posix()
                    data=f.read_bytes()
                    if f.suffix not in ('.bw','.class'):
                        data=data.replace(b'\r\n',b'\n')
                    z.writestr(zipfile.ZipInfo(name),data,compress_type=zipfile.ZIP_DEFLATED)
        if check:
            test_cp=os.pathsep.join((str(tmp),str(jar),cp))
            compile_to((HERE/'tests').glob('*.java'),tmp,test_cp)
            for cls in ['bedwars.stats.BalanceTest','bedwars.runtime.ItemCatalogTest','bedwars.stats.BedCreditTest','bedwars.runtime.TerrainTest','bedwars.runtime.RoleWeightsTest',
                        'bedwars.runtime.BaseLayoutTest','bedwars.stats.ZoneTest','bedwars.runtime.ProjectileTest']:
                subprocess.run([str(java),'-ea','-cp',test_cp,cls],check=True,cwd=tmp)
            import sys
            subprocess.run([sys.executable,'-m','unittest','discover','-s',str(HERE/'tests')],check=True)
        digest=hashlib.sha256(jar.read_bytes()).hexdigest()
        print(jar,digest)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('server',type=Path,help='Fabric server with versions/26.3 and libraries')
    p.add_argument('--jdk',type=Path,default=Path(shutil.which('javac') or '').resolve().parent.parent)
    p.add_argument('--test',action='store_true')
    args=p.parse_args()
    compile_mod(args.server,args.jdk,args.test)
