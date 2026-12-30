"""Publish the current BedWars build using Git and an authenticated GitHub CLI."""
import hashlib
import io
import json
import re
import subprocess
import tempfile
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_STORED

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
            files.update({"LISENCE": read("LISENCE"), "README.md": read("bedwars/README.md"),
                          "SHA256SUMS": sums})
            for name, data in files.items():
                info = ZipInfo(name)
                info.create_system = 3
                z.writestr(info, data)
        link = f"https://github.com/{REPO}/tree/{tag}"
        notes = (f"**{description}**\n\n适用 Minecraft Java 26.3、Fabric 服务端和 Java 25。"
                 f"下载 {package.name}，解压后按 README.md 安装数据包和模组。"
                 f"全新安装请配套使用本版本的 [基础地图]({link})。\n\n"
                 "本项目为 [wifi-left 等作者的 Map-MiniGames](https://github.com/wifi-left/Map-MiniGames) 修改版。"
                 f"遵循 CC BY-NC-SA 4.0 及[附加协议](https://github.com/{REPO}/blob/{tag}/LISENCE)。")
        subprocess.run(["gh", "release", "create", tag, str(package), "-R", REPO,
                        "--title", f"起床战争 {tag} · Minecraft 26.3", "--target", commit,
                        "--notes", notes, "--latest"], check=True)

def main():
    commit = run("git", "rev-parse", "HEAD").decode().strip()
    subject = run("git", "log", "-1", "--format=%s").decode("utf-8").strip()
    match = re.fullmatch(r"BedWars V([1-9][0-9]*) · (.+)", subject)
    if not match:
        print("No BedWars release in this commit.")
        return
    version, description = match.groups()
    existing = json.loads(run("gh", "release", "list", "-R", REPO, "--limit", "100", "--json", "tagName"))
    if not any(r["tagName"] == f"V{version}" for r in existing):
        publish(int(version), commit, description)

if __name__ == "__main__":
    main()
