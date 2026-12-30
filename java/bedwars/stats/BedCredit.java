package bedwars.stats;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;

public final class BedCredit {
    private BedCredit() {}

    static int pointsMilli(int defenders, int size) {
        return Math.multiplyExact(750, Math.max(3 * defenders, size));
    }

    // The map invokes the break function at the same bed marker as the base trap.
    public static int record(CommandSourceStack source, int target) {
        if (!(source.getEntity() instanceof ServerPlayer breaker)) return 0;
        var storage = source.getServer().getCommandStorage();
        CompoundTag root = storage.get(MatchStats.LIVE);
        CompoundTag match = root.getCompoundOrEmpty("match");
        CompoundTag entry = MatchStats.member(match, breaker);
        int ownTeam = entry == null ? 0 : entry.getIntOr("team", 0);
        if (ownTeam == 0 || ownTeam == target) return 0;
        ListTag roster = match.getListOrEmpty("players");
        int size = 0, defenders = 0;
        for (int i = 0; i < roster.size(); i++) {
            var member = roster.getCompoundOrEmpty(i);
            if (member.getIntOr("team", 0) != target) continue;
            size++;
            var player = member.read("uuid", UUIDUtil.CODEC).map(source.getServer().getPlayerList()::getPlayer).orElse(null);
            if (player != null && player.level() == source.getLevel() && player.isAlive()
                    && MatchStats.member(match, player) != null
                    && player.position().distanceToSqr(source.getPosition()) <= 64.0) defenders++;
        }
        String teamKey = Integer.toString(target);
        var events = match.getCompoundOrEmpty("bedBreaks");
        if (events.contains(teamKey)) return 0;
        var scores = breaker.level().getScoreboard();
        Objective beds = scores.getObjective("br.beds");
        if (beds == null) return 0;
        var event = new CompoundTag();
        event.store("breaker", UUIDUtil.CODEC, breaker.getUUID());
        event.putInt("defenders", defenders);
        event.putInt("teamSize", size);
        if (match.getIntOr("ratingVersion", 0) >= 6) {
            int points = pointsMilli(defenders, size);
            event.putInt("bedScoreMilli", points);
            entry.putInt("bedScoreMilli", Math.addExact(entry.getIntOr("bedScoreMilli", 0), points));
        } else {
            int credit = Math.max(defenders * 3, size * 3 / 2);
            event.putInt("credit", credit);
            entry.putInt("bedKillCredit", entry.getIntOr("bedKillCredit", 0) + credit);
        }
        events.put(teamKey, event);
        match.put("bedBreaks", events);
        scores.getOrCreatePlayerScore(breaker, beds).add(1);
        // Persist even if the breaker disconnects before the next datapack sync.
        entry.putInt("beds", entry.getIntOr("beds", 0) + 1);
        storage.set(MatchStats.LIVE, root);
        return 1;
    }
}
