package bedwars.stats.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IronGolem.class)
abstract class IronGolemMixin {
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void preventGuardRepair(Player player, InteractionHand hand,
                                    CallbackInfoReturnable<InteractionResult> callback) {
        if (!player.getItemInHand(hand).is(Items.IRON_INGOT)) return;
        var tags = ((IronGolem)(Object)this).entityTags();
        if (tags.contains("bw.golem") || tags.contains("bw.golem.spawn")) {
            callback.setReturnValue(InteractionResult.FAIL);
        }
    }
}
