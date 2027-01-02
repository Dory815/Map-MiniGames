package bedwars.stats;

import java.util.*;
import net.minecraft.core.BlockPos;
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
    private static final Map<ServerLevel,Optional<FinalZone.Target>> targets = new WeakHashMap<>();

    public static double side(int initial, int ticks) {
        return FinalZone.side(initial,ticks);
    }

    private static String status(FinalZone.Box box,FinalZone.Target target,int elapsed,int last) {
        int width=(int)Math.ceil(box.side());
        String phase;
        if (elapsed >= last+FinalZone.LAST) phase="§6最终安全区";
        else if (elapsed >= last) phase="§6终圈收缩 "+((last+FinalZone.LAST-elapsed+19)/20)+"s";
        else if (elapsed>=FinalZone.PERIOD && elapsed%FinalZone.PERIOD<FinalZone.NORMAL) phase="§6正在缩圈";
        else phase="§e"+((FinalZone.PERIOD-elapsed%FinalZone.PERIOD+19)/20)+" 秒后缩圈";
        String size=" §f"+width+"×"+width;
        String center=" §7中心 "+(int)Math.floor(box.x())+", "+(int)Math.floor(box.z());
        if (box.vertical()) {
            size+="×"+(int)Math.ceil(box.top()-box.bottom());
            center+=" §6Y "+(int)Math.ceil(box.bottom())+"§7~§b"+((int)Math.ceil(box.top())-1);
        }
        if (target!=null && elapsed<last+FinalZone.LAST) {
            center+=" §e终点 "+(int)Math.floor(target.x())+" "+target.floor()+" "+(int)Math.floor(target.z());
        }
        return phase+size+center;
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
        if (elapsed<=0) {
            targets.remove(level);
            return;
        }
        var board=level.getScoreboard();
        var clock=board.getOrCreatePlayerScore(ScoreHolder.forNameOnly("#zone"),board.getObjective("br.calc"));
        int event=score(level,"state","bw.event");
        if (!active || event<7 || event>8 || score(level,"state","bw.mode")==7) {
            clock.set(0);
            targets.remove(level);
            return;
        }
        clock.set(elapsed+1);
        if (elapsed%5!=0) return;
        int initial=score(level,"br.calc","#zoneSize");
        if (initial<FinalZone.WIDTH) return;
        int last=FinalZone.start(initial);
        // Select once, 30 seconds before the last move. Event 7 -> 8 must not
        // reroll the centre, even when that switch coincides with the last move.
        FinalZone.Target target=null;
        if (elapsed>=last-FinalZone.PERIOD) {
            target=targets.computeIfAbsent(level,l -> Optional.ofNullable(FinalZone.choose(l))).orElse(null);
        }
        var box=FinalZone.at(initial,elapsed,target);
        String label=elapsed%10==0 ? status(box,target,elapsed,last) : null;
        DamageSource damage=null;
        for (var p:level.players()) {
            boolean observer=ArenaRules.observer(p);
            if (!observer && !EndGuard.player(p)) continue;
            ZoneParticles.draw(p,box,elapsed,observer);
            if (observer) continue;
            boolean outside=box.outside(p.getX(),p.getY(),p.getZ());
            if (label!=null) {
                String warning=!outside ? "" : box.vertical() && p.getY()<box.bottom() ? "§c圈外！向上移动  "
                        : box.vertical() && p.getY()>=box.top() ? "§c圈外！向下移动  " : "§c圈外！向中心移动  ";
                p.sendSystemMessage(Component.literal(warning+label),true);
            }
            if (outside && elapsed%20==0) {
                if (damage==null) damage=new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ZONE));
                p.hurtServer(level,damage,2.0f);
            }
        }
    }
}
