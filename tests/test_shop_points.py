"""Check V15 shop markers against the block layout shipped in the Fabric JAR."""
import gzip
import json
import math
import re
import struct
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "resources"


def container_positions(name):
    with gzip.open(ROOT / "arenas" / (name + ".bw"), "rb") as fp:
        count, size = struct.unpack(">ii", fp.read(8))
        palette = []
        for _ in range(count):
            length, = struct.unpack(">H", fp.read(2))
            palette.append(fp.read(length).decode("ascii").split("[")[0])
        blocks = {(x, y, z): palette[idx] for x, y, z, idx in
                  struct.iter_unpack(">hhhH", fp.read(8 * size))}
    if name == "dappled_forest":
        build = ROOT / "data/bwr/function/forest/build.mcfunction"
        for x, y, z, block in re.findall(r"^setblock (-?\d+) (-?\d+) (-?\d+) (\w+)",
                                          build.read_text("utf8"), re.M):
            blocks[int(x), int(y), int(z)] = "minecraft:" + block
    return {pos for pos, block in blocks.items() if block == "minecraft:barrel"}


class ShopPointsTest(unittest.TestCase):
    def test_shop_markers_match_barrels(self):
        maps = set()
        points = 0
        for file in (ROOT / "data").rglob("*.mcfunction"):
            for line in file.read_text("utf8").splitlines():
                match = re.fullmatch(r"data modify storage bedwars:points (?:maps\.(\w+)|current)\.shops set value (.+)", line)
                if not match:
                    continue
                name = match[1] or "zhongmodi"
                with self.subTest(name=name, file=file.name):
                    markers = json.loads(re.sub(r'([{,])(\w+):', r'\1"\2":', match[2]))
                    lookup = {(p["x"], math.floor(p["y"]) - 1, p["z"]): p["tag"] for p in markers}
                    self.assertEqual(len(lookup), len(markers))
                    self.assertEqual(set(lookup.values()), {"shop", "shop2", "dmshop"})
                    # Ancient City also has a non-shop barrel on the central island.
                    barrels = container_positions(name)
                    if name == "ancient_city":
                        barrels.remove((-308, 33, 1710))
                    self.assertEqual(set(lookup), barrels)
                    if name in ("mogu", "space"):
                        # V15 red and blue bases, seen from their respective spawn points.
                        self.assertEqual(lookup[(-300, 31, 1628)], "shop")
                        self.assertEqual(lookup[(-300, 31, 1630)], "shop2")
                        self.assertEqual(lookup[(-310, 31, 1629)], "dmshop")
                        self.assertEqual(lookup[(-308, 31, 1790)], "shop")
                        self.assertEqual(lookup[(-308, 31, 1788)], "shop2")
                        self.assertEqual(lookup[(-298, 31, 1789)], "dmshop")
                    if match[1]:
                        maps.add(name)
                        points += len(lookup)
        self.assertEqual(len(maps), 17)
        self.assertEqual(points, 212)
