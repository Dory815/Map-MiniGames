package bedwars.stats.mixin;

import bedwars.stats.MatchStats;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.CommandStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CommandStorage.class)
abstract class StorageMixin {
    @Inject(method = "set", at = @At("HEAD"))
    private void bwr$markCollector(Identifier key, CompoundTag root, CallbackInfo ci) {
        MatchStats.markCollector(key, root);
    }
}
