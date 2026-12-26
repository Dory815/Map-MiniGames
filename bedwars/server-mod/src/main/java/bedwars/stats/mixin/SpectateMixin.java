package bedwars.stats.mixin;

import bedwars.stats.ArenaRules;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class SpectateMixin {
    @Shadow public ServerPlayer player;
    @WrapOperation(method="handleTeleportToEntityPacket",at=@At(value="INVOKE",
        target="Lnet/minecraft/network/protocol/game/ServerboundTeleportToEntityPacket;getEntity(Lnet/minecraft/server/level/ServerLevel;)Lnet/minecraft/world/entity/Entity;"))
    private Entity bwr$hideTarget(ServerboundTeleportToEntityPacket packet,ServerLevel level,Operation<Entity> original){
        Entity target=original.call(packet,level);
        return ArenaRules.hide(player,target)?null:target;
    }
}
