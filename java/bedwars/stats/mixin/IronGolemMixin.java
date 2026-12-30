package bedwars.stats.mixin;

import java.util.List;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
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
        IronGolem golem = (IronGolem)(Object)this;
        var tags = golem.entityTags();
        boolean guard = tags.contains("bw.golem") || tags.contains("bw.golem.spawn")
            || tags.contains("bw.golem.noface")
            || (golem.getTeam()!=null && golem.getTeam().getName().startsWith("bw."));
        if (!guard && !player.entityTags().contains("bw.play")
                    && !player.entityTags().contains("bw.player")) return;
        // The vanilla client can predict a repair before the server rejects it.
        if (player instanceof ServerPlayer p) {
            var hp = SynchedEntityData.DataValue.create(HealthAccessor.bwr$getHealthId(),golem.getHealth());
            p.connection.send(new ClientboundSetEntityDataPacket(golem.getId(),List.of(hp)));
            int slot = hand==InteractionHand.MAIN_HAND ? p.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
            p.connection.send(new ClientboundSetPlayerInventoryPacket(slot,p.getItemInHand(hand).copy()));
        }
        callback.setReturnValue(InteractionResult.FAIL);
    }
}
