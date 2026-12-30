package bedwars.stats;

import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class ArenaRules {
    private ArenaRules(){}
    private static final Set<ServerPlayer> hidden=Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<ServerPlayer> watching=Collections.newSetFromMap(new WeakHashMap<>());
    private static final TagKey<Block> GLASS=TagKey.create(Registries.BLOCK,Identifier.parse("minecraft:stainglass"));
    public static boolean inArena(ServerLevel l,Vec3 v){
        return l==l.getServer().overworld() && v.x>=-492 && v.x< -115 && v.z>=1521 && v.z<1900 && v.y<=121;
    }
    public static boolean observer(ServerPlayer p){
        return (p.isSpectator() || p.entityTags().contains("GLOBAL.SPEC")) &&
                (p.entityTags().contains("bw.player") || inArena(p.level(),p.position().with(net.minecraft.core.Direction.Axis.Y,80)));
    }
    private static boolean concealed(ServerPlayer t){
        return EndGuard.player(t) && t.hasEffect(MobEffects.INVISIBILITY)
            && t.level()==t.level().getServer().overworld() && EndGuard.active(t.level());
    }
    public static boolean hide(ServerPlayer viewer,Entity target){
        return viewer!=target && (viewer.isSpectator() || viewer.entityTags().contains("GLOBAL.SPEC"))
            && target instanceof ServerPlayer t && concealed(t);
    }
    // Re-evaluate tracking on both transitions, even for stationary cameras.
    public static void refresh(ServerLevel level){
        for(ServerPlayer p:level.players()){
            boolean spec=p.isSpectator() || p.entityTags().contains("GLOBAL.SPEC");
            boolean changed=concealed(p)?hidden.add(p):hidden.remove(p);
            changed|=spec?watching.add(p):watching.remove(p);
            if(spec && hide(p,p.getCamera())) p.setCamera(null);
            if(changed) level.getChunkSource().chunkMap.move(p);
        }
    }
    public static boolean guardDrop(ServerPlayer p,ItemStack stack){
        if(bedwars.runtime.Lobby.token(stack)) return true;
        if(!stack.is(Items.DIAMOND) || !EndGuard.player(p) || !EndGuard.active(p.level())
            || !inArena(p.level(),p.position()))return false;
        // A normal jump over a base or bridge must still allow trading.
        var test=p.blockPosition().mutable();
        for(int y=p.getBlockY();y>=0;y--){
            test.setY(y);
            if(!p.level().getBlockState(test).getCollisionShape(p.level(),test).isEmpty()) return false;
        }
        return true;
    }
    public static void outline(ServerPlayer p,double cx,double cz,double half){
        double y=Math.clamp(p.getY()-4,20,82);
        int n=(int)Math.clamp(Math.ceil(2*half/5),8,44);
        for(int j=0;j<n;j++){
            double u=-half+2*half*j/n;
            dot(p,cx+u,y,cz-half);dot(p,cx-u,y,cz+half);
            dot(p,cx-half,y,cz-u);dot(p,cx+half,y,cz+u);
        }
    }
    private static void dot(ServerPlayer p,double x,double y,double z){
        if(p.distanceToSqr(x,y,z)<480*480)
            p.level().sendParticles(p,ParticleTypes.END_ROD,true,true,x,y,z,2,0.15,0.9,0.15,0);
    }
    public static boolean glass(ServerLevel level,BlockPos pos){
        var state=level.getBlockState(pos);
        return state.is(Blocks.GLASS)||state.is(GLASS);
    }
    // Traverse every cell touched by the segment, including grazing edges and corners.
    public static boolean blocked(ServerLevel level,Vec3 from,BlockPos end){
        Vec3 d=Vec3.atCenterOf(end).subtract(from);
        int[] at={(int)Math.floor(from.x),(int)Math.floor(from.y),(int)Math.floor(from.z)};
        int[] goal={end.getX(),end.getY(),end.getZ()};
        double[] start={from.x,from.y,from.z}, delta={d.x,d.y,d.z};
        int[] step=new int[3];
        double[] next=new double[3],stride=new double[3];
        for(int a=0;a<3;a++){
            step[a]=Integer.compare(goal[a],at[a]);
            stride[a]=step[a]==0?Double.POSITIVE_INFINITY:Math.abs(1/delta[a]);
            next[a]=step[a]==0?Double.POSITIVE_INFINITY:(at[a]+(step[a]>0?1:0)-start[a])/delta[a];
        }
        var pos=new BlockPos.MutableBlockPos();
        if(glass(level,pos.set(at[0],at[1],at[2])))return true;
        while(!Arrays.equals(at,goal)){
            double first=Math.min(next[0],Math.min(next[1],next[2]));
            int axes=0;
            for(int a=0;a<3;a++) if(next[a]<=first+1e-8)axes|=1<<a;
            for(int mask=axes;mask!=0;mask=(mask-1)&axes){
                pos.set(at[0]+((mask&1)==0?0:step[0]),at[1]+((mask&2)==0?0:step[1]),at[2]+((mask&4)==0?0:step[2]));
                if(glass(level,pos))return true;
            }
            for(int a=0;a<3;a++)if((axes&(1<<a))!=0){
                at[a]+=step[a];next[a]=at[a]==goal[a]?Double.POSITIVE_INFINITY:next[a]+stride[a];
            }
        }
        return false;
    }
    public static int shield(CommandSourceStack src){
        Entity origin=src.getEntity();
        if(origin==null || !origin.entityTags().contains("cmd.tnt.spawn") ||
                !inArena(src.getLevel(),origin.position()) || origin.distanceToSqr(src.getPosition())>100)return 0;
        return blocked(src.getLevel(),origin.position(),BlockPos.containing(src.getPosition()))?1:0;
    }
}
