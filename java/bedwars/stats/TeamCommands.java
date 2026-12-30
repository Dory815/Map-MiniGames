package bedwars.stats;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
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
        for (int i=0;i<n;i++) {
            var p=players.get(i);
            var score=scores.getPlayerScoreInfo(p,rating);
            if (score==null) return 0;
            points[i]=score.value();
            index.put(p.getUUID(),i);
        }
        var storage=server.getCommandStorage();
        var history=storage.get(Identifier.parse("bwr:history")).getListOrEmpty("matches");
        // Only the most recent finished match contributes teammate pairs.
        // For streaks skip absences, spectators and aborted matches; six saturates.
        boolean latest=true;
        int remaining=n;
        boolean[] done=new boolean[n];
        for (int i=history.size()-1;i>=0 && remaining>0;i--) {
            var m=history.getCompoundOrEmpty(i);
            if (!"finished".equals(m.getStringOr("status",""))) continue;
            int winner=m.getIntOr("winner",0);
            var rows=m.getListOrEmpty("players");
            for (int j=0;j<rows.size();j++) {
                var row=rows.getCompoundOrEmpty(j);
                Integer id=row.read("uuid",UUIDUtil.CODEC).map(index::get).orElse(null);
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
        var plan=TeamBalance.solve(points,streak,previous,teams,ThreadLocalRandom.current());
        var out=new CompoundTag();
        out.putDouble("minimumGap",plan.minimum());
        out.putDouble("gaussianOffset",plan.drawn());
        out.putDouble("chosenGap",plan.actual());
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
            row.putInt("team",plan.team()[i]);
            row.putInt("minimumTeam",plan.baseline()[i]);
            roster.add(row);
        }
        out.put("players",roster);
        storage.set(Identifier.parse("bwr:balance"),out);
        return n;
    }
}
