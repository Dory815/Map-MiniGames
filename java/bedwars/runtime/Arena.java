package bedwars.runtime;

import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 只加载独立起床世界内的比赛区域。主线程分批修改，跳过空区段。 */
final class Arena {
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_ALL_SIDEEFFECTS;
    private static final int MIN_X=-492, MAX_X=-116, MIN_Z=1521, MAX_Z=1899;
    private final ServerLevel level;
    final Terrain terrain = new Terrain();

    static boolean contains(BlockPos p) {
        return p.getX()>=MIN_X && p.getX()<=MAX_X && p.getZ()>=MIN_Z && p.getZ()<=MAX_Z
                && p.getY()>=-64 && p.getY()<=120;
    }

    private final Map<String,Map<BlockPos,BlockState>> chestEdits;
    private final Map<String,Template> maps = new HashMap<>();
    private final List<ChunkPos> chunks = new ArrayList<>();
    private int requested, ready, section, index, cell;
    private Template current;
    private String mapId;
    String mapId() { return mapId; }

    // V15 使用对角出生点。只校正基地装饰羊毛，保留床、商店和资源点的相对位置。
    // 坐标来自对应地图的 spawns，半径覆盖本岛的旗帜，避免给中岛羊毛染色。
    private record Trim(Block from, Block to, int x, int z, int radius) {
        boolean matches(BlockPos p, BlockState state) {
            if (!state.is(from)) return false;
            int dx=p.getX()-x, dz=p.getZ()-z;
            return dx*dx+dz*dz <= radius*radius;
        }
    }
    private static List<Trim> blueGreen(int bx, int bz, int gx, int gz, int r) {
        return List.of(new Trim(Blocks.WOOL.lime(),Blocks.WOOL.blue(),bx,bz,r),
                       new Trim(Blocks.WOOL.blue(),Blocks.WOOL.lime(),gx,gz,r));
    }
    private static List<Trim> redYellow(int rx, int rz, int yx, int yz, int r) {
        return List.of(new Trim(Blocks.WOOL.yellow(),Blocks.WOOL.red(),rx,rz,r),
                       new Trim(Blocks.WOOL.red(),Blocks.WOOL.yellow(),yx,yz,r));
    }
    private static final Map<String,List<Trim>> TRIM = Map.of(
        "arena_aquarium", blueGreen(-304,1767,-247,1710,33),
        "arena_katsu", blueGreen(-304,1796,-218,1710,16),
        "arena_lectus", blueGreen(-259,1758,-256,1665,8),
        "arena_swashbuckle", blueGreen(-304,1792,-222,1710,14),
        "arena_dreamgrove_v2", redYellow(-358,1666,-260,1656,11),
        "arena_holmgang", redYellow(-347,1640,-261,1640,13));

    static void alignBaseColors(String id, BlockPos[] pos, BlockState[] states) {
        var trim=TRIM.get(id);
        if (trim==null) return;
        for (var patch:trim) {
            for (int i=0;i<pos.length;i++) {
                if (patch.matches(pos[i],states[i])) states[i]=patch.to().defaultBlockState();
            }
        }
    }
    private final List<ChunkPos> owned=new ArrayList<>();
    private int biomeIndex;
    private static final Map<String,Box> BIOMES=Map.of(
        "mogu",new Box("flower_forest",-392,0,1621,-216,72,1799),
        "space",new Box("flower_forest",-392,0,1621,-216,72,1799),
        "special1",new Box("flower_forest",-392,13,1621,-216,66,1799),
        "shenjing",new Box("cherry_grove",-392,1,1621,-216,59,1799),
        "dappled_forest",new Box("dappled_forest",-477,7,1537,-131,48,1883));
    private record Box(String biome,int x0,int y0,int z0,int x1,int y1,int z1) {}
    private boolean paint(long until) {
        var box=BIOMES.get(mapId);
        if(box==null) return true;
        var biomes=level.registryAccess().lookupOrThrow(Registries.BIOME);
        var key=net.minecraft.resources.ResourceKey.create(Registries.BIOME,net.minecraft.resources.Identifier.parse("minecraft:"+box.biome));
        var target=biomes.get(key);
        if(target.isEmpty()) return true;
        var dirty=new ArrayList<net.minecraft.world.level.chunk.ChunkAccess>();
        while(biomeIndex<chunks.size() && dirty.size()<32 && System.nanoTime()<until) {
            var cp=chunks.get(biomeIndex++);
            if(cp.x()<(box.x0>>4) || cp.x()>(box.x1>>4) || cp.z()<(box.z0>>4) || cp.z()>(box.z1>>4)) continue;
            var chunk=level.getChunkSource().getChunkNow(cp.x(),cp.z());
            if(chunk==null) {biomeIndex--;ready=0;break;}
            for(int s=box.y0>>4;s<=(box.y1>>4);s++) {
                var layer=chunk.getSection(level.getSectionIndex(s<<4));
                layer.fillBiomesFromNoise((x,y,z)-> x>=(box.x0>>2) && x<=(box.x1>>2)
                    && y>=(box.y0>>2) && y<=(box.y1>>2) && z>=(box.z0>>2) && z<=(box.z1>>2)
                    ? target.get() : layer.getNoiseBiome(x&3,y&3,z&3),cp.x()<<2,s<<2,cp.z()<<2);
            }
            chunk.markUnsaved();
            dirty.add(chunk);
        }
        if(!dirty.isEmpty()) level.getChunkSource().chunkMap.resendBiomesForChunks(dirty);
        return biomeIndex==chunks.size();
    }
    void release() {
        for(var pos:owned) level.getChunkSource().updateChunkForced(pos,false);
        owned.clear();
        requested=ready=0;
    }
    private record Template(BlockPos[] pos, BlockState[] states, Map<BlockPos,CompoundTag> tiles) {}

    Arena(ServerLevel level) {
        this.level=level;
        chestEdits=LegacyChests.load(level);
        for(int x=MIN_X>>4;x<=MAX_X>>4;x++)
            for(int z=MIN_Z>>4;z<=MAX_Z>>4;z++) chunks.add(new ChunkPos(x,z));
        chunks.sort(Comparator.comparingInt(p->Math.abs(p.x()+19)+Math.abs(p.z()-106)));
    }

    void prepare(String id) {
        maps.computeIfAbsent(id, name -> {
            if(!name.matches("[a-z0-9_]+")) throw new IllegalArgumentException(name);
            try(var stream=Arena.class.getResourceAsStream("/arenas/"+name+".bw");
                var in=new DataInputStream(new BufferedInputStream(new GZIPInputStream(Objects.requireNonNull(stream))))) {
                var registry=level.registryAccess().lookupOrThrow(Registries.BLOCK);
                BlockState[] palette=new BlockState[in.readInt()];
                int size=in.readInt();
                for(int i=0;i<palette.length;i++)
                    palette[i]=BlockStateParser.parseForBlock(registry,in.readUTF(),false).blockState();
                var pos=new BlockPos[size];
                var states=new BlockState[size];
                for(int i=0;i<size;i++) {
                    pos[i]=new BlockPos(in.readShort(),in.readShort(),in.readShort());
                    states[i]=palette[in.readUnsignedShort()];
                }
                var tiles=new LinkedHashMap<BlockPos,CompoundTag>();
                for(int n=in.readInt();n>0;n--) {
                    var p=new BlockPos(in.readShort(),in.readShort(),in.readShort());
                    tiles.put(p,NbtIo.read(in));
                }
                if(in.read()!=-1) throw new IOException("Trailing map data");
                alignBaseColors(name,pos,states);
                return new Template(pos,states,tiles);
            } catch(Exception ex) { throw new IllegalStateException("Cannot read arena "+name,ex); }
        });
    }

    private void tiles(Template template) {
        template.tiles.forEach((pos,tag)->{
            BlockEntity be=BlockEntity.loadStatic(pos,level.getBlockState(pos),tag.copy(),level.registryAccess());
            if(be==null) throw new IllegalStateException("Invalid map block entity at "+pos);
            level.setBlockEntity(be);
            be.setChanged();
        });
    }

    void waiting() {
        prepare("waiting");
        var room=maps.get("waiting");
        for(int i=0;i<room.pos.length;i++) level.setBlock(room.pos[i],room.states[i],FLAGS);
        tiles(room);
    }

    // 与 setChunkForced 不同，直接提交区块票，不同步等待区块生成。
    boolean warmup() {
        var source=level.getChunkSource();
        int end=Math.min(chunks.size(),requested+10);
        while(requested<end) {
            var pos=chunks.get(requested++);
            if(source.updateChunkForced(pos,true)) owned.add(pos);
        }
        while(ready<requested) {
            var p=chunks.get(ready);
            if(source.getChunkNow(p.x(),p.z())==null || !level.areEntitiesLoaded(p.pack())) break;
            ready++;
        }
        return ready==chunks.size();
    }

    void begin(String id) {
        prepare(id);
        current=maps.get(id);
        terrain.begin();
        section=index=cell=biomeIndex=0;
        mapId=id;
    }

    int progress() {
        if(current==null) return 0;
        return section<chunks.size()*12 ? section*40/(chunks.size()*12) : 40+index*60/current.pos.length;
    }

    boolean step() {
        if(!warmup()) return false;
        final long until=System.nanoTime()+6_000_000L;
        var cursor=new BlockPos.MutableBlockPos();
        int changed=0;
        while(section<chunks.size()*12) {
            ChunkPos cp=chunks.get(section/12);
            var chunk=level.getChunkSource().getChunkNow(cp.x(),cp.z());
            if(chunk==null) {ready=0;return false;}
            int y0=-64+(section%12)*16;
            var sec=chunk.getSection(level.getSectionIndex(y0));
            if(!sec.hasOnlyAir()) {
                while(cell<4096) {
                    int i=cell++, x=i&15, y=i>>8, z=(i>>4)&15;
                    if(y0+y>120 || sec.getBlockState(x,y,z).isAir()) continue;
                    int bx=(cp.x()<<4)+x, bz=(cp.z()<<4)+z;
                    if(bx<MIN_X || bx>MAX_X || bz<MIN_Z || bz>MAX_Z) continue;
                    level.setBlock(cursor.set(bx,y0+y,bz),Blocks.AIR.defaultBlockState(),FLAGS);
                    if((++changed&63)==0 && System.nanoTime()>=until) return false;
                }
            }
            cell=0;
            section++;
            if(System.nanoTime()>=until) return false;
        }
        while(index<current.pos.length) {
            level.setBlock(current.pos[index],current.states[index],FLAGS);
            if((++index&63)==0 && System.nanoTime()>=until) return false;
        }
        if(!paint(until)) return false;
        tiles(current);
        var overrides=chestEdits.get(mapId);
        if (overrides!=null) overrides.forEach((pos,state)->level.setBlock(pos,state,FLAGS));
        current=null;
        return true;
    }
}
