package bedwars.stats;

import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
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
    private record Row(UUID id, String name, int rating, Integer delta) {}
    private record View(List<Row> rows, DisplaySlot slot, String packVersion) {}
    private static final Identifier LIVE = Identifier.parse("bwr:live");
    private static final String MOD_VERSION = bedwars.runtime.Game.VERSION;
    private static final ChatFormatting GOLD = ChatFormatting.GOLD;
    private static final ChatFormatting WHITE = ChatFormatting.WHITE;
    private static final ChatFormatting AQUA = ChatFormatting.AQUA;
    private static final ChatFormatting GREEN = ChatFormatting.GREEN;
    // Advances from the 26.3 default ASCII atlas, and full-width CJK from unifont.
    static int width(String s) {
        return s.codePoints().map(c -> switch (c) {
            case 'i', '.' -> 2;
            case 'l' -> 3;
            case 'I', 't', ' ' -> 4;
            case 'k', 'f' -> 5;
            default -> c >= 0x2e80 ? 9 : 6;
        }).sum();
    }
    // Every gap >=12 is representable with regular (4px) and bold (5px) spaces.
    static void pad(MutableComponent out, int pixels) {
        int bold = pixels % 4;
        int plain = (pixels - bold * 5) / 4;
        if (plain > 0) out.append(Component.literal(" ".repeat(plain)));
        if (bold > 0) out.append(Component.literal(" ".repeat(bold)).withStyle(ChatFormatting.BOLD));
    }
    private static Component line(String[] cells, int[] advances, boolean header) {
        var out = Component.empty();
        for (int i=0;i<cells.length;i++) {
            var color = header ? GOLD : (i==0 ? GREEN : i==1 ? WHITE : AQUA);
            out.append(Component.literal(cells[i]).withStyle(color));
            if (i<advances.length) pad(out,advances[i]-width(cells[i]));
        }
        return out;
    }
    private static List<Component> layout(List<Row> top, String packVersion) {
        List<String[]> cells = new ArrayList<>();
        cells.add(new String[]{"排名","玩家名称","GPA","上局增减","等级"});
        for (Row row: top) {
            int gpa = LobbyGpa.hundredths(row.rating());
            cells.add(new String[]{Integer.toString(cells.size()), row.name(), LobbyGpa.format(gpa),
                LobbyGpa.change(row.rating(),row.delta()), LobbyGpa.grade(gpa)});
        }
        int[] advances = new int[cells.getFirst().length - 1];
        for (var row: cells)
            for (int i=0;i<advances.length;i++) advances[i]=Math.max(advances[i],width(row[i])+12);
        List<Component> lines=new ArrayList<>();
        for (var row: cells) lines.add(line(row,advances,lines.isEmpty()));
        lines.add(Component.literal("规则版本  " + packVersion).withStyle(WHITE));
        var footer=Component.literal("模组版本").withStyle(WHITE);
        pad(footer,17);
        lines.add(footer.append(Component.literal(MOD_VERSION).withStyle(WHITE)));
        return lines;
    }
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
        return BigDecimal.valueOf(milli, 3).setScale(2,RoundingMode.HALF_UP).toPlainString();
    }
    private static String signed(int milli) { return (milli < 0 ? "-" : "+") + BigDecimal.valueOf(milli,3).abs().setScale(2,RoundingMode.HALF_UP).toPlainString(); }
    private static String key(UUID id) {
        int[] a = UUIDUtil.uuidToIntArray(id);
        return a[0]+"_"+a[1]+"_"+a[2]+"_"+a[3];
    }
    /** Private, read-only view. Uses the same settled profile and GPA curve as the lobby. */
    public static Component personalScore(ServerPlayer player) {
        var profiles=player.level().getServer().getCommandStorage().get(DB).getCompoundOrEmpty("players");
        String id=key(player.getUUID());
        var profile=profiles.getCompoundOrEmpty(id);
        int milli=profiles.contains(id) ? profile.getIntOr("milli",(profiles.getIntOr(id,1000)-800)*1000)
                : ContributionRating.median(profiles);
        Integer delta=profile.contains("lastDelta") ? profile.getIntOr("lastDelta",0) : null;
        int gpa=LobbyGpa.hundredths(milli);
        var color=delta==null || delta==0 ? ChatFormatting.GRAY : delta>0 ? GREEN : ChatFormatting.RED;
        return Component.literal("起床战争  ").withStyle(GOLD)
                .append(Component.literal("当前分数 ").withStyle(WHITE))
                .append(Component.literal(points(milli)).withStyle(AQUA))
                .append(Component.literal("  上局增减 ").withStyle(WHITE))
                .append(Component.literal(delta==null ? "—" : signed(delta)).withStyle(color))
                .append(Component.literal("  GPA ").withStyle(WHITE))
                .append(Component.literal(LobbyGpa.format(gpa)).withStyle(AQUA));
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
            Component.literal("========= 起床战争 =========").withStyle(ChatFormatting.RED), ObjectiveCriteria.RenderType.INTEGER, false, BlankFormat.INSTANCE);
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
        String packVersion=storage.get(LIVE).getStringOr("packVersion","未知");
        List<Component> lines=layout(top,packVersion);
        for (var p : viewers) {
            DisplaySlot slot = slotFor(p);
            View previous = sent.put(p.connection, new View(top, slot, packVersion));

            if (previous == null) {
                p.connection.send(new ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_ADD));
            } else if (previous.slot() != slot) {
                restore(p, previous.slot());
            }
            if (previous == null || !top.equals(previous.rows()) || !packVersion.equals(previous.packVersion())) {
                // One changed name can move every column. Resend the whole table on layout changes.
                for(int i=0;i<lines.size();i++)
                    p.connection.send(new ClientboundSetScorePacket("bwrow"+i, OBJECTIVE, 15-i,
                        Optional.of(lines.get(i)), Optional.empty()));
                if (previous != null) for(int i=lines.size();i<previous.rows().size()+3;i++)
                    p.connection.send(new ClientboundResetScorePacket("bwrow"+i, OBJECTIVE));
            }
            // Reassert the private slot if another minigame changed its global assignment.
            p.connection.send(new ClientboundSetDisplayObjectivePacket(slot, objective));
        }
    }
}
