package bedwars.runtime;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;

/** 本局的原生地形。仅记录建图期间写入的坐标，玩家搭桥和道具生成的方块无需登记。 */
public final class Terrain {
    private final LongOpenHashSet positions = new LongOpenHashSet(90_000);
    private boolean building;

    void begin() {
        positions.clear();
        building = true;
    }

    void seal() {
        building = false;
    }

    boolean contains(BlockPos pos) {
        return positions.contains(pos.asLong());
    }

    // 在区块确认写入后调用。箱子打开、含水状态等变化不会改变方块来源。
    void changed(BlockPos pos, BlockState previous, BlockState next) {
        if (previous.getBlock() == next.getBlock()) return;
        if (building && !next.isAir() && !(next.getBlock() instanceof BedBlock)) {
            if (Arena.contains(pos)) positions.add(pos.asLong());
        } else if (!previous.isAir()) {
            // 例如地图上的草被羊毛替换；此后即使在原位置放回相同材质也属于玩家。
            positions.remove(pos.asLong());
        }
    }

    private static Terrain of(ServerLevel level) {
        if (!(level.getServer() instanceof Rounds.Access access)) return null;
        Game game = access.bedwars$game();
        return game != null && game.level == level ? game.arena.terrain : null;
    }

    public static boolean original(ServerLevel level, BlockPos pos) {
        Terrain terrain = of(level);
        return terrain != null && terrain.contains(pos);
    }

    public static void changed(ServerLevel level, BlockPos pos, BlockState previous, BlockState next) {
        Terrain terrain = of(level);
        if (terrain != null) terrain.changed(pos, previous, next);
    }
}
