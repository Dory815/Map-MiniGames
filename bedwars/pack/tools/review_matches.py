"""Replay Bed Wars matches in play order. Optional extras: pip install openskill."""
import argparse
from collections import defaultdict
from itertools import combinations
import gzip
import io
import json
import math
from pathlib import Path
import struct


def read_storage(path):
    raw = path.read_bytes()
    if raw[:2] == b'\x1f\x8b':
        raw = gzip.decompress(raw)
    stream = io.BytesIO(raw)

    def number(fmt):
        return struct.unpack('>' + fmt, stream.read(struct.calcsize('>' + fmt)))[0]

    def string():
        return stream.read(number('H')).decode('utf8', errors='replace')

    def tag(kind):
        if 1 <= kind <= 6:
            return number('bhiqfd'[kind - 1])
        if kind == 7:
            return list(stream.read(number('i')))
        if kind == 8:
            return string()
        if kind == 9:
            element = number('B')
            return [tag(element) for _ in range(number('i'))]
        if kind == 10:
            value = {}
            while child := number('B'):
                key = string()
                value[key] = tag(child)
            return value
        if kind in (11, 12):
            return [number('i' if kind == 11 else 'q') for _ in range(number('i'))]
        raise ValueError(f'Unknown NBT tag {kind}')

    if number('B') != 10:
        raise ValueError('Expected a Java Edition command_storage.dat')
    string()
    return tag(10)


def replay(matches, model=None):
    losses = defaultdict(float)
    history = defaultdict(lambda: [0, 0, 0])  # games, beds, all kills
    ratings = {}
    pairs = 0
    for game in matches:
        if game.get('status') != 'finished':
            continue
        teams = defaultdict(list)
        for player in game['players']:
            teams[player['team']].append(player)
        if len(teams) < 2:
            continue
        mode = game['mode']
        typical = len(game['players']) // len(teams)
        strength, attack, ranks, members = {}, {}, {}, {}
        offset = 0 if game.get('ratingVersion', 0) >= 3 else 800
        for team, players in teams.items():
            strength[team] = sum(p['before'] - offset for p in players) // typical
            attack[team] = 0.0
            for p in players:
                key = tuple(p['uuid'])
                games, beds, kills = history[(mode, key)]
                attack[team] += (beds + kills) / (5 + games) / typical
                if model and key not in ratings:
                    ratings[key] = model.rating()
            if model:
                members[team] = [ratings[tuple(p['uuid'])] for p in players]
            ranks[team] = -game['teams'][str(team)].get('eliminated', 2**31 - 1)
        for a, b in combinations(teams, 2):
            y = (1 if ranks[a] < ranks[b] else 0 if ranks[a] > ranks[b] else 0.5)
            baseline = (strength[a] - strength[b]) / 800 + 0.5
            personal = 0.04 * (attack[a] - attack[b])
            predictions = {'result': baseline, 'result+beds+all_kills': baseline + personal}
            if model:
                predictions['openskill'] = model.predict_win([members[a], members[b]])[0]
            for key, probability in predictions.items():
                probability = max(0.05, min(0.95, probability))
                losses[key] -= y * math.log(probability) + (1-y) * math.log(1-probability)
            pairs += 1
        if model:
            order = list(teams)
            updated = model.rate([members[t] for t in order], ranks=[ranks[t] for t in order])
            for team, group in zip(order, updated):
                for p, rating in zip(teams[team], group):
                    ratings[tuple(p['uuid'])] = rating
        for p in game['players']:
            stat = history[(mode, tuple(p['uuid']))]
            stat[0] += 1
            stat[1] += p['beds']
            stat[2] += p['kills']
    return {'team_pairs': pairs, 'mean_log_loss': {k: v/pairs for k, v in losses.items()}}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('storage', type=Path)
    parser.add_argument('--json', type=Path, help='also export raw match history')
    parser.add_argument('--openskill', action='store_true')
    args = parser.parse_args()
    root = read_storage(args.storage)
    matches = root['data']['contents']['history']['matches']
    if args.json:
        args.json.write_text(json.dumps(matches, ensure_ascii=False, indent=2), encoding='utf8')
    model = None
    if args.openskill:
        from openskill.models import PlackettLuce
        model = PlackettLuce()
    print(json.dumps(replay(matches, model), indent=2))


if __name__ == '__main__':
    main()

