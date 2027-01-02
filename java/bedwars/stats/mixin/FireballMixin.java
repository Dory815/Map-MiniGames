package bedwars.stats.mixin;

import bedwars.runtime.Terrain;
import bedwars.runtime.Blasts;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerExplosion;

import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// These two sources use the Bed Wars block rays while the server applies vanilla entity damage.
@Mixin(ServerExplosion.class)
abstract class FireballMixin {
    @Inject(method="calculateExplodedPositions",at=@At("RETURN"),cancellable=true)
    private void bwr$scriptedBlocks(CallbackInfoReturnable<List<BlockPos>> result) {
        ServerExplosion blast=(ServerExplosion)(Object)this;
        var source=blast.getDirectSourceEntity();
        if (source != null && ((source instanceof LargeFireball && source.entityTags().contains("bw.fb"))
                || source.entityTags().contains("cmd.tnt.creeper"))) {
            result.setReturnValue(new java.util.ArrayList<>());
        } else if (bedwars.stats.EndGuard.active(blast.level())) {
            boolean inArena = bedwars.stats.ArenaRules.inArena(blast.level(),blast.center());
            var keep=new java.util.ArrayList<>(result.getReturnValue());
            keep.removeIf(block -> Terrain.original(blast.level(),block)
                    || inArena && bedwars.stats.ArenaRules.blocked(blast.level(),blast.center(),block));
            result.setReturnValue(keep);
        }
    }

    // Use the real impact coordinates only after vanilla finishes entity damage and knockback.
    // Move the origin a hair to the incoming side of the face for symmetric glass and wool rays.
    @Inject(method="explode",at=@At("RETURN"))
    private void bwr$fireballBlocks(CallbackInfoReturnable<Integer> result) {
        ServerExplosion blast=(ServerExplosion)(Object)this;
        if (blast.getDirectSourceEntity() instanceof LargeFireball shot && shot.entityTags().contains("bw.fb")) {
            var center=blast.center().subtract(shot.getDeltaMovement().normalize().scale(1.0e-5));
            Blasts.blocks(blast.level(),center,true);
        }
    }
}
