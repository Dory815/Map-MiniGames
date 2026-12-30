package bedwars.stats.mixin;

import bedwars.stats.MatchStats;
import bedwars.stats.EndGuard;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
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
        if ((Object)this instanceof ServerPlayer victim && source.getEntity() instanceof ServerPlayer attacker) {
            MatchStats.damage(attacker, victim, damage);
            // Shots can land many ticks after the bow was fired. Use the
            // accepted damage event, independent of the melee attack scoreboard.
            if (damage > 0 && source.is(DamageTypes.ARROW) && attacker != victim
                    && attacker.entityTags().contains("bw.player")
                    && EndGuard.player(victim) && EndGuard.active(victim.level())
                    && victim.removeEffect(MobEffects.INVISIBILITY)) {
                victim.removeTag("INV");
                victim.sendSystemMessage(Component.literal("§c你的隐身状态因为受到伤害被取消！"));
            }
        }
    }
}
