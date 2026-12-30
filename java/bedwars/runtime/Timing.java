package bedwars.runtime;

import com.mojang.logging.LogUtils;
import java.util.*;

final class Timing {
    private final long[] values=new long[600];
    private int count, minOnline;
    private long start;
    void reset(){count=0;minOnline=Integer.MAX_VALUE;start=System.nanoTime();}
    void record(long ns,int online) {
        minOnline=Math.min(online,minOnline);
        values[count++]=ns;
        if(count<values.length) return;
        Arrays.sort(values);
        var millis=Arrays.stream(values).average().orElse(0)/1e6;
        var tps=Math.min(20.0,600e9/(System.nanoTime()-start));
        LogUtils.getLogger().info(String.format(Locale.ROOT,
                "[BedWars] 600 ticks online>=%d TPS %.2f mean %.2f p95 %.2f p99 %.2f max %.2f ms over50=%d",
                minOnline,tps,millis,values[569]/1e6,values[593]/1e6,values[599]/1e6,
                Arrays.stream(values).filter(n->n>50_000_000).count()));
        reset();
    }
}
