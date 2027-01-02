package bedwars.stats;

import java.util.Random;
import java.util.HashSet;

/** Geometry and sampling regression checks independent of server time and world state. */
public final class ZoneTest {
    private static boolean near(double a,double b) { return Math.abs(a-b)<1e-8; }

    public static void main(String[] args) {
        if (!ZoneTest.class.desiredAssertionStatus()) throw new IllegalStateException("Use -ea");
        var target=new FinalZone.Target(-316,33,1732);
        for (int width:new int[]{129,145,163,165,169,175,179,187,191,197,200,211,347}) {
            int last=FinalZone.start(width);
            assert last==(width<=200 ? 5400 : 6000);
            assert near(FinalZone.side(width,600),width);
            assert near(FinalZone.side(width,700),0.95*width);
            assert near(FinalZone.side(width,800),0.9*width);
            var previous=FinalZone.at(width,last-1,target);
            assert !previous.vertical() && previous.x()==FinalZone.X && previous.z()==FinalZone.Z;
            assert previous.side()>20;
            var start=FinalZone.at(width,last,target);
            assert start.side()==previous.side() && start.top()==121 && start.bottom()==-69;
            for (int dt=0;dt<=400;dt++) {
                double k=dt/400.0;
                var box=FinalZone.at(width,last+dt,target);
                assert box.vertical();
                assert near(box.x(),FinalZone.X*(1-k)+target.x()*k);
                assert near(box.z(),FinalZone.Z*(1-k)+target.z()*k);
                assert near(box.side(),previous.side()*(1-k)+20*k);
                assert near(box.bottom(),-69*(1-k)+33*k);
                assert near(box.top(),121*(1-k)+43*k);
                assert !box.outside(box.x(),box.bottom(),box.z());
                assert box.outside(box.x(),box.top(),box.z());
                assert box.outside(box.x(),box.bottom()-0.01,box.z());
            }
            var end=FinalZone.at(width,last+400,target);
            assert end.equals(FinalZone.at(width,11999,target));
            assert end.side()==20 && end.top()-end.bottom()==10;
            int inside=0;
            for(int x=-11;x<=11;x++) for(int z=-11;z<=11;z++) for(int y=-1;y<=10;y++) {
                if(!end.outside(end.x()+x+0.5,target.floor()+y,end.z()+z+0.5)) inside++;
            }
            assert inside==4000;
        }
        var random=new Random(2346);
        var positions=new HashSet<FinalZone.Target>();
        for (int i=0;i<512;i++) {
            var p=FinalZone.choose((x,z)->37,random);
            assert Math.hypot(p.x()-FinalZone.X,p.z()-FinalZone.Z)<=30 && p.floor()==37;
            positions.add(p);
        }
        assert positions.size()>400;
        var only=FinalZone.choose((x,z)->x>=-307&&x<=-306&&z>=1710&&z<=1711 ? 32 : FinalZone.VOID, random);
        assert only.equals(new FinalZone.Target(-306,32,1711));
        assert FinalZone.choose((x,z)->FinalZone.VOID,random)==null;
        System.out.println("Final zone timing, random centres, 400 ticks and all six bounds verified.");
    }
}
