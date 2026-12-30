package bedwars.runtime.mixin;

import bedwars.runtime.Lobby;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
abstract class LobbyUseMixin {
    @Inject(method="useItem",at=@At("HEAD"),cancellable=true)
    private void bw$air(ServerPlayer p,Level world,ItemStack item,InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> ci) {
        if(Lobby.interact(p,hand,null)) ci.setReturnValue(InteractionResult.SUCCESS_SERVER);
    }
    @Inject(method="useItemOn",at=@At("HEAD"),cancellable=true)
    private void bw$block(ServerPlayer p,Level world,ItemStack item,InteractionHand hand,BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> ci) {
        if(Lobby.interact(p,hand,hit.getBlockPos())) ci.setReturnValue(InteractionResult.SUCCESS_SERVER);
    }
}
