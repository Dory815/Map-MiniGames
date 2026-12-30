package bedwars.stats.mixin;

import bedwars.stats.MatchRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class EmptyHandMixin {
    @Inject(method="blockActionRestricted",at=@At("HEAD"),cancellable=true)
    private void bwr$enemyBed(Level level, BlockPos pos, GameType mode, CallbackInfoReturnable<Boolean> cir) {
        if (mode==GameType.ADVENTURE && (Object)this instanceof ServerPlayer p && p.level()==level
                && MatchRules.mayMine(p,pos)) cir.setReturnValue(false);
    }
}
