package bedwars.runtime.mixin;

import bedwars.runtime.Game;
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
abstract class ServerLoop implements bedwars.runtime.Rounds.Access {
    public Game bedwars$game(){return bw$game;}
    @Unique private Game bw$game;
    @Unique private long bw$start;
    @Inject(method="tickServer",at=@At("HEAD"))
    private void bw$start(BooleanSupplier time,CallbackInfo ci) { bw$start=System.nanoTime(); }

    // 在原来数据包 tick 的同一时段处理游戏事件，保留实体物理和原版攻击执行顺序。
    @Inject(method="tickChildren",at=@At("HEAD"))
    private void bw$step(BooleanSupplier time,CallbackInfo ci) {
        MinecraftServer server=(MinecraftServer)(Object)this;
        if(!server.tickRateManager().runsNormally()) return;
        if(bw$game==null) bw$game=new Game(server);
        bw$game.tick();
    }

    @Inject(method="tickServer",at=@At("TAIL"))
    private void bw$end(BooleanSupplier time,CallbackInfo ci) {
        if(bw$game!=null) bw$game.endTick(bw$start);
    }
    @Inject(method="stopServer",at=@At("HEAD"))
    private void bw$stop(CallbackInfo ci) {
        if(bw$game!=null) bw$game.close();
    }
}
