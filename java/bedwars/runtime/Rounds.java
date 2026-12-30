package bedwars.runtime;

import bedwars.stats.ContributionRating;
import bedwars.stats.MatchStats;
import java.util.*;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.CommandStorage;

/** V15 的 schema 2 和 ratingVersion 7。只追加本局，不复制或重算历史列表。 */
public final class Rounds {
    public interface Access { Game bedwars$game(); }
    private static final Identifier DB=Identifier.parse("bwr:db"), HISTORY=Identifier.parse("bwr:history");
    private static final String[] ZERO={"br.lootD","br.lootE","br.lootX","br.grantedD","br.grantedE","br.beds","br.kills","br.deaths"};
    private static final String[] FIELDS={"bedScoreMilli","beds","kills","deaths","killLootDiamonds","killLootEmeralds",
            "killLootXp","killGrantDiamonds","killGrantEmeralds","naturalDiamonds","naturalEmeralds"};
    private final CommandStorage storage;
    private final Game g;
    Rounds(Game g){this.g=g;storage=g.server.getCommandStorage();}
    public static Rounds of(MinecraftServer server){return ((Access)server).bedwars$game().rounds;}
    public Game game() { return g; }
    public int identity(ServerPlayer p) {
        var profiles=storage.get(DB).getCompoundOrEmpty("players");
        int[] id=UUIDUtil.uuidToIntArray(p.getUUID());
        String key=id[0]+"_"+id[1]+"_"+id[2]+"_"+id[3];
        int milli=profiles.contains(key) ? profiles.getCompoundOrEmpty(key).getIntOr("milli",(profiles.getIntOr(key,1000)-800)*1000)
                : ContributionRating.median(profiles);
        g.set(p,"br.milli",milli);
        g.set(p,"br.rating",Math.floorDiv(milli,1000));
        return milli;
    }
    private CompoundTag row(ServerPlayer p,int team,int slot,int round) {
        int milli=identity(p);
        g.set(p,"br.team",team);g.set(p,"br.round",round);g.set(p,"br.slot",slot);
        for(String key:ZERO) g.set(p,key,0);
        var row=new CompoundTag();
        var key=new CompoundTag();
        int[] uuid=UUIDUtil.uuidToIntArray(p.getUUID());
        for(int i=0;i<4;i++) key.putInt("abcd".substring(i,i+1),uuid[i]);
        row.put("key",key);
        row.putIntArray("uuid",uuid);
        row.putInt("team",team);
        row.putInt("beforeMilli",milli);
        row.putDouble("before",milli/1000.0);
        row.putIntArray("roleWeights",Lobby.weights(p));
        for(String field:FIELDS) row.putInt(field,0);
        row.putDouble("damageBeforeArmor",0);
        return row;
    }
    public int start() {
        if(g.score("#active","br.calc")==1) finish(-1);
        int id=g.score("#round","br.calc")+1;
        var match=new CompoundTag();
        match.putInt("id",id);
        match.putInt("schema",2);
        match.putInt("ratingVersion",7);
        match.putInt("bedUnitMilli",750);
        boolean ranked=g.score("#unranked","br.calc")!=1;
        match.putBoolean("ranked",ranked);
        g.server.getPlayerList().broadcastSystemMessage(net.minecraft.network.chat.Component.literal(
            ranked?"§a本局计分":"§e本局为练习局，评分和连胜连败均不变。"),false);
        match.putString("status","playing");
        match.putInt("mode",g.score("bw.mode","state"));
        match.putInt("map",g.score("bw.map","board"));
        match.putInt("custom",g.score("bw.custom_team","board"));
        match.putInt("teamSlots",g.score("bw.team.n","board"));
        match.putInt("delayedEmerald",g.score("#delay","br.calc"));
        match.putInt("winner",0);
        var map=storage.get(Identifier.parse("bedwars:maps")).getCompoundOrEmpty("current");
        match.putString("mapName",map.getStringOr("title",map.getStringOr("name","").replaceAll("§.","")));
        var roster=new ListTag();
        var teams=new CompoundTag();
        long[] power=new long[8];
        for(int i=0;i<8;i++) {
            int n=0;
            for(var p:g.level.players()) {
                if(!p.entityTags().contains("bw.play") || p.entityTags().contains("GLOBAL.SPEC")
                        || p.getTeam()==null || !p.getTeam().getName().equals("bw."+Game.COLORS[i])) continue;
                var row=row(p,i+1,roster.size(),id);
                power[i]+=row.getIntOr("beforeMilli",0);
                roster.add(row);
                n++;
            }
            if(n!=0) {
                var team=new CompoundTag();
                team.putInt("size",n);
                teams.put(Integer.toString(i+1),team);
            }
            g.set("#n"+(i+1),"br.calc",n);
            g.set("#end"+(i+1),"br.calc",Integer.MAX_VALUE);
        }
        if(roster.isEmpty()) throw new IllegalStateException("Empty roster");
        int typical=roster.size()/teams.size();
        for(int i=0;i<8;i++) g.set("#power"+(i+1),"br.calc",Math.toIntExact(power[i]/typical/1000));
        g.set("#size","br.calc",roster.size());g.set("#teams","br.calc",teams.size());
        g.set("#typical","br.calc",typical);g.set("#round","br.calc",id);
        g.set("#clock","br.calc",0);g.set("#active","br.calc",1);
        match.put("players",roster);match.put("teams",teams);
        var live=storage.get(MatchStats.LIVE);
        live.put("match",match);
        storage.set(MatchStats.LIVE,live);
        return roster.size();
    }
    public int finish(int winner) {
        if(g.score("#active","br.calc")!=1) return 0;
        g.set("#zone","br.calc",0);
        g.battle.observe();
        var live=storage.get(MatchStats.LIVE);
        var match=live.getCompoundOrEmpty("match");
        match.putInt("ticks",g.score("#clock","br.calc"));
        boolean ranked=match.getBooleanOr("ranked",true);
        if(winner>=0) {
            var teams=match.getCompoundOrEmpty("teams");
            for(String k:teams.keySet()) {
                int end=g.score("#end"+k,"br.calc");
                if(end!=Integer.MAX_VALUE) teams.getCompoundOrEmpty(k).putInt("eliminated",end);
            }
            match.putInt("winner",winner);
        }
        if(winner>=0 && ranked) {
            match.putString("status","settling");
            storage.set(MatchStats.LIVE,live);
            if(ContributionRating.settle(storage)==0) throw new IllegalStateException("Cannot settle Bed Wars round");
            live=storage.get(MatchStats.LIVE);
            match=live.getCompoundOrEmpty("match");
            for(var p:g.level.players()) if(g.score(p,"br.round")==g.score("#round","br.calc")) identity(p);
        }
        if(winner<0 || !ranked) {
            var entries=match.getListOrEmpty("players");
            for(int i=0;i<entries.size();i++) {
                var row=entries.getCompoundOrEmpty(i);
                int before=row.getIntOr("beforeMilli",0);
                row.putInt("afterMilli",before);
                row.putDouble("after",before/1000.0);
                row.putInt("deltaMilli",0);
            }
        }
        match.putString("status",winner<0?"aborted":"finished");
        storage.set(MatchStats.LIVE,live);
        var history=storage.get(HISTORY);
        var matches=history.getListOrEmpty("matches");
        matches.add(match.copy());
        history.put("matches",matches);
        storage.set(HISTORY,history);
        g.set("#active","br.calc",0);
        return 1;
    }
}
