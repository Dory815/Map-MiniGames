package bedwars.runtime.mixin;

import bedwars.runtime.Game;
import bedwars.runtime.Admin;
import bedwars.runtime.Rounds;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.scores.ScoreHolder;

@Mixin(Commands.class)
abstract class CommandsMixin {
    @Inject(method="<init>",at=@At("RETURN"))
    private void bw$register(CallbackInfo ci) {
        ((Commands)(Object)this).getDispatcher().register(Commands.literal("bwround")
            .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(Commands.literal("fire").executes(c->bedwars.runtime.Blasts.fire(c.getSource().getPlayerOrException())))
            .then(Commands.literal("small").executes(c->bedwars.runtime.Blasts.blocks(c.getSource().getLevel(),c.getSource().getPosition(),true)))
            .then(Commands.literal("big").executes(c->bedwars.runtime.Blasts.blocks(c.getSource().getLevel(),c.getSource().getPosition(),false)))
            .then(Commands.literal("identity").executes(c->Rounds.of(c.getSource().getServer()).identity(c.getSource().getPlayerOrException())))
            .then(Commands.literal("start").executes(c->Admin.startEvent(c.getSource())))
            .then(Commands.literal("end").then(Commands.argument("winner",IntegerArgumentType.integer(-1,8))
                .executes(c->Admin.finishEvent(c.getSource(),IntegerArgumentType.getInteger(c,"winner"))))));
        var root=Commands.literal("bw");
        Admin.register(root);
        for(String option:new String[]{"start","spec","map","mode","teams"}) {
            root.then(Commands.literal(option).executes(ctx->{
                var p=ctx.getSource().getPlayerOrException();
                var server=ctx.getSource().getServer();
                var board=server.getScoreboard();
                var objective=board.getObjective("state");
                if(objective==null) return 0;
                var state=board.getPlayerScoreInfo(ScoreHolder.forNameOnly("bw.state"),objective);
                if(state==null || state.value()!=0 || p.getTeam()==null || !p.getTeam().getName().equals("bw.wait")) {
                    p.sendSystemMessage(Component.literal("§c仅可在等待房间使用。"));return 0;
                }
                if(option.equals("spec")) { Game.spectate(p);return 1; }
                String path=switch(option) {
                    case "map" -> "mapselector/next";
                    case "mode" -> "mapselector/mode/nextmode";
                    case "teams" -> "mapselector/teamcount/next";
                    default -> "before/trystart";
                };
                var fn=server.getFunctions();
                fn.execute(fn.get(Identifier.parse("minecraft:bedwars/"+path)).orElseThrow(),
                        fn.getGameLoopSender().withEntity(p).withPosition(p.position()));
                return 1;
            }));
        }
        ((Commands)(Object)this).getDispatcher().register(root);
    }
}
