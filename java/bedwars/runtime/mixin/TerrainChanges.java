package bedwars.runtime.mixin;

import bedwars.runtime.Terrain;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelChunk.class)
abstract class TerrainChanges {
    // 返回 null 表示未成功变更。保留原始返回值和所有原版方块更新行为。
    @ModifyReturnValue(method = "setBlockState", at = @At("RETURN"))
    private BlockState bedwars$trackTerrain(BlockState previous, BlockPos pos, BlockState next, int flags) {
        if (previous != null && ((LevelChunk)(Object)this).getLevel() instanceof ServerLevel level)
            Terrain.changed(level, pos, previous, next);
        return previous;
    }
}
