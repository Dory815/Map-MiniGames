"""Regression checks for run_command signs rendered by the Bed Wars server."""
from collections import Counter
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[1]


class LobbySignTest(unittest.TestCase):
    def test_every_generated_button_is_waxed_and_enabled(self):
        buttons = Counter()
        for file in (ROOT / "resources/data/bwr/function").rglob("*.mcfunction"):
            for line in file.read_text("utf8").splitlines():
                if "setblock " not in line or "wall_sign" not in line or "run_command" not in line:
                    continue
                with self.subTest(file=file, line=line[:80]):
                    self.assertIn("is_waxed:1b", line)
                    self.assertIn("allow_op_features:1b", line)
                    pos = re.search(r"setblock (-?\d+ \d+ \d+) ", line).group(1)
                    command = re.search(r'"?command"?\s*:\s*"([^"]+)"', line).group(1)
                    buttons[pos, command] += 1
        self.assertEqual(buttons, Counter({
            ("-302 126 1721", "/function bedwars/before/trystart"): 1,
            ("-302 126 1699", "/trigger spec set 1"): 1,
            ("-305 126 1719", "/function bwr:sign/toggle"): 1,
            ("-305 126 1717", "/function bwr:sign/ranked"): 2,
        }))

    def test_no_stale_version_override(self):
        load = ROOT / "resources/data/bwr/function/load.mcfunction"
        self.assertNotIn("packVersion set value", load.read_text("utf8"))
        board = ROOT / "java/bedwars/stats/RankingBoard.java"
        self.assertNotRegex(board.read_text("utf8"), r'MOD_VERSION\s*=\s*"')
