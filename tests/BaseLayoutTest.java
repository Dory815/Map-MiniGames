package bedwars.runtime;

import java.io.DataInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import net.minecraft.SharedConstants;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Check team colors and V15 container positions after template decoding. */
public final class BaseLayoutTest {
    private record Base(int x, int z, Block wool) {}

    private static Map<BlockPos,BlockState> load(String id, int changes) throws Exception {
        try (var in = new DataInputStream(new GZIPInputStream(
                Arena.class.getResourceAsStream("/arenas/"+id+".bw")))) {
            var palette=new BlockState[in.readInt()];
            int count=in.readInt();
            for (int i=0;i<palette.length;i++)
                palette[i]=BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK,in.readUTF(),false).blockState();
            var pos=new BlockPos[count];
            var states=new BlockState[count];
            for (int i=0;i<count;i++) {
                pos[i]=new BlockPos(in.readShort(),in.readShort(),in.readShort());
                states[i]=palette[in.readUnsignedShort()];
            }
            var before=states.clone();
            Arena.alignBaseColors(id,pos,states);
            var result=new HashMap<BlockPos,BlockState>();
            int changed=0;
            for (int i=0;i<count;i++) {
                if (before[i]!=states[i]) changed++;
                result.put(pos[i],states[i]);
            }
            assert changed==changes : id+" recolored "+changed+" blocks instead of "+changes;
            return result;
        }
    }

    private static void colors(String id,int count,Base... bases) throws Exception {
        var states=load(id,count*2);
        for (var b:bases) {
            int equal=0;
            for (var item:states.entrySet()) {
                var p=item.getKey();
                int dx=p.getX()-b.x(),dz=p.getZ()-b.z();
                if (dx*dx+dz*dz>33*33) continue;
                var wool=item.getValue().getBlock();
                if (wool==b.wool()) equal++;
                for (var other:bases)
                    assert wool!=other.wool() || wool==b.wool() : id+" wrong colors at "+p;
            }
            assert equal==count : id+" expected "+count+" at "+b+" got "+equal;
        }
    }

    // Each line gives chest x/z/facing followed by ender chest x/z/facing.
    private static void chests(String id,int y,String layout) throws Exception {
        var states=load(id,id.equals("arena_lectus") ? 402 : 0);
        int count=0;
        for (var s:states.values()) if (s.is(Blocks.CHEST) || s.is(Blocks.ENDER_CHEST)) count++;
        assert count==8 : id;
        for (var row:layout.strip().split("\\R")) {
            var pair=row.trim().split(" ");
            for (int i=0;i<2;i++) {
                int n=i*3;
                var p=new BlockPos(Integer.parseInt(pair[n]),y,Integer.parseInt(pair[n+1]));
                var state=states.get(p);
                assert state!=null && state.is(i==0 ? Blocks.CHEST : Blocks.ENDER_CHEST) : id+" "+p;
                assert state.getValue(BlockStateProperties.HORIZONTAL_FACING).getName().equals(pair[n+2]) : id+" "+p;
                assert !states.containsKey(p.above()) : id+" blocked lid at "+p;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        if (!BaseLayoutTest.class.desiredAssertionStatus()) throw new IllegalStateException("Use -ea");
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var blue=Blocks.WOOL.blue();
        var lime=Blocks.WOOL.lime();
        var red=Blocks.WOOL.red();
        var yellow=Blocks.WOOL.yellow();
        colors("arena_aquarium",91,new Base(-304,1767,blue),new Base(-247,1710,lime));
        colors("arena_katsu",550,new Base(-304,1796,blue),new Base(-218,1710,lime));
        colors("arena_lectus",201,new Base(-259,1758,blue),new Base(-256,1665,lime));
        colors("arena_swashbuckle",744,new Base(-304,1792,blue),new Base(-222,1710,lime));
        colors("arena_dreamgrove_v2",53,new Base(-358,1666,red),new Base(-260,1656,yellow));
        colors("arena_holmgang",55,new Base(-347,1640,red),new Base(-261,1640,yellow));
        chests("mogu",30,"""
                -302 1631 west -308 1631 east
                -306 1787 east -300 1787 west
                -382 1707 south -382 1714 north
                -226 1711 north -226 1704 south
                """);
        chests("arena_lectus",34,"""
                -348 1662 west -351 1665 north
                -260 1758 east -257 1755 south
                -352 1754 south -349 1757 west
                -256 1666 north -259 1663 east
                """);
        System.out.println("Base colors on 6 arenas and 16 original V15 chest positions and facings passed.");
    }
}
