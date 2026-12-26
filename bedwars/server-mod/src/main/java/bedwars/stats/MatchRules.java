package bedwars.stats;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.scores.ScoreHolder;

public final class MatchRules {
    private MatchRules() {}
    private static final Set<ServerPlayer> hints = Collections.newSetFromMap(new WeakHashMap<>());
    private static final ResourceKey<DamageType> ZONE = ResourceKey.create(Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath("bwr", "shrink"));
    private static int score(ServerLevel level, String objective, String name) {
        var board=level.getScoreboard();
        var obj=board.getObjective(objective);
        var s=obj==null ? null : board.getPlayerScoreInfo(ScoreHolder.forNameOnly(name),obj);
        return s==null ? 0 : s.value();
    }
    public static boolean mayMine(ServerPlayer p, BlockPos pos) {
        if (p.gameMode()!=GameType.ADVENTURE || !p.getMainHandItem().isEmpty() || !EndGuard.player(p)
                || p.getTeam()==null || !p.getTeam().getName().startsWith("bw.")
                || p.getTeam().getName().equals("bw.wait") || !EndGuard.active(p.level())
                || score(p.level(),"state","bw.mode")==7 || !p.isWithinBlockInteractionRange(pos,1.0)
                || !(p.level().getBlockState(pos).getBlock() instanceof BedBlock bed)) return false;
        String team=bed.getColor().getName();
        if (team.equals("lime")) team="green";
        return !p.getTeam().getName().equals("bw."+team);
    }
    // Adventure clients suppress START_DESTROY_BLOCK for an empty hand. Only change
    // local prediction near a target. The server keeps enforcing Adventure rules.
    private static void predict(ServerPlayer p, boolean playing) {
        boolean enabled=playing && p.gameMode()==GameType.ADVENTURE && p.getMainHandItem().isEmpty()
            && !p.level().getEntitiesOfClass(Marker.class,p.getBoundingBox().inflate(6),
                marker -> marker.entityTags().contains("bw.bed.beds") && mayMine(p,marker.blockPosition())).isEmpty();
        if (enabled ? hints.add(p) : hints.remove(p)) {
            GameType type=enabled ? GameType.SURVIVAL : p.gameMode();
            p.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.CHANGE_GAME_MODE,type.getId()));
        }
    }
    public static double side(int initial, int ticks) {
        int step=ticks/600;
        if (step==0) return initial;
        // Clamp both endpoints before interpolation. Even the short last
        // reduction (e.g. 21.1 to 20 on Ancient City) takes the full ten seconds.
        double from=Math.max(20.0,initial*(11.0-step)/10.0);
        double to=Math.max(20.0,initial*(10.0-step)/10.0);
        return from+(to-from)*Math.min(1.0,(ticks%600)/200.0);
    }
    private static void wall(ServerPlayer p,boolean alongX,double fixed,double center,double half) {
        double distance=Math.abs((alongX ? p.getZ() : p.getX())-fixed);
        if (distance>32) return;
        double closest=Math.clamp(alongX ? p.getX() : p.getZ(),center-half,center+half);
        for (int i=-12;i<=12;i+=2) {
            double v=closest+i;
            if (Math.abs(v-center)>half) continue;
            p.level().sendParticles(p,ParticleTypes.END_ROD,true,true,alongX?v:fixed,p.getY()+1.4,
                    alongX?fixed:v,3,alongX?0.55:0.02,1.5,alongX?0.02:0.55,0.0);
        }
    }
    public static void tick(MinecraftServer server) {
        if (!server.tickRateManager().runsNormally()) return;
        var level=server.overworld();
        boolean active=EndGuard.active(level);
        ArenaRules.refresh(level);
        for (ServerPlayer p:server.getPlayerList().getPlayers()) {
            predict(p,active && p.level()==level && EndGuard.player(p));
        }
        int elapsed=score(level,"br.calc","#zone");
        if (elapsed<=0) return;
        var board=level.getScoreboard();
        var clock=board.getOrCreatePlayerScore(ScoreHolder.forNameOnly("#zone"),board.getObjective("br.calc"));
        int event=score(level,"state","bw.event");
        if (!active || event<7 || event>8 || score(level,"state","bw.mode")==7) {
            clock.set(0);
            return;
        }
        clock.set(elapsed+1);
        if (elapsed%5!=0) return;
        int initial=score(level,"br.calc","#zoneSize");
        if (initial<20) return;
        double size=side(initial,elapsed);
        double half=size/2;
        // Standard maps all share the same central block. Boundaries are visual
        // only, so there is no server collision or damage to other minigames.
        double cx=-303.5,cz=1710.5;
        String phase=size<=20 ? "§6最终安全区" : elapsed>=600 && elapsed%600<200
                ? "§6正在缩圈" : "§e"+((600-elapsed%600+19)/20)+" 秒后缩圈";
        for (var p:level.players()) {
            if (ArenaRules.observer(p)) {
                if(elapsed%10==0) ArenaRules.outline(p,cx,cz,half);
                continue;
            }
            if (!EndGuard.player(p)) continue;
            boolean outside=p.getX()<cx-half || p.getX()>=cx+half || p.getZ()<cz-half || p.getZ()>=cz+half;
            wall(p,true,cz-half,cx,half);
            wall(p,true,cz+half,cx,half);
            wall(p,false,cx-half,cz,half);
            wall(p,false,cx+half,cz,half);
            if (elapsed%10==0) {
                int width=(int)Math.ceil(size);
                p.sendSystemMessage(Component.literal((outside?"§c圈外！向中心移动  ":"")+phase+
                    " §f"+width+"×"+width+" §7中心 -304, 1710"),true);
            }
            if (outside && elapsed%20==0) {
                var damage=new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ZONE));
                p.hurtServer(level,damage,2.0f);
            }
        }
    }
}
