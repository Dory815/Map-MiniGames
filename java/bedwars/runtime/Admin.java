package bedwars.runtime;

import bedwars.stats.MatchStats;
import bedwars.stats.RankingBoard;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.math.BigDecimal;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Public commands use the server permission checks. Lifecycle commands are reserved for Game events. */
public final class Admin {
    private static final Identifier DB=Identifier.parse("bwr:db");
    private Admin() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("stop").requires(Commands.hasPermission(Commands.LEVEL_ADMINS))
            .executes(c->stop(c.getSource())));
        root.then(Commands.literal("score")
            .executes(c -> {
                var player=c.getSource().getPlayerOrException();
                player.sendSystemMessage(RankingBoard.personalScore(player));
                return 1;
            })
            .then(Commands.literal("set").requires(Commands.hasPermission(Commands.LEVEL_OWNERS))
                .then(Commands.argument("player",StringArgumentType.word())
                    .suggests((ctx,b)->SharedSuggestionProvider.suggest(ctx.getSource().getOnlinePlayerNames(),b))
                    .then(Commands.argument("points",DoubleArgumentType.doubleArg(50,1_000_000))
                        .executes(c->set(c.getSource(),StringArgumentType.getString(c,"player"),
                            DoubleArgumentType.getDouble(c,"points")))))));
    }

    public static int startEvent(CommandSourceStack src) {
        var r=Rounds.of(src.getServer());
        return r.game().internalEvent() ? r.start() : 0;
    }
    public static int finishEvent(CommandSourceStack src,int winner) {
        var r=Rounds.of(src.getServer());
        return r.game().internalEvent() ? r.finish(winner) : 0;
    }
    private static int fail(CommandSourceStack src,String message) {
        src.sendFailure(Component.literal(message));return 0;
    }
    private static String key(UUID uuid) {
        int[] a=UUIDUtil.uuidToIntArray(uuid);
        return a[0]+"_"+a[1]+"_"+a[2]+"_"+a[3];
    }
    private static int set(CommandSourceStack src,String target,double points) {
        var server=src.getServer();
        var rounds=Rounds.of(server);
        var g=rounds.game();
        var storage=server.getCommandStorage();
        var db=storage.get(DB).copy();
        var profiles=db.getCompoundOrEmpty("players");
        var online=server.getPlayerList().getPlayerByName(target);
        String id=null;
        if(online!=null) id=key(online.getUUID());
        else if(target.length()==36) {
            try {
                UUID uuid=UUID.fromString(target);
                id=key(uuid);
                online=server.getPlayerList().getPlayer(uuid);
                if(online==null&&!profiles.contains(id)) id=null;
            } catch(IllegalArgumentException ex) {return fail(src,"无效的 UUID");}
        } else {
            for(String k:profiles.keySet()) {
                if(!target.equalsIgnoreCase(profiles.getCompoundOrEmpty(k).getStringOr("name",""))) continue;
                if(id!=null) return fail(src,"同名档案不唯一，请指定 UUID。");
                id=k;
            }
        }
        if(id==null) return fail(src,"未找到该玩家，请使用在线玩家名、已有档案名或 UUID。");
        if(g.score("#active","br.calc")==1) {
            var roster=storage.get(MatchStats.LIVE).getCompoundOrEmpty("match").getListOrEmpty("players");
            for(int i=0;i<roster.size();i++) {
                var uuid=roster.getCompoundOrEmpty(i).read("uuid",UUIDUtil.CODEC);
                if(uuid.isPresent() && key(uuid.get()).equals(id))
                    return fail(src,"这名玩家正在对局中。请在结算或中止后修改，避免改变开局评分。");
            }
        }
        int milli=(int)Math.round(points*1000);
        var profile=profiles.getCompoundOrEmpty(id);
        profile.putInt("milli",milli);
        profile.remove("lastDelta");
        profile.remove("pendingNotice");
        if(online!=null) profile.putString("name",online.getGameProfile().name());
        profiles.put(id,profile);
        db.put("players",profiles);
        storage.set(DB,db);
        String value=BigDecimal.valueOf(milli,3).stripTrailingZeros().toPlainString();
        if(online!=null) {
            rounds.identity(online);
            online.sendSystemMessage(Component.literal("§e管理员已将你的评分设为 "+value+"。"));
        }
        src.sendSuccess(()->Component.literal("已将 "+target+" 的评分设为 "+value+"。"),true);
        return 1;
    }
    private static int stop(CommandSourceStack src) {
        var r=Rounds.of(src.getServer());
        var g=r.game();
        int phase=g.score("bw.state","state");
        if(phase==0 || phase>5) return fail(src,"当前没有进行中的对局或开局倒计时。");
        if(g.score("#active","br.calc")==1) {
            var storage=g.server.getCommandStorage();
            var live=storage.get(MatchStats.LIVE);
            live.getCompoundOrEmpty("match").putString("reason","admin_stop");
            storage.set(MatchStats.LIVE,live);
            r.finish(-1);
        }
        g.level.players().forEach(p->p.sendSystemMessage(Component.literal("§e管理员已中止本局，不结算评分。")));
        g.event("after/over");
        return 1;
    }
}
