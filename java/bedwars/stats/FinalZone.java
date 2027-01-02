package bedwars.stats;

import bedwars.runtime.Terrain;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntBinaryOperator;
import java.util.random.RandomGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

/** Shrink geometry. The clock starts when beds disappear and spans both endgame events. */
final class FinalZone {
    static final double X = -303.5, Z = 1710.5;
    static final int PERIOD = 600, NORMAL = 200, LAST = 400;
    static final int WIDTH = 20, HEIGHT = 10, RADIUS = 30;
    // The void kill plane and the upper edge of the playable arena.
    static final int MIN_Y = -69, MAX_Y = 121, VOID = Integer.MIN_VALUE;

    record Target(double x, int floor, double z) {}
    record Box(double x, double z, double side, double bottom, double top, boolean vertical) {
        double half() { return side / 2; }
        boolean outside(double px, double py, double pz) {
            return px < x-half() || px >= x+half() || pz < z-half() || pz >= z+half()
                    || (vertical && (py < bottom || py >= top));
        }
    }

    static int start(int initial) {
        // First step whose unrounded target side is <= 20. Small maps finish a step earlier.
        return (10 - 10 * WIDTH / initial) * PERIOD;
    }

    static double side(int initial, int tick) {
        int last = start(initial);
        if (tick < PERIOD) return initial;
        if (tick >= last + LAST) return WIDTH;
        int step = tick / PERIOD;
        double from = initial * (11 - step) / 10.0;
        double to = Math.max(WIDTH, initial * (10 - step) / 10.0);
        double progress = Math.min(1.0, (tick % PERIOD) / (double)(tick >= last ? LAST : NORMAL));
        return from + (to - from) * progress;
    }

    static Box at(int initial, int tick, Target target) {
        int elapsed = tick - start(initial);
        double side = side(initial, tick);
        if (elapsed < 0 || target == null) return new Box(X, Z, side, MIN_Y, MAX_Y, false);
        double t = Math.min(1.0, elapsed / (double)LAST);
        return new Box(X + (target.x-X)*t, Z + (target.z-Z)*t, side,
                MIN_Y + (target.floor-MIN_Y)*t, MAX_Y + (target.floor+HEIGHT-MAX_Y)*t, true);
    }

    private record Column(int x, int z) {}
    private static final Column[] CANDIDATES = candidates();

    private static Column[] candidates() {
        // Even side length: use a block corner as the centre to put every wall on a block edge.
        var points = new ArrayList<Column>();
        for (int x=(int)Math.ceil(X-RADIUS); x<=X+RADIUS; x++) {
            for (int z=(int)Math.ceil(Z-RADIUS); z<=Z+RADIUS; z++) {
                if ((x-X)*(x-X)+(z-Z)*(z-Z) <= RADIUS*RADIUS) points.add(new Column(x,z));
            }
        }
        return points.toArray(Column[]::new);
    }

    static Target choose(IntBinaryOperator surface, RandomGenerator random) {
        // Lazy Fisher-Yates. Stop at the first level 2x2 patch. Never retry the same
        // column as a centre, even on maps with very little land at mid.
        Column[] pool = CANDIDATES.clone();
        Target fallback = null;
        for (int n=pool.length; n>0;) {
            int i=random.nextInt(n);
            Column p=pool[i];
            pool[i]=pool[--n];
            int x=p.x, z=p.z, y=surface.applyAsInt(x,z);
            if (y==VOID) continue;
            if (surface.applyAsInt(x-1,z)==y && surface.applyAsInt(x,z-1)==y && surface.applyAsInt(x-1,z-1)==y)
                return new Target(x,y,z);
            // Accommodate future arenas made entirely of one-block-wide catwalks.
            if (fallback==null && Math.hypot(x+0.5-X,z+0.5-Z) <= RADIUS)
                fallback=new Target(x+0.5,y,z+0.5);
        }
        return fallback;
    }

    static Target choose(ServerLevel level) {
        var pos = new BlockPos.MutableBlockPos();
        return choose((x,z) -> surface(level,pos,x,z), ThreadLocalRandom.current());
    }

    static int surface(ServerLevel level, BlockPos.MutableBlockPos pos, int x, int z) {
        // Always walk the original terrain: the world height map would include towers,
        // bridge eggs and player-placed blocks. Ignore grass but reject unsafe supports.
        for (int y=MAX_Y-1; y>=-64; y--) {
            pos.set(x,y,z);
            if (!Terrain.original(level,pos)) continue;
            var state=level.getBlockState(pos);
            if (!state.getFluidState().isEmpty() || state.is(BlockTags.LEAVES) || state.is(BlockTags.FIRE)
                    || state.is(Blocks.BARRIER) || state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.POWDER_SNOW)
                    || state.is(Blocks.COBWEB) || state.is(Blocks.SWEET_BERRY_BUSH)) return VOID;
            if (state.getCollisionShape(level,pos).isEmpty()) continue;
            return y+1+HEIGHT <= MAX_Y && state.isCollisionShapeFullBlock(level,pos) ? y+1 : VOID;
        }
        return VOID;
    }
}
