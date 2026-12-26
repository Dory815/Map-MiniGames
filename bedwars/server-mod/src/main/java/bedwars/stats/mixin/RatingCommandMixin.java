package bedwars.stats.mixin;

import bedwars.stats.ContributionRating;
import bedwars.stats.BedCredit;
import com.mojang.brigadier.arguments.IntegerArgumentType;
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
            .then(Commands.literal("shield").executes(c -> bedwars.stats.ArenaRules.shield(c.getSource())))
            .then(Commands.literal("brake").executes(c -> bedwars.stats.TeamCommands.brake(c.getSource())))
            .then(Commands.literal("balance").then(Commands.argument("teams",IntegerArgumentType.integer(1,8))
                .executes(c -> bedwars.stats.TeamCommands.balance(c.getSource(),IntegerArgumentType.getInteger(c,"teams")))))
            .then(Commands.literal("bed").then(Commands.argument("team", IntegerArgumentType.integer(1, 8))
                .executes(c -> BedCredit.record(c.getSource(), IntegerArgumentType.getInteger(c, "team")))))
            .then(Commands.literal("median").executes(c ->
                ContributionRating.median(c.getSource().getServer().getCommandStorage().get(
                    net.minecraft.resources.Identifier.parse("bwr:db")).getCompoundOrEmpty("players"))))
            .then(Commands.literal("migrate").executes(c ->
                ContributionRating.migrate(c.getSource().getServer().getCommandStorage())))
            .then(Commands.literal("settle").executes(c ->
                ContributionRating.settle(c.getSource().getServer().getCommandStorage()))));
    }
}
