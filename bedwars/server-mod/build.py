"""Build with a Java 25 JDK, a 26.3 game JAR and the launcher's existing libraries."""
import argparse
from pathlib import Path
import os
import subprocess
import tempfile
import zipfile

root = Path(__file__).resolve().parent
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("game", type=Path)
parser.add_argument("libraries", type=Path)
parser.add_argument("jdk", type=Path)
args = parser.parse_args()
jars = [args.game, *args.libraries.glob("net/fabricmc/sponge-mixin/*/*.jar")]
for group in ["com/google/code/gson/gson", "com/mojang/datafixerupper", "com/mojang/authlib", "com/mojang/logging",
              "com/mojang/brigadier", "com/google/guava/guava", "org/slf4j/slf4j-api", "io/netty/netty-buffer",
              "io/netty/netty-common", "it/unimi/dsi/fastutil", "org/joml/joml"]:
    jars.extend(sorted((args.libraries / group).glob("*/*.jar"), reverse=True))
loader = sorted(args.libraries.glob("net/fabricmc/fabric-loader/0.20*/*.jar"))[-1]
out = root / "build/bedwars-stats-2.11.0.jar"
out.parent.mkdir(exist_ok=True)
with tempfile.TemporaryDirectory(dir=out.parent) as tmp:
    tmp = Path(tmp)
    classes = tmp / "classes"
    classes.mkdir()
    with zipfile.ZipFile(loader) as z:
        extras = next(p for p in z.namelist() if "mixinextras-fabric" in p and p.endswith(".jar"))
        jars.append(Path(z.extract(extras, tmp)))
    javac = args.jdk / "bin" / ("javac.exe" if os.name == "nt" else "javac")
    subprocess.run([str(javac), "--release", "25", "-encoding", "UTF-8", "-proc:none", "-cp",
                    os.pathsep.join(map(str, jars)), "-d", str(classes),
                    *map(str, sorted((root / "src/main/java").rglob("*.java")))], check=True)
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        for folder in [classes, root / "src/main/resources"]:
            for path in sorted(folder.rglob("*")):
                if path.is_file():
                    z.write(path, path.relative_to(folder))
print(out)
