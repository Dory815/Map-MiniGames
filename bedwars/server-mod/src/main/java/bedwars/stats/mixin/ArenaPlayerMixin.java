package bedwars.stats.mixin;

import bedwars.stats.ArenaRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
abstract class ArenaPlayerMixin {
    @Inject(method="broadcastToPlayer",at=@At("HEAD"),cancellable=true)
    private void bwr$visibility(ServerPlayer viewer,CallbackInfoReturnable<Boolean> ci){
        if(ArenaRules.hide(viewer,(ServerPlayer)(Object)this))ci.setReturnValue(false);
    }
    @Inject(method="setCamera",at=@At("HEAD"),cancellable=true)
    private void bwr$camera(Entity target,CallbackInfo ci){
        if(ArenaRules.hide((ServerPlayer)(Object)this,target))ci.cancel();
    }
    @Inject(method="drop(Z)V",at=@At("HEAD"),cancellable=true)
    private void bwr$keepDiamond(boolean all,CallbackInfo ci){
        var p=(ServerPlayer)(Object)this;
        if(ArenaRules.guardDrop(p,p.getMainHandItem())){
            p.containerMenu.sendAllDataToRemote();
            ci.cancel();
        }
    }
}
