package bedwars.runtime;

import bedwars.stats.MatchRules;
import bedwars.stats.RankingBoard;
import com.mojang.logging.LogUtils;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.network.protocol.game.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.*;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public final class Game {
    public static final String VERSION = net.fabricmc.loader.api.FabricLoader.getInstance()
            .getModContainer("bedwars_server").orElseThrow().getMetadata().getVersion().getFriendlyString();
    static final String[] COLORS={"red","blue","yellow","green","orange","black","white","pink"};
    static final String[] LABEL={"§c红","§9蓝","§e黄","§a绿","§6橙","§0黑","§f白","§d粉"};
    static final String BW="minecraft:bedwars/";
    final MinecraftServer server;
    final ServerLevel level;
    private final Scoreboard board;
    private final Map<String,ScoreHolder> holders=new HashMap<>();
    private final RankingBoard ranking=new RankingBoard();
    private final Set<Object> online=Collections.newSetFromMap(new WeakHashMap<>());
    final Arena arena;
    private final Archive archive;
    final Battle battle;
    final Rounds rounds;
    private int stage;
    private final ServerPlayer.RespawnConfig lobbyRespawn, matchRespawn;
    private final Timing timing=new Timing();
    private int elapsed;
    private boolean waiting;
    private int eventDepth;
    boolean internalEvent() { return eventDepth>0; }
    private String building;
    private boolean initialized;
    private static final Identifier MAPS=Identifier.parse("bedwars:maps");

    public Game(MinecraftServer server) {
        this.server=server;
        level=server.overworld();
        board=server.getScoreboard();
        arena=new Arena(level);
        archive=new Archive(server);
        lobbyRespawn=new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(level.dimension(),new BlockPos(-302,125,1710),0,0),true);
        matchRespawn=new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(level.dimension(),new BlockPos(-302,154,1710),0,0),true);
        battle=new Battle(this);
        rounds=new Rounds(this);
    }

    private ScoreHolder holder(String name) { return holders.computeIfAbsent(name,ScoreHolder::forNameOnly); }
    int score(String name,String key) { return score(holder(name),key); }
    int score(ScoreHolder p,String key) {
        var obj=board.getObjective(key);
        var raw=obj==null ? null : board.getPlayerScoreInfo(p,obj);
        return raw==null ? 0 : raw.value();
    }
    void set(String name,String key,int value) { set(holder(name),key,value); }
    void set(ScoreHolder p,String key,int value) {
        board.getOrCreatePlayerScore(p,Objects.requireNonNull(board.getObjective(key),key)).set(value);
    }
    void clear(ScoreHolder p,String key) {
        var obj=board.getObjective(key);
        if(obj!=null && board.getPlayerScoreInfo(p,obj)!=null) board.resetSinglePlayerScore(p,obj);
    }
    void run(String id,Entity entity) {
        var source=server.getFunctions().getGameLoopSender().withLevel(level);
        if(entity!=null) source=source.withEntity(entity).withPosition(entity.position()).withRotation(entity.getRotationVector());
        execute(id,source);
    }
    void at(String id,Vec3 pos) { execute(id,server.getFunctions().getGameLoopSender().withLevel(level).withPosition(pos)); }
    private void execute(String id,CommandSourceStack source) {
        var functions=server.getFunctions();
        eventDepth++;
        try {
            functions.execute(functions.get(Identifier.parse(id)).orElseThrow(()->new IllegalStateException("Missing event "+id)),source);
        } finally {eventDepth--;}
    }
    void event(String id,Entity e) { run(BW+id,e); }
    void event(String id) { event(id,null); }
    private void team(String name,String label) {
        var team=board.getPlayerTeam(name);
        if(team==null) team=board.addPlayerTeam(name);
        team.setAllowFriendlyFire(false);
        team.setCollisionRule(Team.CollisionRule.NEVER);
        team.setDeathMessageVisibility(Team.Visibility.NEVER);
        team.setColor(Optional.of(TeamColor.WHITE));
        team.setPlayerPrefix(Component.literal("🛏 "+label+"§8 | §r"));
    }
    private void bootstrap() {
        if(!(level.getChunkSource().getGenerator() instanceof net.minecraft.world.level.levelgen.FlatLevelSource flat)
                || flat.settings().getLayers().stream().anyMatch(s -> s!=null && !s.isAir()))
            throw new IllegalStateException("Bed Wars needs a dedicated void flat world. See README.");
        for(int i=0;i<8;i++) team("bw."+COLORS[i],LABEL[i]);
        team("bw.wait","§b等待");
        run("bwr:bootstrap",null);
        // These two display slots used to live in the original world's scoreboard.dat.
        var health=board.getObjective("health");
        if(health==null) health=board.addObjective("health",ObjectiveCriteria.HEALTH,
                Component.literal("§c❤"),ObjectiveCriteria.RenderType.HEARTS,false,null);
        board.setDisplayObjective(DisplaySlot.BELOW_NAME,health);
        board.setDisplayObjective(DisplaySlot.LIST,health);
        // The Bed Wars sidebar scores order its rows. Only the row text is visible.
        var info=Objects.requireNonNull(board.getObjective("bw.info"));
        if(!(info.numberFormat() instanceof BlankFormat)) info.setNumberFormat(BlankFormat.INSTANCE);
        int last=score("#round","br.calc");
        var matches=server.getCommandStorage().get(Identifier.parse("bwr:history")).getListOrEmpty("matches");
        for(int i=0;i<matches.size();i++) last=Math.max(last,matches.getCompoundOrEmpty(i).getIntOr("id",i+1));
        var live=server.getCommandStorage().get(bedwars.stats.MatchStats.LIVE);
        // Both the rules and the Java runtime ship in this server mod.
        live.putString("packVersion", VERSION);
        server.getCommandStorage().set(bedwars.stats.MatchStats.LIVE,live);
        var interrupted=live.getCompoundOrEmpty("match");
        int pending=interrupted.getIntOr("id",0);
        if(pending>0 && "playing".equals(interrupted.getStringOr("status","")) &&
                (matches.isEmpty() || matches.getCompoundOrEmpty(matches.size()-1).getIntOr("id",0)<pending)) {
            interrupted.putString("status","aborted");
            interrupted.putString("reason","server_restart");
            interrupted.putInt("ticks",score("#clock","br.calc"));
            matches.add(interrupted.copy());
            server.getCommandStorage().set(bedwars.stats.MatchStats.LIVE,live);
            var history=server.getCommandStorage().get(Identifier.parse("bwr:history"));
            history.put("matches",matches);
            server.getCommandStorage().set(Identifier.parse("bwr:history"),history);
            last=Math.max(last,pending);
        }
        set("#round","br.calc",last);
        var list=server.getCommandStorage().get(MAPS).getListOrEmpty("list");
        if(list.size()!=17) throw new IllegalStateException("Expected 17 arenas, got "+list.size());
        arena.waiting();
        for(int i=0;i<list.size();i++) arena.prepare(list.getCompoundOrEmpty(i).getStringOr("id",""));
        run("bwr:waiting",null);
        Lobby.setup(this);
        initialized=true;
        LogUtils.getLogger().info("[BedWars] {} ready, {} arenas, {} archived games, next id {}",VERSION,list.size(),matches.size(),last+1);
    }
    private void join(ServerPlayer p,int state) {
        rounds.identity(p);
        p.addTag("bw.player");
        if(state>=1 && state<=5 && p.entityTags().contains("bw.play") && score(p,"br.round")==score("#round","br.calc")
                && p.getTeam()!=null && !p.getTeam().getName().equals("bw.wait")) {
            // A disconnect during the death tick can leave a death pending. Settle
            // it before rejoin sets the new respawn timer and clears inventory.
            if(score(p,"die")>0) event("during/player/loot",p);
            if(p.entityTags().contains("bw.play")) event("during/player/rejoin",p);
            else event("during/player/died",p);
        } else {
            p.setGameMode(GameType.ADVENTURE);
            p.removeTag("bw.fhing");
            p.removeTag("bw.scrolling");
            event("message/join",p);
            if(state>0 || state==-1) p.setGameMode(GameType.SPECTATOR);
        }
        p.sendSystemMessage(Component.literal("§6起床战争 §f/bw start §7开始游戏，§f/bw spec §7切换旁观。"));
    }
    public static void spectate(ServerPlayer p) {
        if(p.entityTags().contains("GLOBAL.SPEC")) {
            p.removeTag("GLOBAL.SPEC");
            p.setGameMode(GameType.ADVENTURE);
            p.sendSystemMessage(Component.literal("§a你将参加下一局。"));
        } else {
            p.addTag("GLOBAL.SPEC");
            var team= p.level().getScoreboard().getObjective("bw.team");
            if(team!=null) p.level().getScoreboard().resetSinglePlayerScore(p,team);
            p.sendSystemMessage(Component.literal("§b下一局将旁观。再次右键或使用 /bw spec 恢复参赛。"));
        }
    }
    private void player(ServerPlayer p,int state) {
        if(online.add(p.connection)) join(p,state);
        boolean playing=state>=1 && state<=5;
        FeatherFlight.tick(p,playing);
        var spawn=playing ? matchRespawn : lobbyRespawn;
        if(!spawn.equals(p.getRespawnConfig())) p.setRespawnPosition(spawn,false);
        if(!playing) {
            // A lobby death must not award loot or count as the first death of the next round.
            if(score(p,"die")>0) clear(p,"die");
            if(score(p,"bw.kill")>0) clear(p,"bw.kill");
            if(!p.isAlive()) return;
        }
        if(state==0 && p.isSpectator()) p.setGameMode(GameType.ADVENTURE);
        if(elapsed%20==8) p.addEffect(new MobEffectInstance(MobEffects.SATURATION,20,25,false,false));
        if(elapsed%80==0 && !p.entityTags().contains("no_health"))
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,40,1,false,false));
        if(state==0) {
            var spec=board.getOrCreatePlayerScore(p,board.getObjective("spec"));
            if(spec.get()!=0) { spectate(p);spec.set(0); }
            spec.unlock();
            Lobby.tick(this,p);
            if(p.getY()<120 || p.getY()>=150 || p.distanceToSqr(-302,125,1710)>40*40) {
                p.teleportTo(-302.5,125,1710.5);
            }
        }
        if(state<1 && elapsed%20==0 && score("bw.custom_team","board")!=1) {
            int choice=score(p,"bw.team");
            if(choice>0 && choice<=8) p.sendSystemMessage(Component.literal("§b§l您选择的队伍："+LABEL[choice-1]+"队"),true);
        }
        if(playing) {
            // map_main used @s[y=-70,dy=-100]. Match the vanilla box intersection,
            // then use the same kill path before this tick's death / loot processing.
            var box=p.getBoundingBox();
            if(box.minY < -69 && box.maxY > -170 && p.isAlive()) {
                if(p.isSpectator()) p.teleportTo(p.getX(),-64,p.getZ());
                else if(p.gameMode()==GameType.ADVENTURE) p.kill(level);
            }
        }
    }
    private int participants() {
        int n=0;
        for(var p:level.players()) if(!p.entityTags().contains("GLOBAL.SPEC")) n++;
        return n;
    }
    private void rebuild() {
        if(participants()<2) { building=null; event("after/overreset");return; }
        if(building==null) {
            building=server.getCommandStorage().get(MAPS).getCompoundOrEmpty("current").getStringOr("id","");
            arena.begin(building);
            stage=0;
            battle.reset();
            LogUtils.getLogger().info("[BedWars] Loading {}",building);
        }
        if(stage==0 && !arena.step()) {
            if(elapsed%10==0) for(var p:level.players())
                p.sendSystemMessage(Component.literal("§e正在准备地图  §f"+arena.progress()+"%"),true);
            return;
        }
        switch(stage++) {
            case 0 -> { battle.clearArena();return; }
            case 1 -> {
                if(building.equals("dappled_forest")) run("bwr:forest/build",null);
                else event("resets/points/build");
                return;
            }
            case 2 -> { run("bwr:prepare_teams",null);return; }
            default -> event("resets/resetover");
        }
        arena.terrain.seal();
        LogUtils.getLogger().info("[BedWars] {} started, {} players, mode {}",building,score("#size","br.calc"),score("bw.mode","state"));
        building=null;
        timing.reset();
    }
    public void tick() {
        if(!initialized) bootstrap();
        elapsed++;
        int phase=score("bw.state","state");
        if(phase!=0 && waiting) for(var p:level.players()) Lobby.leave(this,p);
        waiting=phase==0;
        if(!level.players().isEmpty()) arena.warmup();
        else if(phase==0 && elapsed%200==0) arena.release();
        for(var p:level.players()) player(p,phase);
        if(phase==-1) {rebuild();return;}
        building=null;
        if(phase==-3 || phase==-2) {
            if(elapsed%20==16) event("wait_start");
        } else if(phase>0 && phase<=5) {
            if(score("#active","br.calc")==1) set("#clock","br.calc",score("#clock","br.calc")+1);
            battle.tick(elapsed%20==16);
        }
    }
    public void endTick(long start) {
        if(!initialized) return;
        MatchRules.tick(server);
        if(server.getTickCount()%20==0) {
            ranking.tick(server);
            archive.poll();
        }
        if(score("bw.state","state")==1) timing.record(System.nanoTime()-start,level.players().size());
    }
    public void close() {
        if(initialized) {
            if(waiting) for(var p:level.players()) Lobby.leave(this,p);
            arena.release();
            archive.close();
        }
    }
}
