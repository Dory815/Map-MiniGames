package bedwars.stats.mixin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Preserve the original blast calculations even if mobGriefing is enabled.
@Mixin(ServerExplosion.class)
abstract class FireballMixin {
    @Inject(method="calculateExplodedPositions",at=@At("RETURN"),cancellable=true)
    private void bwr$keepSandstone(CallbackInfoReturnable<List<BlockPos>> result) {
        ServerExplosion blast=(ServerExplosion)(Object)this;
        var source=blast.getDirectSourceEntity();
        if(!(source instanceof LargeFireball) || !source.entityTags().contains("bw.fb")) return;
        var affected=new ArrayList<>(result.getReturnValue());
        if(affected.removeIf(pos -> blast.level().getBlockState(pos).is(Blocks.CUT_SANDSTONE)))
            result.setReturnValue(affected);
    }
}

