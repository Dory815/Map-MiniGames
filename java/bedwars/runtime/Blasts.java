package bedwars.runtime;

import bedwars.stats.ArenaRules;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** V15 的自定义方块破坏独立于原版爆炸伤害、击退和弹道。 */
public final class Blasts {
    private static final TagKey<Block> SOFT=tag("tnt_0_8"), MEDIUM=tag("tnt_3"), HARD=tag("tnt_9");
    private static final Vec3[] STEPS=new Vec3[12*13];
    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK,Identifier.parse("cmdtnt:"+name));
    }
    static {
        int i=0;
        for(int yaw=0;yaw<360;yaw+=30) for(int pitch=-90;pitch<=90;pitch+=15)
            STEPS[i++]=Vec3.directionFromRotation(pitch,yaw).scale(.5);
    }
    private Blasts() {}

    public static int fire(ServerPlayer p) {
        if(p.isSpectator() || !p.entityTags().contains("bw.play")) return 0;
        ServerLevel level=p.level();
        var velocity=Vec3.directionFromRotation(p.getXRot(),p.getYRot());
        var shot=new LargeFireball(level,p,velocity,2);
        shot.setPos(p.getEyePosition().add(velocity));
        shot.setDeltaMovement(velocity);
        shot.accelerationPower=.075;
        shot.addTag("bw.fb");
        return level.addFreshEntity(shot)?1:0;
    }

    // The eight nearest block centers form a 2x2 opening on any directly struck face,
    // with no extra penetration into the next layer of a sandstone wall.
    static void sandstoneCells(Vec3 center,Consumer<BlockPos> check) {
        BlockPos first=BlockPos.containing(center.x-.5,center.y-.5,center.z-.5);
        for(int i=0;i<8;i++) check.accept(first.offset(i&1,(i>>1)&1,i>>2));
    }

    public static int blocks(ServerLevel level,Vec3 center,boolean small) {
        if(!ArenaRules.inArena(level,center)) return 0;
        var targets=new LinkedHashSet<BlockPos>();
        if(small) sandstoneCells(center,pos -> {
            var state=level.getBlockState(pos);
            if((state.is(Blocks.CUT_SANDSTONE) || state.is(Blocks.SANDSTONE))
                    && !Terrain.original(level,pos) && !ArenaRules.blocked(level,center,pos))
                targets.add(pos);
        });
        var cursor=new BlockPos.MutableBlockPos();
        // 同一个方块可能被射线采样两次，V15 每半格均扣除穿透预算。
        for(var step:STEPS) {
            double x=center.x,y=center.y,z=center.z;
            for(int budget=small?35:69;budget>0;x+=step.x,y+=step.y,z+=step.z) {
                cursor.set(x,y,z);
                var state=level.getBlockState(cursor);
                if(ArenaRules.glass(level,cursor)) break;
                budget-=5;
                if(state.isAir()) continue;
                boolean hard=state.is(HARD),medium=state.is(MEDIUM),soft=state.is(SOFT);
                if(hard) budget-=30;
                if(medium) budget-=10;
                if(soft) budget-=3;
                if((small ? state.is(BlockTags.WOOL) && (soft||medium) : hard||medium||soft)
                        && !targets.contains(cursor) && !Terrain.original(level,cursor)
                        && !ArenaRules.blocked(level,center,cursor))
                    targets.add(cursor.immutable());
            }
        }
        // 先清受影响位置的旧物品，再产生新掉落，避免相邻射线吞掉新物品。
        for(BlockPos pos:targets) {
            var point=Vec3.atCenterOf(pos);
            for(var drop:level.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(1.2)))
                if(drop.distanceToSqr(point)<=1.44) drop.discard();
        }
        for(BlockPos pos:targets) {
            var state=level.getBlockState(pos);
            for(var stack:Block.getDrops(state,level,pos,level.getBlockEntity(pos))) {
                var drop=new ItemEntity(level,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,stack);
                drop.setDefaultPickUpDelay();
                drop.setPermanentlyInvulnerable(true);
                level.addFreshEntity(drop);
            }
            level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
        }
        return targets.size();
    }
}
