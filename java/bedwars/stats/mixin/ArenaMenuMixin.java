package bedwars.stats.mixin;

import bedwars.stats.ArenaRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
abstract class ArenaMenuMixin {
    @Inject(method="clicked",at=@At("HEAD"),cancellable=true)
    private void bwr$keepDiamond(int slot,int button,ContainerInput input,Player player,CallbackInfo ci){
        if(!(player instanceof ServerPlayer p))return;
        var m=(AbstractContainerMenu)(Object)this;
        if (m instanceof AbstractCraftingMenu crafting && slot>=0
                && slot < (m instanceof InventoryMenu ? InventoryMenu.CRAFT_SLOT_END : 1+crafting.getInputGridSlots().size())) {
            // Refuse normal clicks, hotbar swaps, drag distribution and result pickup alike.
            m.sendAllDataToRemote();
            ci.cancel();
            return;
        }
        ItemStack stack;
        if(input==ContainerInput.THROW && slot>=0 && slot<m.slots.size())stack=m.getSlot(slot).getItem();
        else if(slot==-999 && (input==ContainerInput.PICKUP || input==ContainerInput.THROW))stack=m.getCarried();
        else return;
        if(ArenaRules.guardDrop(p,stack)){
            m.sendAllDataToRemote();
            ci.cancel();
        }
    }
}
