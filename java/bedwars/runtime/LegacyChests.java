package bedwars.runtime;

import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Optional location corrections from the operator's V15 world. Never read legacy inventory NBT. */
final class LegacyChests {
    private LegacyChests() {}

    static Map<String,Map<BlockPos,BlockState>> load(ServerLevel level) {
        var file=FabricLoader.getInstance().getConfigDir().resolve("bedwars-v15-chests.tsv");
        if (!Files.isRegularFile(file)) return Map.of();
        Map<String,Map<BlockPos,BlockState>> edits=new HashMap<>();
        var registry=level.registryAccess().lookupOrThrow(Registries.BLOCK);
        try {
            for (String line:Files.readAllLines(file)) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] row=line.split("\\t",-1);
                if (row.length!=5 || !(row[0].equals("mogu") || row[0].equals("arena_lectus")))
                    throw new IllegalArgumentException("unknown layout");
                var pos=new BlockPos(Integer.parseInt(row[1]),Integer.parseInt(row[2]),Integer.parseInt(row[3]));
                var blocks=edits.computeIfAbsent(row[0],key->new LinkedHashMap<>());
                var state=BlockStateParser.parseForBlock(registry,"minecraft:"+row[4],false).blockState();
                if (!Arena.contains(pos) || blocks.size()>=16 || state.is(Blocks.BARREL)
                        || (state.hasBlockEntity() && !state.is(Blocks.CHEST) && !state.is(Blocks.ENDER_CHEST))
                        || blocks.putIfAbsent(pos,state)!=null) throw new IllegalArgumentException("invalid chest correction");
            }
        } catch (Exception e) {
            LogUtils.getLogger().warn("[BedWars] Ignoring invalid V15 chest layout {}",file,e);
            return Map.of();
        }
        LogUtils.getLogger().info("[BedWars] Loaded V15 chest locations for {}",edits.keySet());
        return edits;
    }
}
