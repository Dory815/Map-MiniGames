package bedwars.stats.mixin;

import bedwars.stats.EndGuard;
import java.util.Deque;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(ShulkerBullet.class)
abstract class EndBulletMixin {
    @Shadow private EntityReference<Entity> finalTarget;
    @Unique private Deque<Vec3> bwr$steps;

    @Inject(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/projectile/ProjectileUtil;getHitResultOnMoveVector(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Lnet/minecraft/world/phys/HitResult;"),cancellable=true)
    private void bwr$move(CallbackInfo ci) {
        ShulkerBullet shot=(ShulkerBullet)(Object)this;
        if(!shot.entityTags().contains(EndGuard.SHOT) || !(shot.level() instanceof ServerLevel level)) return;
        Entity target=finalTarget==null ? null : finalTarget.getEntity(level,Entity.class);
        if(shot.tickCount>200 || !EndGuard.player(target) || !EndGuard.active(level)
            || shot.getOwner()==null || !shot.getOwner().isAlive()) {
            shot.discard();ci.cancel();return;
        }
        Vec3 aim=target.position().add(0,target.getBbHeight()*0.55,0);
        if(bwr$steps==null) bwr$steps=EndGuard.route(shot,aim);
        while(!bwr$steps.isEmpty() && bwr$steps.peek().distanceToSqr(shot.position())<0.04) bwr$steps.remove();
        Vec3 delta=(bwr$steps.isEmpty()?aim:bwr$steps.peek()).subtract(shot.position());
        shot.setDeltaMovement(delta.normalize().scale(Math.min(0.42,delta.length())));
    }
    @Inject(method="canHitEntity",at=@At("HEAD"),cancellable=true)
    private void bwr$ignoreOtherEntities(Entity e,CallbackInfoReturnable<Boolean> cb) {
        if(((ShulkerBullet)(Object)this).entityTags().contains(EndGuard.SHOT) && !EndGuard.player(e))
            cb.setReturnValue(false);
    }
    @Inject(method="onHitEntity",at=@At("HEAD"),cancellable=true)
    private void bwr$nonDamagingHit(EntityHitResult hit,CallbackInfo ci) {
        ShulkerBullet shot=(ShulkerBullet)(Object)this;
        if(!shot.entityTags().contains(EndGuard.SHOT)) return;
        ci.cancel();
        if(!EndGuard.player(hit.getEntity())) return;
        ServerPlayer p=(ServerPlayer)hit.getEntity();
        Vec3 v=shot.getDeltaMovement();
        Vec3 h=new Vec3(v.x,0,v.z);
        if(h.lengthSqr()<1e-5) h=p.getLookAngle().multiply(-1,0,-1);
        if(h.lengthSqr()<1e-5) h=new Vec3(1,0,0);
        Vec3 push=h.normalize().scale(0.55);
        p.push(push.x,0.22,push.z);
        p.syncVelocity=true;
        p.addEffect(new MobEffectInstance(MobEffects.LEVITATION,60,0),shot.getOwner());
    }
}
