package bedwars.runtime.mixin;

import bedwars.runtime.Lobby;
import bedwars.runtime.MapAccess;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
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
        var pos=hit.getBlockPos();
        if(Lobby.interact(p,hand,pos)) ci.setReturnValue(InteractionResult.SUCCESS_SERVER);
        else if(p.isSpectator() && MapAccess.deny(p,pos,world.getBlockState(pos)))
            ci.setReturnValue(InteractionResult.FAIL);
    }

    // PASS skips the block's empty-hand fallback, while preserving the normal item/placement path.
    @WrapOperation(method="useItemOn", at=@At(value="INVOKE",
        target="Lnet/minecraft/world/level/block/state/BlockState;useItemOn(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult bw$mapUse(BlockState state, ItemStack stack, Level level, Player player,
            InteractionHand hand, BlockHitResult hit, Operation<InteractionResult> original) {
        if (player instanceof ServerPlayer p && MapAccess.deny(p,hit.getBlockPos(),state)) return InteractionResult.PASS;
        return original.call(state,stack,level,player,hand,hit);
    }

    @WrapWithCondition(method="handleBlockBreakAction", at=@At(value="INVOKE",
        target="Lnet/minecraft/world/level/block/state/BlockState;attack(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)V"))
    private boolean bw$mapAttack(BlockState state, Level level, BlockPos pos, Player player) {
        return !(player instanceof ServerPlayer p) || !MapAccess.deny(p,pos,state);
    }
}
