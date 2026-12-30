package bedwars.stats;

import bedwars.runtime.Lobby;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class TeamCommands {
    private TeamCommands() {}

    public static int brake(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer p) || p.isSpectator()
            || !p.entityTags().contains("bw.player")) return 0;
        p.setDeltaMovement(0.0,p.getDeltaMovement().y,0.0);
        p.connection.send(new ClientboundSetEntityMotionPacket(p));
        return 1;
    }

    public static int balance(CommandSourceStack source, int teams) {
        var server=source.getServer();
        var players=server.getPlayerList().getPlayers().stream()
            .filter(p->p.entityTags().contains("br.pool") && !p.entityTags().contains("GLOBAL.SPEC")).toList();
        int n=players.size();
        if (n==0) return 0;
        var scores=server.getScoreboard();
        var rating=scores.getObjective("br.milli");
        var best=scores.getObjective("br.best");
        if (rating==null || best==null) return 0;
        var index=new HashMap<UUID,Integer>();
        int[] points=new int[n],streak=new int[n],previous=new int[n];
        int[][] weights=new int[n][];
        for (int i=0;i<n;i++) {
            var p=players.get(i);
            var score=scores.getPlayerScoreInfo(p,rating);
            if (score==null) return 0;
            points[i]=score.value();
            weights[i]=Lobby.weights(p);
            index.put(p.getUUID(),i);
        }
        var storage=server.getCommandStorage();
        var history=storage.get(Identifier.parse("bwr:history")).getListOrEmpty("matches");
        readHistory(history,index,streak,previous);
        var plan=TeamBalance.solve(points,streak,previous,weights,teams,ThreadLocalRandom.current());
        var out=new CompoundTag();
        out.putDouble("minimumGap",plan.minimum());
        out.putDouble("gaussianOffset",plan.drawn());
        out.putDouble("chosenGap",plan.actual());
        out.putDouble("totalGap",plan.gaps()[0]);
        out.putDouble("resourceGap",plan.gaps()[1]);
        out.putDouble("combatGap",plan.gaps()[2]);
        out.putDouble("bedGap",plan.gaps()[3]);
        out.putDouble("defenseGap",plan.gaps()[4]);
        out.putInt("repeatPairs",plan.repeats());
        out.putBoolean("exact",plan.exact());
        out.putBoolean("sampledAll",plan.sampledAll());
        var roster=new ListTag();
        for (int i=0;i<n;i++) {
            var p=players.get(i);
            scores.getOrCreatePlayerScore(p,best).set(plan.team()[i]);
            var row=new CompoundTag();
            row.putString("name",p.getScoreboardName());
            row.putInt("streakCapped",streak[i]);
            row.putInt("ratingMilli",points[i]);
            row.putLong("powerMilli",TeamBalance.power(points[i],streak[i]));
            row.putIntArray("roleWeights",weights[i].clone());
            long[] split=TeamBalance.split(points[i],streak[i],weights[i]);
            row.putLong("resourceMilli",split[0]);
            row.putLong("combatMilli",split[1]);
            row.putLong("bedMilli",split[2]);
            row.putLong("defenseMilli",split[3]);
            row.putInt("team",plan.team()[i]);
            row.putInt("minimumTeam",plan.baseline()[i]);
            roster.add(row);
        }
        out.put("players",roster);
        storage.set(Identifier.parse("bwr:balance"),out);
        return n;
    }

    static void readHistory(ListTag history, Map<UUID,Integer> index, int[] streak, int[] previous) {
        // 旧版没有 ranked 字段，视作计分对局。跳过娱乐局时保留上次计分队友和连胜记录。
        // For streaks skip absences, spectators and aborted matches; six saturates.
        boolean latest=true;
        int n=streak.length, remaining=n;
        boolean[] done=new boolean[n];
        for (int i=history.size()-1;i>=0 && remaining>0;i--) {
            var m=history.getCompoundOrEmpty(i);
            if (!m.getBooleanOr("ranked",true) || !"finished".equals(m.getStringOr("status",""))) continue;
            int winner=m.getIntOr("winner",0);
            var rows=m.getListOrEmpty("players");
            for (int j=0;j<rows.size();j++) {
                var row=rows.getCompoundOrEmpty(j);
                if (!(row.get("uuid") instanceof IntArrayTag tag) || tag.size()!=4) continue;
                Integer id=index.get(UUIDUtil.uuidFromIntArray(tag.getAsIntArray()));
                int team=row.getIntOr("team",0);
                if (id==null || done[id] || team<1 || team>8) continue;
                if (latest) previous[id]=team;
                int sign=winner==0?0:(winner==team?1:-1);
                if (sign==0 || streak[id]*sign<0) {
                    done[id]=true; remaining--;
                } else {
                    streak[id]=TeamBalance.next(streak[id],sign);
                    if (Math.abs(streak[id])==6) {done[id]=true; remaining--;}
                }
            }
            latest=false;
        }
    }
}
