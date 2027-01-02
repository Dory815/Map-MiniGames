package bedwars.stats;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;

/** Send a local slice of each wall. Each packet produces a cluster on the client. */
final class ZoneParticles {
    private ZoneParticles() {}
    private static final DustParticleOptions WALL = new DustParticleOptions(0xFF3659,1.7f);
    private static final DustParticleOptions BOTTOM = new DustParticleOptions(0xFFAD26,1.6f);
    private static final DustParticleOptions TOP = new DustParticleOptions(0x38DDFF,1.6f);

    static void draw(ServerPlayer p, FinalZone.Box box, int ticks, boolean observer) {
        if (observer) {
            if (ticks%10 != 0) return;
            if (!box.vertical()) {
                ArenaRules.outline(p,box.x(),box.z(),box.half());
                return;
            }
        }
        double h=box.half();
        double y=box.vertical() ? Math.clamp(p.getY()+1.4,box.bottom()+1,box.top()-1) : p.getY()+1.4;
        if (!observer && Math.abs(y-p.getY())<=32) {
            wall(p,true,box.z()-h,box.x(),h,y,ticks);
            wall(p,true,box.z()+h,box.x(),h,y,ticks);
            wall(p,false,box.x()-h,box.z(),h,y,ticks);
            wall(p,false,box.x()+h,box.z(),h,y,ticks);
        }
        // Alternate planes for players. Spectators see both outlines, even from overhead.
        if (box.vertical()) {
            if (observer || ticks%10==0) plane(p,box,box.bottom()+0.08,BOTTOM,observer);
            if (observer || ticks%10!=0) plane(p,box,box.top(),TOP,observer);
        }
    }

    private static void wall(ServerPlayer p,boolean alongX,double fixed,double center,double half,double y,int ticks) {
        if (Math.abs((alongX ? p.getZ() : p.getX())-fixed)>32) return;
        double near=alongX ? p.getX() : p.getZ();
        if (Math.abs(near-center)>half+32) return;
        // 3-block clusters replace individual 2-block samples. More particles per
        // section of wall, fewer packets. White accents alternate with scarlet dust.
        double closest=Math.clamp(near,center-half,center+half);
        double from=Math.max(center-half,closest-12), to=Math.min(center+half,closest+12);
        int n=(int)Math.ceil((to-from)/3);
        for (int i=0;i<n;i++) {
            double v=from+(i+0.5)*(to-from)/n;
            boolean bright=(i+ticks/5)%4==0;
            p.level().sendParticles(p,bright ? ParticleTypes.END_ROD : WALL,true,true,
                    alongX?v:fixed,y,alongX?fixed:v,bright?4:8,alongX?0.85:0.02,1.5,alongX?0.02:0.85,0.0);
        }
    }

    private static void plane(ServerPlayer p,FinalZone.Box b,double y,DustParticleOptions color,boolean observer) {
        if (!observer && (Math.abs(p.getY()-y)>24 || Math.abs(p.getX()-b.x())>b.half()+24
                || Math.abs(p.getZ()-b.z())>b.half()+24)) return;
        // The four corners and midpoints outline the edge, with a sparse interior grid.
        for (int i=-2;i<=2;i++) for (int j=-2;j<=2;j++) {
            boolean edge=Math.abs(i)==2 || Math.abs(j)==2;
            if (!edge && observer) continue;
            double x=b.x()+i*b.side()/4, z=b.z()+j*b.side()/4;
            p.level().sendParticles(p,color,true,true,x,y,z,4,
                    Math.abs(i)==2?0.04:1.25,0.015,Math.abs(j)==2?0.04:1.25,0.0);
        }
    }
}
