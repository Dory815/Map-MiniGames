package bedwars.stats.mixin;

import bedwars.stats.MatchStats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class DamageMixin {
    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"))
    private void bwr$rawDamage(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        if ((Object)this instanceof ServerPlayer victim && source.getEntity() instanceof ServerPlayer attacker)
            MatchStats.damage(attacker, victim, damage);
    }
}
