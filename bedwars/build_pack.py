"""Rebuild the BedWars overlay using the original NBT structures in the shipped ZIP."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
base = Path(__file__).resolve().parent
source = base / 'pack'
name = 'BedWars-Balance-26.3.zip'
dest = base / 'build' / name
dest.parent.mkdir(exist_ok=True)
with ZipFile(base.parent / 'datapacks' / name) as assets, ZipFile(dest, 'w', ZIP_DEFLATED) as out:
    for item in assets.namelist():
        if item.endswith('.nbt') and not (source / item).exists():
            out.writestr(item, assets.read(item))
    for p in sorted(source.rglob('*')):
        if p.is_file():
            out.write(p, p.relative_to(source).as_posix())
print(dest)
