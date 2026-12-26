package bedwars.stats;

import java.math.BigDecimal;
import java.util.*;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.TeamColor;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public final class RankingBoard {
    public static final String OBJECTIVE = "bwr.top10";
    private static final Identifier DB = Identifier.parse("bwr:db");
    private record Row(UUID id, String name, int rating, Integer delta) {
        String line() { return name + "   " + points(rating) + "   " + (delta == null ? "—" : signed(delta)); }
    }
    // A reconnect must receive the objective again, even for the same UUID.
    private record View(List<Row> rows, DisplaySlot slot) {}
    private final Map<ServerGamePacketListenerImpl,View> sent = new WeakHashMap<>();

    private static DisplaySlot slotFor(ServerPlayer player) {
        var team = player.getTeam();
        return team == null ? DisplaySlot.SIDEBAR : team.getColor()
            .map(TeamColor::displaySlot).orElse(DisplaySlot.SIDEBAR);
    }
    private static void restore(ServerPlayer p, DisplaySlot slot) {
        p.connection.send(new ClientboundSetDisplayObjectivePacket(slot, p.level().getScoreboard().getDisplayObjective(slot)));
    }
    private static String points(int milli) {
        return BigDecimal.valueOf(milli, 3).stripTrailingZeros().toPlainString();
    }
    private static String signed(int milli) { return (milli >= 0 ? "+" : "") + points(milli); }
    private static String key(UUID id) {
        int[] a = UUIDUtil.uuidToIntArray(id);
        return a[0]+"_"+a[1]+"_"+a[2]+"_"+a[3];
    }
    private static UUID decode(String key) {
        String[] parts = key.split("_");
        if (parts.length != 4) return null;
        try { return UUIDUtil.uuidFromIntArray(Arrays.stream(parts).mapToInt(Integer::parseInt).toArray()); }
        catch (NumberFormatException e) { return null; }
    }
    public void tick(MinecraftServer server) {
        var online = server.getPlayerList().getPlayers();
        sent.keySet().retainAll(online.stream().map(p -> p.connection).toList());
        if (online.isEmpty()) return;
        var storage = server.getCommandStorage();
        var db = storage.get(DB);
        var profiles = db.getCompoundOrEmpty("players");
        boolean dirty = false;
        List<ServerPlayer> viewers = new ArrayList<>();
        Objective objective = new Objective(server.getScoreboard(), OBJECTIVE, ObjectiveCriteria.DUMMY,
            Component.literal("起床战争前十 · 评分 / 上局"), ObjectiveCriteria.RenderType.INTEGER, false, BlankFormat.INSTANCE);
        var board = server.getScoreboard();
        var state = board.getObjective("state");
        var phase = state == null ? null : board.getPlayerScoreInfo(ScoreHolder.forNameOnly("bw.state"), state);
        // The map treats an unset bw.state like an idle room; -3 is its pre-game countdown.
        boolean waiting = phase == null || phase.value() == 0 || phase.value() == -3;
        for (var p : online) {
            String key = key(p.getUUID());
            var profile = profiles.getCompoundOrEmpty(key);
            boolean viewing = waiting && p.getTeam() != null && "bw.wait".equals(p.getTeam().getName());
            if (viewing) viewers.add(p);
            else {
                View old = sent.remove(p.connection);
                if (old != null) {
                    restore(p, old.slot());
                    p.connection.send(new ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_REMOVE));
                }
            }
            if (profile.getBooleanOr("pendingNotice", false)) {
                Component message = Component.literal("起床战争结算　当前评分 " + points(profile.getIntOr("milli", 200000))
                    + "　本局 " + signed(profile.getIntOr("lastDelta", 0)));
                p.sendSystemMessage(message);
                p.sendOverlayMessage(message);
                profile.remove("pendingNotice");
                dirty = true;
            }
            if (!profile.isEmpty() && !p.getGameProfile().name().equals(profile.getStringOr("name",""))) {
                profile.putString("name", p.getGameProfile().name());
                dirty = true;
            }
        }
        if (dirty) storage.set(DB, db);
        if (viewers.isEmpty()) return;
        Map<UUID,Row> rows = new HashMap<>();
        for (String key : profiles.keySet()) {
            UUID id = decode(key);
            if (id == null) continue;
            CompoundTag profile = profiles.getCompoundOrEmpty(key);
            var live = server.getPlayerList().getPlayer(id);
            String name = live == null ? profile.getStringOr("name","") : live.getGameProfile().name();
            if (name.isEmpty()) name = server.services().nameToIdCache().get(id).map(u -> u.name())
                .orElse(id.toString().substring(0,8) + "…");
            int rating = profile.getIntOr("milli",(profiles.getIntOr(key,1000)-800)*1000);
            rows.put(id, new Row(id,name,rating,profile.contains("lastDelta") ? profile.getIntOr("lastDelta",0) : null));
        }
        int newcomerRating = ContributionRating.median(profiles);
        for (var p : viewers) rows.putIfAbsent(p.getUUID(),new Row(p.getUUID(),p.getGameProfile().name(),newcomerRating,null));
        List<Row> top = rows.values().stream().sorted(Comparator.comparingInt(Row::rating).reversed()
            .thenComparing(Row::name).thenComparing(Row::id)).limit(10).toList();
        for (var p : viewers) {
            DisplaySlot slot = slotFor(p);
            View previous = sent.put(p.connection, new View(top, slot));
            List<Row> oldRows = previous == null ? List.of() : previous.rows();
            if (previous == null) {
                p.connection.send(new ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_ADD));
            } else if (previous.slot() != slot) {
                restore(p, previous.slot());
            }
            for (int i = 0; i < top.size(); i++) {
                Row row = top.get(i);
                if (i < oldRows.size() && row.equals(oldRows.get(i))) continue;
                int rank = i + 1;
                p.connection.send(new ClientboundSetScorePacket("rank"+rank, OBJECTIVE, 11-rank,
                    Optional.of(Component.literal(rank+". "+row.line())), Optional.empty()));
            }
            for (int i = top.size(); i < oldRows.size(); i++)
                p.connection.send(new ClientboundResetScorePacket("rank"+(i+1), OBJECTIVE));
            // Reassert the private slot if another minigame changed its global assignment.
            p.connection.send(new ClientboundSetDisplayObjectivePacket(slot, objective));
        }
    }
}
