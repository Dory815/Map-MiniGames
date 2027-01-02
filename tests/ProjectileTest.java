package bedwars.runtime;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;

/** Exercise the placement geometry independently of player inventory and level I/O. */
public final class ProjectileTest {
    private static void bridge(Vec3 start,Vec3 delta) {
        Vec3 end=start.add(delta);
        var blocks=new HashSet<BlockPos>();
        BridgeEgg.sweep(start,end,p -> blocks.add(p.immutable()));
        for(int i=0;i<=200;i++) {
            var cell=BlockPos.containing(start.lerp(end,i/200.0));
            for(int x=-1;x<=1;x++) for(int z=-1;z<=1;z++) {
                var pos=cell.offset(x,0,z);
                if(Arena.contains(pos)) assert blocks.contains(pos):"Missing "+pos;
            }
        }
        assert blocks.stream().allMatch(Arena::contains);
    }

    public static void main(String[] args) {
        if (!ProjectileTest.class.desiredAssertionStatus()) throw new IllegalStateException("Use -ea");
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        bridge(new Vec3(-310.4,-30.42,1710.22),new Vec3(2.6,.4,1.3));
        bridge(new Vec3(-310.4,1.12,1710.22),new Vec3(3.52,-3,.02));
        bridge(new Vec3(-310.4,-2.01,1710.22),new Vec3(-.2,4.31,-.97));
        bridge(new Vec3(-491.2,-63.2,1521.1),new Vec3(-.6,-2,-.8));
        for(var face:Direction.values()) for(double fraction:new double[]{.13,.5,.88}) {
            var origin=new BlockPos(-300,80,1700);
            var axis=face.getAxis();
            var hit=Vec3.atLowerCornerOf(origin).add(fraction,fraction,fraction)
                    .with(axis,origin.get(axis)+(face.getAxisDirection().getStep()>0?1.00001:-.00001));
            var cells=new HashSet<BlockPos>();
            Blasts.sandstoneCells(hit,cells::add);
            assert cells.size()==8;
            assert cells.stream().filter(p -> p.get(axis)==origin.get(axis)).count()==4;
            assert cells.stream().noneMatch(p -> p.get(axis)==origin.relative(face.getOpposite()).get(axis));
        }
        System.out.println("Bridge coverage and sandstone impact geometry verified.");
    }
}
