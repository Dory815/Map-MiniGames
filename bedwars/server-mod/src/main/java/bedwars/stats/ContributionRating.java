package bedwars.stats;

import java.math.BigDecimal;
import java.math.BigInteger;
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
    private static final int VERSION = 4;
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

    private static int count(CompoundTag p, String stat) {
        return p.getIntOr(stat, 0);
    }

    // The resource/kill terms are integral hundredths. Group beds by roster size
    // so a 1/3 bed share never loses precision between matches or restarts.
    private static void record(CompoundTag profile, CompoundTag p, int rosterSize) {
        long cents = 400L * (count(p, "kills") - (long)count(p, "deaths"))
            + 100L * count(p, "naturalDiamonds") + 150L * count(p, "killLootDiamonds")
            + 200L * count(p, "naturalEmeralds") + 300L * count(p, "killLootEmeralds")
            + count(p, "killLootXp");
        profile.putLong("contributionCents", profile.getLongOr("contributionCents", 0) + cents);
        profile.putInt("contributionGames", profile.getIntOr("contributionGames", 0) + 1);
        int beds = count(p, "beds");
        if (beds != 0) {
            CompoundTag bySize = profile.getCompoundOrEmpty("bedsByRosterSize");
            String size = Integer.toString(rosterSize);
            bySize.putLong(size, bySize.getLongOr(size, 0) + beds);
            profile.put("bedsByRosterSize", bySize);
        }
    }

    private static int averageMilli(CompoundTag profile) {
        int games = profile.getIntOr("contributionGames", 0);
        if (games == 0) return 0;
        BigInteger numerator = BigInteger.valueOf(profile.getLongOr("contributionCents", 0))
            .multiply(BigInteger.TEN);
        BigInteger denominator = BigInteger.ONE;
        CompoundTag beds = profile.getCompoundOrEmpty("bedsByRosterSize");
        for (String size : beds.keySet()) {
            BigInteger n = new BigInteger(size);
            BigInteger factor = n.divide(n.gcd(denominator));
            denominator = denominator.multiply(factor);
            BigInteger term = BigInteger.valueOf(beds.getLongOr(size, 0))
                .multiply(BigInteger.valueOf(30_000)).multiply(denominator.divide(n));
            numerator = numerator.multiply(factor).add(term);
        }
        return new BigDecimal(numerator).divide(
            new BigDecimal(denominator.multiply(BigInteger.valueOf(games))), 0,
            RoundingMode.HALF_UP).intValueExact();
    }

    private static int clamped(long score) {
        return Math.toIntExact(Math.max(FLOOR, score));
    }

    public static int migrate(CommandStorage storage) {
        CompoundTag saved = storage.get(DB);
        if (saved.getIntOr("contributionVersion", 0) >= VERSION) return 1;
        CompoundTag db = saved.copy();
        CompoundTag players = db.getCompoundOrEmpty("players");
        Map<String, CompoundTag> profiles = new HashMap<>();
        Map<String, Long> oldBonuses = new HashMap<>();
        ListTag history = storage.get(HISTORY).getListOrEmpty("matches");
        for (int i = 0; i < history.size(); i++) {
            CompoundTag match = history.getCompoundOrEmpty(i);
            if (!"finished".equals(match.getStringOr("status", ""))) continue;
            ListTag roster = match.getListOrEmpty("players");
            for (int slot = 0; slot < roster.size(); slot++) {
                CompoundTag p = roster.getCompoundOrEmpty(slot);
                String key = key(p);
                CompoundTag profile = profiles.computeIfAbsent(key, ignored -> new CompoundTag());
                record(profile, p, roster.size());
                oldBonuses.merge(key, Math.round(1000 * p.getDoubleOr("performanceDelta", 0)), Long::sum);
                double after = p.getDoubleOr("after", 1000);
                if (match.getIntOr("ratingVersion", 0) < 3) after -= 800;
                profile.putInt("milli", Math.toIntExact(Math.round(1000 * after)));
            }
        }
        profiles.forEach((key, profile) -> {
            int avg = averageMilli(profile);
            int current = rating(players, key, profile.getIntOr("milli", INITIAL));
            profile.putInt("milli", clamped(current - oldBonuses.get(key) + avg));
            profile.putInt("contributionMilli", avg);
            players.put(key, profile);
        });
        db.put("players", players);
        db.putInt("contributionVersion", VERSION);
        storage.set(DB, db);
        return 1;
    }

    public static int settle(CommandStorage storage) {
        CompoundTag live = storage.get(MatchStats.LIVE).copy();
        CompoundTag match = live.getCompoundOrEmpty("match");
        if (!"settling".equals(match.getStringOr("status", ""))) return 0;
        if (match.getBooleanOr("contributionSettled", false)) return 1;
        migrate(storage);
        CompoundTag db = storage.get(DB).copy();
        CompoundTag players = db.getCompoundOrEmpty("players");
        ListTag roster = match.getListOrEmpty("players");
        for (int i = 0; i < roster.size(); i++) {
            CompoundTag p = roster.getCompoundOrEmpty(i);
            if (!p.contains("resultDelta")) return 0;
            String key = key(p);
            CompoundTag profile = players.getCompoundOrEmpty(key);
            int before = rating(players, key, INITIAL);
            int prior = profile.getIntOr("contributionMilli", 0);
            record(profile, p, roster.size());
            int avg = averageMilli(profile);
            int delta = Math.subtractExact(avg, prior);
            int after = clamped((long)before + 1000L * p.getIntOr("resultDelta", 0) + delta);
            profile.putInt("milli", after);
            profile.putInt("contributionMilli", avg);
            players.put(key, profile);
            p.putInt("beforeMilli", before);
            p.putDouble("before", before / 1000.0);
            p.putDouble("after", after / 1000.0);
            p.putDouble("contributionBefore", prior / 1000.0);
            p.putDouble("contributionAfter", avg / 1000.0);
            p.putInt("contributionGames", profile.getIntOr("contributionGames", 0));
            p.putDouble("performanceDelta", delta / 1000.0);
        }
        match.putBoolean("contributionSettled", true);
        db.put("players", players);
        storage.set(DB, db);
        storage.set(MatchStats.LIVE, live);
        return 1;
    }
}
