"""Publish the archived BedWars builds using Git and an authenticated GitHub CLI."""
import hashlib
import io
import json
import subprocess
import tempfile
from pathlib import Path
from zipfile import ZipFile, ZIP_STORED

REPO = "Dory815/Map-MiniGames"
PACK = "BedWars-Balance-26.3.zip"

def run(*args):
    return subprocess.check_output(args)

def publish(version, commit, description):
    tag = f"V{version}"
    def read(path):
        return run("git", "show", f"{commit}:{path}")

    sums = read("bedwars/SHA256SUMS")
    hashes = {name: digest for digest, name in
              (line.split() for line in sums.decode().splitlines())}
    jar, = [k for k in hashes if k.startswith("bedwars-stats-") and k.endswith(".jar")]
    files = {PACK: read("datapacks/" + PACK), jar: read("bedwars/mods/" + jar)}
    for name, data in files.items():
        if hashlib.sha256(data).hexdigest() != hashes[name]:
            raise ValueError(f"{tag} {name} integrity check failed")
        with ZipFile(io.BytesIO(data)) as z:
            if z.testzip() is not None:
                raise ValueError(name)
            if "legacy-bed-targets.properties" in z.namelist():
                if any(s.strip() and not s.startswith(b"#") for s in
                       z.read("legacy-bed-targets.properties").splitlines()):
                    raise ValueError("Private data in mod")

    with tempfile.TemporaryDirectory() as td:
        package = Path(td) / f"BedWars-{tag}-26.3.zip"
        with ZipFile(package, "w", ZIP_STORED) as z:
            for name, data in files.items():
                z.writestr(name, data)
            z.writestr("LISENCE", read("LISENCE"))
            z.writestr("README.md", read("bedwars/README.md"))
            z.writestr("SHA256SUMS", sums)
        link = f"https://github.com/{REPO}/tree/{tag}"
        notes = (f"**{description}**\n\n适用 Minecraft Java 26.3、Fabric 服务端和 Java 25。"
                 f"下载 {package.name}，解压后按 README.md 安装数据包和模组。"
                 f"全新安装请配套使用本版本的 [基础地图]({link})。\n\n"
                 "本项目为 [wifi-left 等作者的 Map-MiniGames](https://github.com/wifi-left/Map-MiniGames) 修改版。"
                 f"遵循 CC BY-NC-SA 4.0 及[附加协议](https://github.com/{REPO}/blob/{tag}/LISENCE)。")
        subprocess.run(["gh", "release", "create", tag, str(package), "-R", REPO,
                        "--title", f"起床战争 {tag} · Minecraft 26.3", "--target", commit,
                        "--notes", notes, "--latest" if version == 14 else "--latest=false"], check=True)

def main():
    history = run("git", "log", "--first-parent", "--format=%H %s", "-n", "30").decode()
    versions = {}
    for line in history.splitlines():
        commit, message = line.split(" ", 1)
        if message.startswith("BedWars V") and " · " in message:
            tag, description = message.split(" · ", 1)
            versions[int(tag[9:])] = (commit, description)
    if set(versions) != set(range(2, 15)):
        raise RuntimeError("Check out master with full version history first")
    existing = json.loads(run("gh", "release", "list", "-R", REPO, "--limit", "100", "--json", "tagName"))
    for v in sorted(versions):
        if not any(r["tagName"] == f"V{v}" for r in existing):
            publish(v, *versions[v])

if __name__ == "__main__":
    main()
