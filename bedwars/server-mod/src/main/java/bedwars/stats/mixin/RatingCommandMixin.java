package bedwars.stats.mixin;

import bedwars.stats.ContributionRating;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
abstract class RatingCommandMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void registerContributionCommands(CallbackInfo ci) {
        ((Commands)(Object)this).getDispatcher().register(Commands.literal("bwrating")
            .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(Commands.literal("migrate").executes(c ->
                ContributionRating.migrate(c.getSource().getServer().getCommandStorage())))
            .then(Commands.literal("settle").executes(c ->
                ContributionRating.settle(c.getSource().getServer().getCommandStorage()))));
    }
}
