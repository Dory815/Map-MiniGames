package bedwars.runtime;

import bedwars.stats.EndGuard;
import java.util.ArrayDeque;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Per-throw bridge state. No player lookup after launch, even if the thrower dies. */
public final class BridgeEgg {
    private static final int LIFETIME=30;
    private static final Block[] WOOL={Blocks.WOOL.red(), Blocks.WOOL.blue(), Blocks.WOOL.yellow(),
        Blocks.WOOL.lime(), Blocks.WOOL.orange(), Blocks.WOOL.black(), Blocks.WOOL.white(), Blocks.WOOL.pink()};
    private final Game game;
    private final int round;
    private final BlockState wool;
    private final Consumer<BlockPos> place=this::placeWool;
    private final ArrayDeque<Vec3> trail=new ArrayDeque<>(4);
    private int age;

    private BridgeEgg(Game game, ThrownEgg egg, Block block) {
        this.game=game;
        round=game.score("#round","br.calc");
        wool=block.defaultBlockState();
        trail.add(under(egg));
        egg.setItem(new ItemStack(block));
    }

    public static BridgeEgg launch(ThrownEgg egg) {
        if (!(egg.level() instanceof ServerLevel level) || !EndGuard.active(level)
                || !(egg.getOwner() instanceof ServerPlayer owner) || !EndGuard.player(owner)
                || owner.getTeam()==null || !egg.getItem().is(Items.EGG)) return null;
        Game game=((Rounds.Access)level.getServer()).bedwars$game();
        if (game==null || game.level!=level || !Arena.contains(egg.blockPosition())) return null;
        String team=owner.getTeam().getName();
        for (int i=0;i<Game.COLORS.length;i++) {
            if (team.equals("bw."+Game.COLORS[i])) return new BridgeEgg(game,egg,WOOL[i]);
        }
        return null;
    }

    private static Vec3 under(ThrownEgg egg) {
        // Vertical offset stays constant even when the egg pitches down.
        return egg.position().add(0,-2.5,0);
    }

    // Visit every crossed voxel, including the short edge segments that rounded interpolation skips.
    static void sweep(Vec3 from,Vec3 to,Consumer<BlockPos> place) {
        BlockGetter.traverseBlocks(from,to,place,(writer,center) -> {
            var cursor=new BlockPos.MutableBlockPos();
            for(int x=-1;x<=1;x++) for(int z=-1;z<=1;z++) {
                cursor.set(center.getX()+x,center.getY(),center.getZ()+z);
                if(Arena.contains(cursor)) writer.accept(cursor);
            }
            return null; // continue traversal
        },writer -> null);
    }

    private void placeWool(BlockPos pos) {
        if (game.level.isEmptyBlock(pos)) game.level.setBlockAndUpdate(pos,wool);
    }

    public void moved(ThrownEgg egg) {
        ServerLevel level=game.level;
        if (egg.level()!=level || !EndGuard.active(level) || game.score("#round","br.calc")!=round
                || !Arena.contains(egg.blockPosition()) || egg.getY()>=117) {
            egg.discard();
            return;
        }
        // A two-tick trail prevents a falling egg from hitting its own leading edge.
        // Flush through the actual hit point so the last strip meets the target island.
        trail.add(under(egg));
        if (++age<2) return;
        boolean finished=age>=LIFETIME || egg.isRemoved();
        while (trail.size()>(finished?1:3)) {
            var previous=trail.removeFirst();
            sweep(previous,trail.getFirst(),place);
        }
        level.playSound(null,egg.getX(),egg.getY(),egg.getZ(),SoundEvents.CHICKEN_EGG,SoundSource.PLAYERS,1,1);
        if (age>=LIFETIME) egg.discard();
    }
}
