package bedwars.stats.mixin;

import bedwars.stats.EndGuard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Shulker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Shulker.class)
abstract class EndGuardMixin {
    @Inject(method="tick", at=@At("TAIL"))
    private void bwr$guard(CallbackInfo ci) {
        Shulker mob=(Shulker)(Object)this;
        if(mob.level() instanceof ServerLevel level && mob.entityTags().contains(EndGuard.GUARD))
            EndGuard.update(mob,level);
    }
    @Inject(method="teleportSomewhere",at=@At("HEAD"),cancellable=true)
    private void bwr$stayOnRoof(CallbackInfoReturnable<Boolean> cb) {
        if(((Shulker)(Object)this).entityTags().contains(EndGuard.GUARD)) cb.setReturnValue(false);
    }
}
