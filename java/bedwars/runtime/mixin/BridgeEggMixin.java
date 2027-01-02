package bedwars.runtime.mixin;

import bedwars.runtime.BridgeEgg;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrowableProjectile.class)
abstract class BridgeEggMixin {
    @Unique private BridgeEgg bw$bridge;

    @Inject(method="tick",at=@At("HEAD"))
    private void bw$launch(CallbackInfo ci) {
        if ((Object)this instanceof ThrownEgg egg && egg.tickCount<=1 && bw$bridge==null)
            bw$bridge=BridgeEgg.launch(egg);
    }

    // The egg's final position is the actual collision point, including on the removal tick.
    @Inject(method="tick",at=@At("RETURN"))
    private void bw$layBridge(CallbackInfo ci) {
        if (bw$bridge!=null) bw$bridge.moved((ThrownEgg)(Object)this);
    }
}
