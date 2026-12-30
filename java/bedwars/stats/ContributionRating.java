package bedwars.stats;

import java.math.BigDecimal;

import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.CommandStorage;

public final class ContributionRating {
    private static final Identifier DB = Identifier.parse("bwr:db");
    private static final Identifier HISTORY = Identifier.parse("bwr:history");
    private static final int VERSION = 5;
    private static final int INITIAL = 200_000;
    private static final int FLOOR = 50_000;

    private ContributionRating() {}

    private static String key(CompoundTag p) {
        int[] id = p.getIntArray("uuid").orElseThrow();
        if (id.length != 4) throw new IllegalArgumentException("Invalid Bed Wars participant UUID");
        return id[0] + "_" + id[1] + "_" + id[2] + "_" + id[3];
    }

    private static int rating(CompoundTag players, String key, int fallback) {
        if (!players.contains(key)) return fallback;
        return players.getCompound(key).map(p -> p.getIntOr("milli", INITIAL))
            .orElseGet(() -> (players.getIntOr(key, 1000) - 800) * 1000);
    }

    public static int median(CompoundTag players) {
        int[] values = players.keySet().stream().mapToInt(k -> rating(players, k, INITIAL)).sorted().toArray();
        if (values.length == 0) return INITIAL;
        int middle = values.length / 2;
        return (int)(((long)values[(values.length-1)/2] + values[middle] + 1) / 2);
    }

    private static int roundContribution(CompoundTag p) {
        var parts = new CompoundTag();
        parts.putLong("kills", 300L * count(p, "kills"));
        parts.putLong("deaths", -300L * count(p, "deaths"));
        parts.putLong("naturalDiamonds", 100L * count(p, "naturalDiamonds"));
        parts.putLong("killLootDiamonds", 200L * count(p, "killLootDiamonds"));
        parts.putLong("naturalEmeralds", 150L * count(p, "naturalEmeralds"));
        parts.putLong("killLootEmeralds", 300L * count(p, "killLootEmeralds"));
        parts.putLong("killLootXp", count(p, "killLootXp"));
        parts.putLong("beds", count(p, "bedScoreMilli"));
        long subtotal = parts.keySet().stream().mapToLong(k -> parts.getLongOr(k, 0)).sum();
        BigDecimal damage = BigDecimal.valueOf(p.getDoubleOr("damageBeforeArmor", 0)).multiply(BigDecimal.valueOf(5));
        parts.putDouble("damage", damage.doubleValue());
        p.put("performancePartsMilli", parts);
        return BigDecimal.valueOf(subtotal).add(damage).setScale(0, RoundingMode.HALF_UP).intValueExact();
    }

    private static int count(CompoundTag p, String stat) {
        return p.getIntOr(stat, 0);
    }

    // Units of 1/1200 point keep XP (1/120 point) and all item coefficients exact.
    private static void record(CompoundTag profile, CompoundTag p, int bedKills) {
        long units = 3600L * ((long) count(p, "kills") + bedKills - count(p, "deaths"))
            + 900L * count(p, "naturalDiamonds") + 1800L * count(p, "killLootDiamonds")
            + 1200L * count(p, "naturalEmeralds") + 3000L * count(p, "killLootEmeralds")
            + 10L * count(p, "killLootXp");
        BigDecimal value = new BigDecimal(profile.getStringOr("contributionUnits", "0"))
            .add(BigDecimal.valueOf(units))
            .add(BigDecimal.valueOf(p.getDoubleOr("damageBeforeArmor", 0)).multiply(BigDecimal.valueOf(60)));
        profile.putString("contributionUnits", value.toPlainString());
        profile.putInt("contributionGames", profile.getIntOr("contributionGames", 0) + 1);
    }

    private static int averageMilli(CompoundTag profile) {
        int games = profile.getIntOr("contributionGames", 0);
        if (games == 0) return 0;
        return new BigDecimal(profile.getStringOr("contributionUnits", "0"))
            .multiply(BigDecimal.valueOf(1000))
            .divide(BigDecimal.valueOf(1200L * games), 0, RoundingMode.HALF_UP).intValueExact();
    }

    private static int clamped(long score) {
        return Math.toIntExact(Math.max(FLOOR, score));
    }

    public static int migrate(CommandStorage storage) {
        if (storage.get(DB).getIntOr("contributionVersion", 0) >= 6) return 1;
        migrateLegacyProfiles(storage);
        CompoundTag db = storage.get(DB).copy();
        db.putInt("contributionVersion", 6);
        storage.set(DB, db);
        return 1;
    }

    private static int migrateLegacyProfiles(CommandStorage storage) {
        CompoundTag saved = storage.get(DB);
        if (saved.getIntOr("contributionVersion", 0) >= VERSION) return 1;
        CompoundTag db = saved.copy();
        CompoundTag players = db.getCompoundOrEmpty("players");
        Map<String, CompoundTag> profiles = new HashMap<>();
        Map<String, Long> oldBonuses = new HashMap<>();
        boolean useTeamSize = "teamSize".equals(System.getProperty("bedwars.legacyBeds", "preserve"));
        ListTag history = storage.get(HISTORY).getListOrEmpty("matches");
        for (int i = 0; i < history.size(); i++) {
            CompoundTag match = history.getCompoundOrEmpty(i);
            if (!"finished".equals(match.getStringOr("status", "")) || !match.getBooleanOr("ranked",true)) continue;
            ListTag roster = match.getListOrEmpty("players");
            String fingerprint = useTeamSize ? LegacyBeds.fingerprint(roster) : "";
            for (int slot = 0; slot < roster.size(); slot++) {
                CompoundTag p = roster.getCompoundOrEmpty(slot);
                String key = key(p);
                CompoundTag profile = profiles.computeIfAbsent(key, ignored -> new CompoundTag());
                record(profile, p, useTeamSize ? LegacyBeds.credit(p, roster, fingerprint) : 0);
                oldBonuses.merge(key, Math.round(1000 * p.getDoubleOr("performanceDelta", 0)), Long::sum);
                double after = p.getDoubleOr("after", 1000);
                if (match.getIntOr("ratingVersion", 0) < 3) after -= 800;
                profile.putInt("milli", Math.toIntExact(Math.round(1000 * after)));
                profile.putInt("lastDelta", Math.toIntExact(Math.round(1000 *
                    (p.getDoubleOr("after", 0) - p.getDoubleOr("before", 0)))));
            }
        }
        profiles.forEach((key, profile) -> {
            int current = rating(players, key, profile.getIntOr("milli", INITIAL));
            // Version 4 already replaced the full legacy bonus with its latest average.
            long included = saved.getIntOr("contributionVersion", 0) >= 4
                ? players.getCompoundOrEmpty(key).getIntOr("contributionMilli", 0) : oldBonuses.get(key);
            if (!useTeamSize) {
                // Seed the historical mean with precisely the personal points already
                // embedded in the active profile. The old final rating stays intact.
                BigDecimal units = BigDecimal.valueOf(included)
                    .multiply(BigDecimal.valueOf(1.2)).multiply(BigDecimal.valueOf(profile.getIntOr("contributionGames", 0)));
                profile.putString("contributionUnits", units.toPlainString());
            }
            int avg = averageMilli(profile);
            profile.putInt("milli", clamped(current - included + avg));
            profile.putInt("contributionMilli", avg);
            players.put(key, profile);
        });
        db.put("players", players);
        db.putString("legacyBedPolicy", useTeamSize ? "teamSize" : "preserve");
        db.putInt("contributionVersion", VERSION);
        storage.set(DB, db);
        return 1;
    }

    public static int settle(CommandStorage storage) {
        CompoundTag live = storage.get(MatchStats.LIVE).copy();
        CompoundTag match = live.getCompoundOrEmpty("match");
        if (!"settling".equals(match.getStringOr("status", "")) || !match.getBooleanOr("ranked",true)) return 0;
        if (match.getBooleanOr("contributionSettled", false)) return 1;
        migrate(storage);
        CompoundTag db = storage.get(DB).copy();
        CompoundTag players = db.getCompoundOrEmpty("players");
        ListTag roster = match.getListOrEmpty("players");
        int n = roster.size();
        int[] balances = new int[n];
        long[] raw = new long[n];
        String[] ids = new String[n];
        var seen = new java.util.HashSet<String>();
        boolean v10 = match.getIntOr("ratingVersion", 0) == 7;
        if (v10) {
            if (n == 0) return 0;
            int[] sizes = new int[9], ends = new int[9];
            long[] sums = new long[9];
            CompoundTag teams = match.getCompoundOrEmpty("teams");
            for (int i = 0; i < roster.size(); i++) {
                CompoundTag p = roster.getCompoundOrEmpty(i);
                int t = p.getIntOr("team", 0);
                if (t < 1 || t > 8 || !p.contains("beforeMilli")) return 0;
                sums[t] += p.getIntOr("beforeMilli", 0);
                sizes[t]++;
            }
            for (int t = 1; t <= 8; t++) if (sizes[t] > 0) {
                CompoundTag team = teams.getCompoundOrEmpty(Integer.toString(t));
                if (team.getIntOr("size", -1) != sizes[t]) return 0;
                ends[t] = team.getIntOr("eliminated", Integer.MAX_VALUE);
            }
            int[] scores = Placement.scores(sums, sizes, ends);
            for (int i = 0; i < roster.size(); i++) {
                CompoundTag p = roster.getCompoundOrEmpty(i);
                int score = scores[p.getIntOr("team", 0)];
                p.putInt("resultDeltaMilli", score);
                p.putDouble("resultDelta", score / 1000.0);
            }
        }
        for (int i = 0; i < roster.size(); i++) {
            CompoundTag p = roster.getCompoundOrEmpty(i);
            if (!p.contains("resultDelta")) return 0;
            String key = key(p);
            if (!seen.add(key)) return 0;
            ids[i] = key;
            CompoundTag profile = players.getCompoundOrEmpty(key);
            int before = rating(players, key, p.getIntOr("beforeMilli", INITIAL));
            int delta;
            if (match.getIntOr("ratingVersion", 0) >= 6) {
                delta = roundContribution(p);
            } else {
                // Finish rounds opened before the upgrade with their recorded rule.
                int prior = profile.getIntOr("contributionMilli", 0);
                record(profile, p, count(p, "bedKillCredit"));
                int avg = averageMilli(profile);
                delta = Math.subtractExact(avg, prior);
                profile.putInt("contributionMilli", avg);
                p.putDouble("contributionBefore", prior / 1000.0);
                p.putDouble("contributionAfter", avg / 1000.0);
                p.putInt("contributionGames", profile.getIntOr("contributionGames", 0));
            }
            long result = v10 ? p.getIntOr("resultDeltaMilli", 0) : 1000L * p.getIntOr("resultDelta", 0);
            balances[i] = before;
            raw[i] = result + delta;
            p.putDouble("performanceDelta", delta / 1000.0);
            players.put(key, profile);
        }

        // Version 7 remains the placement formula. Store the extra correction
        // separately so older records and the original performance parts stay intact.
        int[] changes = null;
        if (v10) {
            changes = ZeroSum.settle(balances, raw, ids, match.getIntOr("id", 0), FLOOR);
            long total = java.util.Arrays.stream(raw).sum();
            match.putBoolean("zeroSum", true);
            match.putLong("rawDeltaTotalMilli", total);
            match.putDouble("meanRawDelta", total / (1000.0 * n));
        }
        for (int i = 0; i < n; i++) {
            CompoundTag p = roster.getCompoundOrEmpty(i);
            String key = ids[i];
            CompoundTag profile = players.getCompoundOrEmpty(key);
            int before = balances[i];
            int after;
            if (v10) {
                after = Math.addExact(before, changes[i]);
                long adjustment = changes[i] - raw[i];
                p.putLong("balanceDeltaMilli", adjustment);
                p.putDouble("balanceDelta", adjustment / 1000.0);
                p.putInt("deltaMilli", changes[i]);
                p.putInt("afterMilli", after);
            } else {
                after = clamped((long)before + raw[i]);
            }
            profile.putInt("milli", after);
            profile.putInt("lastDelta", after - before);
            profile.putBoolean("pendingNotice", true);
            players.put(key, profile);
            p.putInt("beforeMilli", before);
            p.putDouble("before", before / 1000.0);
            p.putDouble("after", after / 1000.0);
        }
        match.putBoolean("contributionSettled", true);
        db.put("players", players);
        storage.set(DB, db);
        storage.set(MatchStats.LIVE, live);
        return 1;
    }
}
