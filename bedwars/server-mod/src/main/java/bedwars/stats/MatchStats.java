package bedwars.stats;

import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.CommandStorage;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;

public final class MatchStats {
    public static final Identifier LIVE = Identifier.fromNamespaceAndPath("bwr", "live");
    public static final String NATURAL = "bwr.natural_resource";
    private MatchStats() {}

    public static void markCollector(Identifier key, CompoundTag root) {
        if (LIVE.equals(key)) {
            CompoundTag match = root.getCompoundOrEmpty("match");
            if (match.getIntOr("schema", 0) == 2 && "playing".equals(match.getStringOr("status", ""))) {
                match.putInt("collector", 2);
            }
        }
    }

    private static CompoundTag member(CompoundTag match, ServerPlayer player) {
        if (match.getIntOr("schema", 0) != 2 || !"playing".equals(match.getStringOr("status", ""))
                || player.isSpectator() || !player.entityTags().contains("bw.play")
                || player.entityTags().contains("GLOBAL.SPEC")) return null;
        Scoreboard scores = player.level().getScoreboard();
        Objective objective = scores.getObjective("br.slot");
        if (objective == null) return null;
        ReadOnlyScoreInfo info = scores.getPlayerScoreInfo(player, objective);
        ListTag players = match.getListOrEmpty("players");
        if (info == null || info.value() < 0 || info.value() >= players.size()) return null;
        CompoundTag entry = players.getCompoundOrEmpty(info.value());
        return entry.read("uuid", UUIDUtil.CODEC).filter(player.getUUID()::equals).isPresent() ? entry : null;
    }

    public static void pickup(ServerPlayer player, String field, int count) {
        CommandStorage storage = player.level().getServer().getCommandStorage();
        CompoundTag root = storage.get(LIVE);
        CompoundTag entry = member(root.getCompoundOrEmpty("match"), player);
        if (entry != null && count > 0) {
            entry.putInt(field, entry.getIntOr(field, 0) + count);
            storage.set(LIVE, root);
        }
    }

    public static void damage(ServerPlayer attacker, ServerPlayer victim, float amount) {
        if (!(amount > 0) || !Float.isFinite(amount) || attacker == victim) return;
        CommandStorage storage = victim.level().getServer().getCommandStorage();
        CompoundTag root = storage.get(LIVE);
        CompoundTag match = root.getCompoundOrEmpty("match");
        CompoundTag from = member(match, attacker);
        CompoundTag to = member(match, victim);
        if (from == null || to == null || from.getIntOr("team", 0) == to.getIntOr("team", 0)) return;
        from.putDouble("damageBeforeArmor", from.getDoubleOr("damageBeforeArmor", 0) + amount);
        storage.set(LIVE, root);
    }
}
