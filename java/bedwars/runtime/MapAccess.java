package bedwars.runtime;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Built once per match from the actual shop and spawn markers, including mode-specific layouts. */
public final class MapAccess {
    private final Set<BlockPos> shops = new HashSet<>();
    private final Set<BlockPos> bases = new HashSet<>();
    private static final BlockPos CITY_MUSIC = new BlockPos(-308,34,1710);
    private static final BlockPos CITY_RECORDS = CITY_MUSIC.below();

    void clear() {
        shops.clear();
        bases.clear();
    }

    void index(BlockPos marker, boolean spawn) {
        if (spawn) bases.add(marker.immutable());
        else shops.add(marker.below());
    }

    boolean allows(BlockPos pos, BlockState state, String map) {
        if (state.is(Blocks.BARREL) && shops.contains(pos)) return true;
        if ("ancient_city".equals(map)) {
            if (pos.equals(CITY_MUSIC) && (state.is(Blocks.JUKEBOX) || state.is(Blocks.NOTE_BLOCK))) return true;
            if (pos.equals(CITY_RECORDS) && (state.is(Blocks.BARREL) || state.is(Blocks.CHEST))) return true;
        }
        if (state.is(Blocks.CHEST) || state.is(Blocks.ENDER_CHEST)) {
            for (var spawn : bases) if (pos.distSqr(spawn) <= 16*16) return true;
        }
        return false;
    }

    public static boolean deny(ServerPlayer player, BlockPos pos, BlockState state) {
        if (!Arena.contains(pos)) return false; // Lobby signs and allocation chest live above Y=120.
        var level = player.level();
        var g = ((Rounds.Access) level.getServer()).bedwars$game();
        if (g == null || g.level != level) return false;
        // Beds are destructible objectives, so they are deliberately absent from Terrain.
        if (state.getBlock() instanceof net.minecraft.world.level.block.BedBlock) return true;
        if (!g.arena.terrain.contains(pos)) return false;
        return !g.battle.access.allows(pos, state, g.arena.mapId());
    }
}
