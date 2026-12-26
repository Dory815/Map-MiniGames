package bedwars.stats.mixin;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.BooleanSupplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
abstract class ArchiveMixin {
    @Unique private static final Identifier BWR_HISTORY = Identifier.fromNamespaceAndPath("bwr", "history");
    @Unique private static final Gson BWR_JSON = new GsonBuilder().setPrettyPrinting().create();
    @Unique private final bedwars.stats.RankingBoard bwr$ranking = new bedwars.stats.RankingBoard();
    @Unique private int bwr$written;
    @Unique private long bwr$retryTick;

    @Inject(method = "tickServer", at = @At("TAIL"))
    private void bwr$archiveOnTick(BooleanSupplier hasTime, CallbackInfo ci) {
        MinecraftServer server = (MinecraftServer)(Object)this;
        bedwars.stats.MatchRules.tick(server);
        if (server.getTickCount() % 20 == 0) bwr$ranking.tick(server);
        if (server.getTickCount() % 20 == 0 && server.getTickCount() >= bwr$retryTick) bwr$archive(server, 8);
    }

    @Inject(method = "stopServer", at = @At("HEAD"))
    private void bwr$flushOnStop(CallbackInfo ci) {
        bwr$archive((MinecraftServer)(Object)this, Integer.MAX_VALUE);
    }

    @Unique
    private void bwr$archive(MinecraftServer server, int budget) {
        if (server.getCommandStorage() == null) return;
        ListTag matches = server.getCommandStorage().get(BWR_HISTORY).getListOrEmpty("matches");
        if (bwr$written > matches.size()) bwr$written = 0;
        if (bwr$written == matches.size()) return;
        Path dir = server.getWorldPath(LevelResource.ROOT).resolve("bedwars-history");
        try {
            Files.createDirectories(dir);
            while (bwr$written < matches.size() && budget-- > 0) {
                CompoundTag match = matches.getCompoundOrEmpty(bwr$written);
                int id = match.getIntOr("id", bwr$written + 1);
                Path target = dir.resolve(String.format(java.util.Locale.ROOT, "match-%08d-%d.json", bwr$written + 1, id));
                if (!Files.exists(target)) {
                    Path temp = Files.createTempFile(dir, "match-", ".tmp");
                    try {
                        Files.writeString(temp, BWR_JSON.toJson(NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE, match)) + "\n",
                                StandardCharsets.UTF_8);
                        try {
                            Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE);
                        } catch (AtomicMoveNotSupportedException e) {
                            Files.move(temp, target);
                        }
                    } finally {
                        Files.deleteIfExists(temp);
                    }
                }
                bwr$written++;
            }
        } catch (IOException e) {
            LogUtils.getLogger().error("Could not export Bed Wars match history to {}", dir, e);
            bwr$retryTick = (long)server.getTickCount() + 1200;
        }
    }
}
