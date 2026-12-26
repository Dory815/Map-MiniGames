package bedwars.stats.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class SupportLogMixin {
    @Unique private static long bwr$lastReport;
    @Unique private static int bwr$suppressed;
    // Server-thread only. Only the original INFO call is redirected, never block updates.
    @Redirect(method="forceSendPlayerSupportBlocks", at=@At(value="INVOKE",
        target="Lorg/slf4j/Logger;info(Ljava/lang/String;Ljava/lang/Object;)V"))
    private void bwr$limitSupportMessage(Logger logger, String message, Object player) {
        if (!"Player {} standing on air - force-sending blocks below".equals(message)) {
            logger.info(message,player);
            return;
        }
        long now=System.nanoTime();
        if (bwr$lastReport!=0 && now-bwr$lastReport<60_000_000_000L) {
            bwr$suppressed++;
            return;
        }
        bwr$lastReport=now;
        if (bwr$suppressed==0) logger.info(message,player);
        else logger.info(message+" ({} similar messages suppressed)",player,bwr$suppressed);
        bwr$suppressed=0;
    }
}
