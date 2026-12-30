package bedwars.stats.mixin;

import bedwars.stats.MatchStats;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
abstract class ItemEntityMixin {
    @Inject(method = "tryToMerge", at = @At("HEAD"), cancellable = true)
    private void bwr$separateOrigins(ItemEntity other, CallbackInfo ci) {
        ItemEntity self = (ItemEntity)(Object)this;
        if (self.entityTags().contains(MatchStats.NATURAL) != other.entityTags().contains(MatchStats.NATURAL)) ci.cancel();
    }

    @WrapOperation(method = "playerTouch", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean bwr$countAccepted(Inventory inventory, ItemStack stack, Operation<Boolean> add) {
        ItemEntity self = (ItemEntity)(Object)this;
        if (!(inventory.player instanceof ServerPlayer player) || !self.entityTags().contains(MatchStats.NATURAL))
            return add.call(inventory, stack);
        String field = stack.is(Items.DIAMOND) ? "naturalDiamonds" : stack.is(Items.EMERALD) ? "naturalEmeralds" : null;
        int before = stack.getCount();
        boolean accepted = add.call(inventory, stack);
        if (field != null && stack.getCount() < before) MatchStats.pickup(player, field, before - stack.getCount());
        return accepted;
    }
}
