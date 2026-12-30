"""检查 Minecraft 26.3 起床战争存档并迁移至停服的独立世界。仅需 Python 3.10+。"""

import argparse
import gzip
import hashlib
import io
import os
import struct
import tempfile
import zlib
from pathlib import Path

STORAGE = Path("data/bwr/command_storage.dat")
MAX_BYTES = 128 * 1024 * 1024


def check(condition, message):
    if not condition:
        raise ValueError(message)


class Nbt:
    """只读 Java 版 NBT，绝不重新序列化服务器数据。"""

    def __init__(self, raw):
        self.stream = io.BytesIO(raw)

    def take(self, size):
        data = self.stream.read(size)
        check(len(data) == size, "NBT 数据不完整")
        return data

    def number(self, fmt):
        return struct.unpack(">" + fmt, self.take(struct.calcsize(">" + fmt)))[0]

    def string(self):
        # DataInput.readUTF 使用 Java Modified UTF-8。
        raw = self.take(self.number("H")).replace(b"\xc0\x80", b"\x00")
        return raw.decode("utf-8", "surrogatepass")

    def length(self):
        size = self.number("i")
        check(0 <= size <= self.stream.getbuffer().nbytes - self.stream.tell(), "NBT 长度无效")
        return size

    def payload(self, tag, depth=0):
        check(depth <= 128, "NBT 嵌套过深")
        if 1 <= tag <= 6:
            return self.number(" bhiqfd"[tag])
        if tag == 8:
            return self.string()
        if tag in (7, 11, 12):
            raw = self.take(self.length() * {7: 1, 11: 4, 12: 8}[tag])
            if tag == 11:
                return tuple(n for (n,) in struct.iter_unpack(">i", raw))
            return raw
        if tag == 9:
            element, count = self.number("B"), self.length()
            check(element <= 12 and (element or not count), "NBT 列表类型无效")
            return [self.payload(element, depth + 1) for _ in range(count)]
        if tag == 10:
            values = {}
            while child := self.number("B"):
                key = self.string()
                check(key not in values, "NBT 键重复")
                values[key] = self.payload(child, depth + 1)
            return values
        raise ValueError("NBT 类型无效")

    def root(self):
        check(self.number("B") == 10, "根标签必须是 Compound")
        self.string()
        values = self.payload(10)
        check(not self.stream.read(1), "NBT 尾部有多余数据")
        return values


def inspect(blob):
    """只返回汇总信息。历史 after 可能使用旧分制，当前评分以 db 为准。"""
    with gzip.GzipFile(fileobj=io.BytesIO(blob)) as stream:
        raw = stream.read(MAX_BYTES + 1)
    check(len(raw) <= MAX_BYTES, "解压后超过读取上限")
    root = Nbt(raw).root()
    check(root.get("DataVersion") == 5023, "仅支持 Minecraft 26.3 的存档")
    contents = root["data"]["contents"]
    db = contents["db"]
    check(db["contributionVersion"] == 6, "评分档案版本不兼容，请使用 V15 存档")
    profiles, history = db["players"], contents["history"]["matches"]
    check(isinstance(profiles, dict) and isinstance(history, list), "玩家或历史数据类型错误")
    for key, profile in profiles.items():
        parts = key.split("_")
        check(len(parts) == 4 and all(-(2**31) <= int(v) < 2**31 and str(int(v)) == v
                                      for v in parts), "档案 UUID 格式错误")
        check(isinstance(profile, dict) and isinstance(profile["milli"], int), "缺少有效评分")

    last_id = finished = practice = zero_sum = entries = 0
    latest_scores = {}
    for match in history:
        mid = match["id"]
        check(isinstance(mid, int) and last_id < mid < 2**31 - 1, "对局编号重复、倒序或溢出")
        last_id = mid
        check(match["status"] in ("finished", "aborted"), "历史中存在未结束的对局")
        complete = match["status"] == "finished"
        unranked = complete and not match.get("ranked", True)
        finished += complete and not unranked
        practice += unranked
        roster = match["players"]
        check(isinstance(roster, list), "参赛记录类型错误")
        entries += len(roster)
        seen = set()
        delta = 0
        for player in roster:
            uuid = player["uuid"]
            check(isinstance(uuid, tuple) and len(uuid) == 4, "参赛 UUID 格式错误")
            check(tuple(player["key"][k] for k in "abcd") == uuid, "参赛 UUID 与 key 不一致")
            key = "_".join(map(str, uuid))
            check(key not in seen, "存在重复参赛记录")
            seen.add(key)
            if unranked:
                check(not match.get("zeroSum") and player["beforeMilli"] == player["afterMilli"]
                      and player["deltaMilli"] == 0, "练习局出现分数变化")
            elif complete:
                check(key in profiles, "已结算对局缺少对应档案")
                latest_scores[key] = round(player["after"] * 1000)
            if match.get("zeroSum"):
                check(complete and player["beforeMilli"] + player["deltaMilli"] ==
                      player["afterMilli"] == latest_scores[key], "零和对局分项不一致")
                delta += player["deltaMilli"]
        if match.get("zeroSum"):
            check(delta == 0, "零和对局增减总计不为零")
            zero_sum += 1
    live = contents.get("live", {}).get("match")
    if live:
        check(live.get("status") in ("finished", "aborted"), "有未结算对局，请等结束后重新导出")
        check(history and history[-1] == live, "最后一局与历史末尾不一致，请重新导出")
    return {
        "对局": len(history), "已结算": finished, "练习局": practice, "已中止": len(history) - finished - practice,
        "已验证零和": zero_sum, "参赛人次": entries, "档案": len(profiles),
        "未缓存名称": sum(not p.get("name") for p in profiles.values()),
        "当前分与末次历史原值不同（保留当前分）": sum(
            profiles[k]["milli"] != v for k, v in latest_scores.items()),
        "最大编号": last_id, "下一局编号": last_id + 1,
    }


def migrate(source, world=None):
    with Path(source).open("rb") as stream:
        blob = stream.read(MAX_BYTES + 1)
    check(len(blob) <= MAX_BYTES, "压缩文件超过读取上限")
    try:
        report = inspect(blob)
    except (KeyError, TypeError, AttributeError, OverflowError, UnicodeError) as error:
        raise ValueError("不是完整的起床战争 bwr 存档") from error
    report["SHA-256"] = hashlib.sha256(blob).hexdigest()
    if world is None:
        return report
    target = Path(world) / STORAGE
    target.parent.mkdir(parents=True, exist_ok=True)
    # 同目录先落盘，再原子发布。Windows 的 rename 会拒绝覆盖，POSIX 上需用 link。
    temp = tempfile.NamedTemporaryFile(dir=target.parent, prefix=".bwr-", delete=False)
    path = Path(temp.name)
    try:
        with temp as stream:
            stream.write(blob)
            stream.flush()
            os.fsync(stream.fileno())
        check(path.read_bytes() == blob, "临时文件写入校验失败")
        try:
            if os.name == "nt":
                os.rename(path, target)
            else:
                os.link(path, target)
            report["迁移结果"] = "已迁移并逐字节核验"
        except FileExistsError:
            check(not target.is_symlink() and target.is_file() and target.read_bytes() == blob,
                  "目标已有不同档案，未覆盖。请使用全新的目标世界目录")
            report["迁移结果"] = "已有相同数据，复验通过"
        check(target.read_bytes() == blob, "目标文件与原文件不一致")
    finally:
        path.unlink(missing_ok=True)
    return report


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path, help="原世界 data/bwr/command_storage.dat")
    parser.add_argument("--world", type=Path, help="目标世界根目录，省略则仅检查")
    args = parser.parse_args()
    try:
        result = migrate(args.source, args.world)
    except (ValueError, OSError, EOFError, zlib.error) as error:
        parser.error(str(error))
    for key, value in result.items():
        print(key, value)


if __name__ == "__main__":
    main()
