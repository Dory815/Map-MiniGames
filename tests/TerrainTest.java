package bedwars.runtime;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.nio.file.Path;
import java.util.jar.JarFile;
import java.util.zip.GZIPInputStream;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** 检查将要发布的 JAR 内全部地图，以及同一位置在建图和开局后的来源变化。 */
public final class TerrainTest {
    public static void main(String[] args) throws Exception {
        if (!TerrainTest.class.desiredAssertionStatus()) throw new IllegalStateException("Use -ea");
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Terrain terrain = new Terrain();
        var air = Blocks.AIR.defaultBlockState();
        var jar = Path.of(Terrain.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        int checked = 0;
        try (var archive = new JarFile(jar.toFile())) {
            var maps = archive.stream().filter(e -> e.getName().startsWith("arenas/") &&
                    e.getName().endsWith(".bw") && !e.getName().equals("arenas/waiting.bw")).toList();
            assert maps.size() == 17;
            for (var entry : maps) {
                terrain.begin();
                try (var in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(archive.getInputStream(entry))))) {
                    BlockState[] palette = new BlockState[in.readInt()];
                    int size = in.readInt();
                    for (int i=0; i<palette.length; i++) {
                        var state = in.readUTF();
                        int bracket = state.indexOf('[');
                        var name = Identifier.parse(bracket < 0 ? state : state.substring(0,bracket));
                        palette[i] = BuiltInRegistries.BLOCK.getValue(name).defaultBlockState();
                    }
                    for (int i=0; i<size; i++) {
                        var pos = new BlockPos(in.readShort(),in.readShort(),in.readShort());
                        var state = palette[in.readUnsignedShort()];
                        terrain.changed(pos,air,state);
                        boolean protect = !state.isAir() && !(state.getBlock() instanceof BedBlock);
                        assert terrain.contains(pos) == protect : entry.getName()+" "+pos;
                        checked++;
                    }
                }
                terrain.seal();
            }
        }

        var p = new BlockPos(-300,30,1700);
        var wool = BuiltInRegistries.BLOCK.getValue(Identifier.parse("red_wool")).defaultBlockState();
        var stone = Blocks.CUT_SANDSTONE.defaultBlockState();
        terrain.begin();
        terrain.changed(p,air,wool);
        terrain.changed(p.above(),air,Blocks.LADDER.defaultBlockState());
        terrain.seal();
        assert terrain.contains(p);
        terrain.changed(p.above(),Blocks.LADDER.defaultBlockState(),
                Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true));
        assert terrain.contains(p.above());
        terrain.changed(p,wool,air);
        terrain.changed(p,air,wool);
        assert !terrain.contains(p);
        terrain.changed(p.below(),air,stone);
        assert !terrain.contains(p.below());
        terrain.begin();
        assert !terrain.contains(p.above());
        terrain.changed(p,air,Blocks.SHORT_GRASS.defaultBlockState());
        terrain.seal();
        terrain.changed(p,Blocks.SHORT_GRASS.defaultBlockState(),stone);
        assert !terrain.contains(p);
        System.out.println("Terrain verified: 17 maps, "+checked+" positions, beds, replacement and reset.");
    }
}
