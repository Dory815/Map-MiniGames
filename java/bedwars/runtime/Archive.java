package bedwars.runtime;

import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.*;
import java.nio.file.*;
import java.util.Locale;
import java.util.concurrent.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

/** NBT 快照来自主线程。JSON 序列化和文件 I/O 仅在单独的写入线程执行。 */
final class Archive {
    private final MinecraftServer server;
    private final Path dir;
    private final ExecutorService writer=Executors.newSingleThreadExecutor();
    private final com.google.gson.Gson json=new GsonBuilder().setPrettyPrinting().create();
    private int next;
    private volatile int failed=Integer.MAX_VALUE;
    private long retry;
    Archive(MinecraftServer server) {
        this.server=server;
        dir=server.getWorldPath(LevelResource.ROOT).resolve("bedwars-history");
    }
    private void export(int index,CompoundTag match) {
        try {
            Files.createDirectories(dir);
            Path target=dir.resolve(String.format(Locale.ROOT,"match-%08d-%d.json",index+1,match.getIntOr("id",index+1)));
            if(Files.exists(target)) return;
            Path tmp=Files.createTempFile(dir,"match-",".tmp");
            try {
                Files.writeString(tmp,json.toJson(NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE,match))+"\n");
                try { Files.move(tmp,target,StandardCopyOption.ATOMIC_MOVE); }
                catch(AtomicMoveNotSupportedException e) { Files.move(tmp,target); }
            } finally { Files.deleteIfExists(tmp); }
        } catch(Exception e) {
            LogUtils.getLogger().error("[BedWars] Failed to archive game {}",index+1,e);
            failed=Math.min(failed,index);
        }
    }
    void poll() { flush(8); }
    private void flush(int budget) {
        if(failed<next) {
            next=failed;
            failed=Integer.MAX_VALUE;
            retry=server.getTickCount()+1200L;
        }
        if(server.getTickCount()<retry && budget!=Integer.MAX_VALUE) return;
        var matches=server.getCommandStorage().get(Identifier.parse("bwr:history")).getListOrEmpty("matches");
        while(next<matches.size() && budget-->0) {
            int index=next++;
            var copy=matches.getCompoundOrEmpty(index).copy();
            writer.execute(()->export(index,copy));
        }
    }
    void close() { flush(Integer.MAX_VALUE); writer.close(); }
}
