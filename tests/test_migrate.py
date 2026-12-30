"""纯合成存档，不依赖服务器或真实玩家数据。"""

import gzip
import struct
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from migrate import STORAGE, migrate


def string(text):
    raw = text.encode()
    return struct.pack(">H", len(raw)) + raw


def encode(value):
    if isinstance(value, dict):
        buf = bytearray()
        for key, item in value.items():
            tag, raw = encode(item)
            buf.extend(bytes([tag]) + string(key) + raw)
        return 10, bytes(buf) + b"\0"
    if isinstance(value, tuple):
        return 11, struct.pack(">i" + "i" * len(value), len(value), *value)
    if isinstance(value, list):
        return 9, struct.pack(">Bi", 10, len(value)) + b"".join(encode(v)[1] for v in value)
    if isinstance(value, str):
        return 8, string(value)
    if isinstance(value, float):
        return 6, struct.pack(">d", value)
    return 3, struct.pack(">i", value)


def fixture():
    players, roster = {}, []
    for i in (-1, 1):
        uuid = (i, 0, 0, 1)
        players[f"{i}_0_0_1"] = {"milli": 212000 + i}
        roster.append({"uuid": uuid, "key": dict(zip("abcd", uuid)), "beforeMilli": 200000,
                       "afterMilli": 200000 + i, "after": (200000 + i) / 1000, "deltaMilli": i})
    match = {"id": 2, "status": "finished", "players": roster, "zeroSum": 1}
    return {
        "db": {"players": players, "contributionVersion": 6},
        "history": {"matches": [{"id": 1, "status": "aborted", "players": []}, match]},
        "live": {"match": match}, "tmp": {"opaque": "保留的额外字段"},
    }


class MigrationTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.source = Path(temp.name) / "legacy.dat"
        self.world = Path(temp.name) / "world"
        self.target = self.world / STORAGE
        self.contents = fixture()
        self.match = self.contents["live"]["match"]

    def test_practice_does_not_require_profiles(self):
        self.match["ranked"] = 0
        self.match.pop("zeroSum")
        self.contents["db"]["players"].clear()
        for player in self.match["players"]:
            player.update(afterMilli=200000, after=200.0, deltaMilli=0)
        self.save()
        report = migrate(self.source)
        self.assertEqual(report["练习局"], 1)
        self.assertEqual(report["已结算"], 0)
        self.assertEqual(report["已中止"], 1)
        self.match["players"][0]["deltaMilli"] = 1
        self.save()
        with self.assertRaises(ValueError):
            migrate(self.source)

    def save(self):
        root = {"DataVersion": 5023, "data": {"contents": self.contents}}
        blob = gzip.compress(b"\x0a\0\0" + encode(root)[1], mtime=0)
        self.source.write_bytes(blob)
        return blob

    def test_audit_and_install(self):
        original = self.save()
        result = migrate(self.source)
        self.assertFalse(self.world.exists())
        self.assertEqual(result["下一局编号"], 3)
        self.assertEqual(result["档案"], 2)
        self.assertEqual(result["已中止"], 1)
        self.assertEqual(result["已验证零和"], 1)
        self.assertEqual(result["当前分与末次历史原值不同（保留当前分）"], 2)
        for _ in range(2):
            migrate(self.source, self.world)
            self.assertEqual(self.target.read_bytes(), original)
            self.assertFalse(self.target.samefile(self.source))
            self.assertEqual(list(self.target.parent.iterdir()), [self.target])

    def test_no_clobber(self):
        self.save()
        self.target.parent.mkdir(parents=True)
        self.target.write_bytes(b"keep")
        with self.assertRaises(ValueError):
            migrate(self.source, self.world)
        self.assertEqual(self.target.read_bytes(), b"keep")
        self.assertEqual(list(self.target.parent.iterdir()), [self.target])

    def rejected(self):
        self.save()
        with self.assertRaises(ValueError):
            migrate(self.source, self.world)
        self.assertFalse(self.world.exists())

    def test_duplicate_id(self):
        self.match["id"] = 1
        self.rejected()

    def test_unsettled(self):
        self.contents["live"]["match"] = {"id": 3, "status": "settling"}
        self.rejected()

    def test_missing_profile(self):
        self.contents["db"]["players"].clear()
        self.rejected()

    def test_disagreeing_uuid(self):
        self.match["players"][0]["key"]["a"] = 0
        self.rejected()

    def test_bad_zero_sum(self):
        self.match["players"][0].update(afterMilli=200001, after=200.001, deltaMilli=1)
        self.rejected()

    def test_corrupt_file(self):
        original = self.save()
        self.source.write_bytes(original[:-5])
        with self.assertRaises((EOFError, OSError, ValueError)):
            migrate(self.source, self.world)
        self.assertFalse(self.world.exists())


if __name__ == "__main__":
    unittest.main()
