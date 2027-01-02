package bedwars.runtime.mixin;

import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractCraftingMenu.class)
abstract class CraftingMixin {
    // Recipe book placement bypasses the normal menu click handler.
    @Inject(method="handlePlacement", at=@At("HEAD"), cancellable=true)
    private void bw$noAutoCraft(CallbackInfoReturnable<RecipeBookMenu.PostPlaceAction> ci) {
        ((AbstractCraftingMenu)(Object)this).sendAllDataToRemote();
        ci.setReturnValue(RecipeBookMenu.PostPlaceAction.NOTHING);
    }
}
