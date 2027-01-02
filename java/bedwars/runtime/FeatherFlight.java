package bedwars.runtime;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** The use advancement starts the effects. Track actual takeoff, then stop on first landing. */
final class FeatherFlight {
    private static final String ACTIVE="bw.feather", AIR="bw.feather.air";
    private FeatherFlight() {}

    static void tick(ServerPlayer p, boolean playing) {
        var tags=p.entityTags();
        if (!tags.contains(ACTIVE)) return;
        var slow=p.getEffect(MobEffects.SLOW_FALLING);
        boolean levitating=p.hasEffect(MobEffects.LEVITATION);
        boolean inGame=playing && p.isAlive() && !p.isSpectator() && tags.contains("bw.play");
        // Use can finish while the server still sees onGround for the launch tick.
        if (!p.onGround() && !tags.contains(AIR)) p.addTag(AIR);
        boolean landed=p.onGround() && (tags.contains(AIR) || !levitating);
        if (!inGame || landed || slow==null || slow.getAmplifier()!=0) {
            p.removeTag(ACTIVE);
            p.removeTag(AIR);
            if (slow!=null && slow.getAmplifier()==0) p.removeEffect(MobEffects.SLOW_FALLING);
            if (!inGame && levitating && p.getEffect(MobEffects.LEVITATION).getAmplifier()==20)
                p.removeEffect(MobEffects.LEVITATION);
            return;
        }
        // Keep only a short lease in case the player disconnects. Never touch stronger effects.
        if (slow.getDuration()<=20)
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,60,0,false,false));
    }
}
