package bedwars.stats;

import java.util.*;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.ScoreHolder;

public final class EndGuard {
    public static final String GUARD="bwr.end.guard", SHOT="bwr.end.shot";
    private static final int RANGE=40;
    public static boolean active(ServerLevel level) {
        var board=level.getScoreboard();
        var objective=board.getObjective("state");
        var phase=objective==null ? null : board.getPlayerScoreInfo(ScoreHolder.forNameOnly("bw.state"),objective);
        return phase!=null && phase.value()>=1 && phase.value()<=5;
    }
    public static boolean player(Entity e) {
        return e instanceof ServerPlayer p && p.isAlive() && !p.isSpectator() && !p.isCreative()
            && p.entityTags().contains("bw.play") && !p.entityTags().contains("GLOBAL.SPEC");
    }
    public static void update(Shulker mob, ServerLevel level) {
        if (!active(level)) { mob.discard(); return; }
        if (!mob.isAlive() || mob.tickCount%80!=0) return;
        var targets=level.players().stream().filter(p -> player(p) && mob.distanceToSqr(p)<=RANGE*RANGE).toList();
        if (targets.isEmpty()) return;
        var target=targets.get(mob.getRandom().nextInt(targets.size()));
        var shot=new ShulkerBullet(level,mob,target,Direction.Axis.Y);
        shot.addTag(SHOT);
        level.addFreshEntity(shot);
        mob.playSound(SoundEvents.SHULKER_SHOOT,1f,1f);
    }
    private static boolean clear(ShulkerBullet shot,Vec3 a,Vec3 b) {
        return shot.level().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,shot)).getType()==HitResult.Type.MISS;
    }
    // Try open paths around the tower roof. Block collision is still handled by vanilla.
    public static Deque<Vec3> route(ShulkerBullet shot,Vec3 target) {
        Deque<Vec3> steps=new ArrayDeque<>();
        Vec3 start=shot.position();
        if (clear(shot,start,target)) return steps;
        double angle=Math.atan2(target.z-start.z,target.x-start.x);
        for(int i=0;i<16;i++) {
            double a=angle+(i%2==0 ? -i/2 : (i+1)/2)*Math.PI/8;
            Vec3 top=start.add(13*Math.cos(a),0,13*Math.sin(a));
            if(!clear(shot,start,top)) continue;
            if(clear(shot,top,target)) { steps.add(top); return steps; }
            Vec3 side=new Vec3(top.x,Math.max(32.65,target.y),top.z);
            if(clear(shot,top,side) && clear(shot,side,target)) {
                steps.add(top);steps.add(side);return steps;
            }
        }
        return steps;
    }
}
