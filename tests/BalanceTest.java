package bedwars.stats;

import java.io.File;
import java.util.Arrays;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public class BalanceTest {
    private static long[] gaps(long[][] sums) {
        long[] range=new long[5];
        for (int d=0;d<5;d++) {
            long min=Long.MAX_VALUE, max=0;
            for (long[] team:sums) {
                min=Math.min(min,team[d]);
                max=Math.max(max,team[d]);
            }
            range[d]=max-min;
        }
        return range;
    }
    private static long[][] vectors(int[] rating,int[] run,int[][] weights) {
        long[][] result=new long[rating.length][5];
        for (int i=0;i<rating.length;i++) {
            result[i][0]=TeamBalance.power(rating[i],run[i]);
            System.arraycopy(TeamBalance.split(rating[i],run[i],weights[i]),0,result[i],1,4);
        }
        return result;
    }
    private static int repeats(int[] last,int[] pick) {
        int pairs=0;
        for (int i=0;i<pick.length;i++) for (int j=0;j<i;j++)
            if (last[i]>0 && last[i]==last[j] && pick[i]==pick[j]) pairs++;
        return pairs;
    }
    // 独立穷举只在叶节点过滤不合规人数。比较两阶段的目标值，允许最优解并列。
    private static long brute(long[][] values,int[] last,int i,int used,long[][] sums,int[] pick,long target) {
        int k=sums.length;
        if (i==values.length) {
            if (used!=k) return Long.MAX_VALUE;
            int[] count=new int[k];
            for (int t:pick) count[t]++;
            for (int c:count) if (c<i/k || c>(i+k-1)/k) return Long.MAX_VALUE;
            long gap=Arrays.stream(gaps(sums)).sum();
            return target<0 ? gap : Math.abs(gap-target)+Math.min(8,repeats(last,pick))*2000L*(i/k);
        }
        long best=Long.MAX_VALUE;
        for (int t=0;t<Math.min(k,used+1);t++) {
            for (int d=0;d<5;d++) sums[t][d]+=values[i][d];
            pick[i]=t;
            best=Math.min(best,brute(values,last,i+1,Math.max(used,t+1),sums,pick,target));
            for (int d=0;d<5;d++) sums[t][d]-=values[i][d];
        }
        return best;
    }
    private static void verify(TeamBalance.Plan plan,int k,long[][] values,int[] last) {
        int n=values.length, scale=n/k;
        for (int[] pick:new int[][]{plan.team(),plan.baseline()}) {
            int[] count=new int[k];
            long[][] sums=new long[k][5];
            for (int i=0;i<n;i++) {
                int t=pick[i]-1;
                count[t]++;
                for (int d=0;d<5;d++) sums[t][d]+=values[i][d];
            }
            for (int c:count) assert c>=scale && c<=(n+k-1)/k;
            long[] range=gaps(sums);
            if (pick==plan.team()) {
                for (int d=0;d<5;d++) assert Math.round(plan.gaps()[d]*1000*scale)==range[d];
                assert Math.round(plan.actual()*2000*scale)==Arrays.stream(range).sum();
                assert repeats(last,pick)==plan.repeats();
            } else assert Math.round(plan.minimum()*2000*scale)==Arrays.stream(range).sum();
        }
        assert plan.drawn()>=0 && plan.drawn()<=24;
    }
    private static CompoundTag match(Boolean ranked,int winner,int team,UUID... ids) {
        var match=new CompoundTag();
        if (ranked!=null) match.putBoolean("ranked",ranked);
        match.putString("status","finished");
        match.putInt("winner",winner);
        var roster=new ListTag();
        for (UUID id:ids) {
            var player=new CompoundTag();
            player.putIntArray("uuid",UUIDUtil.uuidToIntArray(id));
            player.putInt("team",team);
            roster.add(player);
        }
        match.put("players",roster);
        return match;
    }
    private static void history() {
        var a=new UUID(0,1); var b=new UUID(0,2);
        var ids=Map.of(a,0,b,1);
        var history=new ListTag();
        for (int i=0;i<8;i++) history.add(match(null,1,2,b));
        history.add(match(null,1,1,a));
        history.add(match(false,2,1,a));
        history.add(match(true,3,3,a));
        history.add(match(false,0,4,a,b));
        var aborted=match(true,2,2,b);
        aborted.putString("status","aborted");
        history.add(aborted);
        int[] run=new int[2], last=new int[2];
        TeamCommands.readHistory(history,ids,run,last);
        assert Arrays.equals(run,new int[]{2,-6});
        assert Arrays.equals(last,new int[]{3,0});
        history.add(match(true,0,1,a,b));
        Arrays.fill(run,0); Arrays.fill(last,0);
        TeamCommands.readHistory(history,ids,run,last);
        assert Arrays.equals(run,new int[]{0,0});
        assert Arrays.equals(last,new int[]{1,1});
    }
    public static void main(String[] args) throws Exception {
        history();
        Random rand=new Random(1220);
        assert TeamBalance.next(3,-1)==-1 && TeamBalance.next(-3,0)==0;
        assert Arrays.equals(TeamBalance.split(450000,0,new int[]{0,2,1,0}),new long[]{0,300000,150000,0});
        assert Arrays.equals(TeamBalance.split(450000,2,new int[]{0,2,1,0}),new long[]{0,305600,152800,0});
        assert Arrays.equals(TeamBalance.split(450000,-2,new int[]{0,2,1,0}),new long[]{0,294400,147200,0});
        assert Arrays.equals(TeamBalance.split(200000,0,new int[4]),new long[]{50000,50000,50000,50000});
        assert Arrays.equals(TeamBalance.split(50000,-8,new int[]{0,0,0,1}),new long[]{0,0,0,1});
        assert Arrays.equals(TeamBalance.split(450000,0,new int[]{0,2,1,1}),new long[]{0,225000,112500,112500});
        assert Arrays.equals(TeamBalance.split(450000,2,new int[]{0,2,1,1}),new long[]{0,229200,114600,114600});
        assert Arrays.equals(TeamBalance.split(450000,-2,new int[]{0,0,0,8}),new long[]{0,0,0,441600});
        assert Arrays.equals(TeamBalance.split(450002,0,new int[4]),new long[]{112501,112501,112500,112500});
        for (int i=0;i<10000;i++) {
            int rating=rand.nextInt(Integer.MAX_VALUE), run=rand.nextInt(-10,11);
            int[] weights=rand.ints(4,0,11).toArray();
            long[] split=TeamBalance.split(rating,run,weights);
            long total=TeamBalance.power(rating,run)-TeamBalance.HEAD;
            assert Arrays.stream(split).sum()==total;
            int sum=Arrays.stream(weights).sum();
            if (sum>0) for (int d=0;d<4;d++) assert Math.abs(sum*split[d]-weights[d]*total)<sum;
        }
        for (int t=0;t<250;t++) {
            int n=2+rand.nextInt(8),k=1+rand.nextInt(Math.min(8,n)),s=n/k;
            int[] r=rand.ints(n,50000,720000).toArray(),p=rand.ints(n,0,5).toArray(),w=rand.ints(n,-10,11).toArray();
            int[][] weights=new int[n][4];
            if (t%4!=0) for (int i=0;i<n;i++) weights[i]=rand.ints(4,0,4).toArray();
            long[][] v=vectors(r,w,weights);
            var out=TeamBalance.solve(r,w,p,weights,k,rand);
            verify(out,k,v,p);
            assert out.exact() && out.sampledAll();
            long min=brute(v,p,0,0,new long[k][5],new int[n],-1);
            assert Math.round(out.minimum()*s*2000)==min;
            long target=min+2*s*Math.round(out.drawn()*1000);
            long cost=brute(v,p,0,0,new long[k][5],new int[n],target);
            assert Math.abs(Math.round(out.actual()*s*2000)-target)+2000L*s*Math.min(8,out.repeats())==cost;
        }
        for (int k=2;k<=8;k++) for (int n=1;n<=12;n++) {
            int[] pts=new int[n]; Arrays.fill(pts,30000); pts[0]=2000000;
            var out=TeamBalance.solve(pts,new int[n],new int[n],k,rand);
            verify(out,Math.min(k,n),vectors(pts,new int[n],new int[n][4]),new int[n]);
        }
        // 总分完全相同的队伍，仍要拆分集中在同一模块的玩家。
        for (int k:new int[]{2,4,8}) for (int n:new int[]{3*k,4*k,6*k}) {
            int[] rating=new int[n]; Arrays.fill(rating,450000);
            int[][] weights=new int[n][4];
            for (int i=0;i<n;i++) weights[i][(i/k)%4]=1;
            var plan=TeamBalance.solve(rating,new int[n],new int[n],weights,k,rand);
            assert plan.actual()==0 && plan.minimum()==0;
        }
        // Four teams of five. Each team can have one dedicated defender.
        int[] even=new int[20]; Arrays.fill(even,450000);
        int[][] roles4=new int[20][4];
        for (int i=0;i<20;i++) roles4[i][i/4%4]=1;
        var aligned=TeamBalance.solve(even,new int[20],new int[20],roles4,4,new Random(2026));
        assert Arrays.equals(aligned.gaps(),new double[5]);
        int[] defenders=new int[4];
        for (int i=0;i<20;i++) defenders[aligned.team()[i]-1]+=roles4[i][3];
        assert Arrays.equals(defenders,new int[]{1,1,1,1});
        // 人数不能整除时，八支队各放一名资源、一名战斗，另四名拆家各入一队。
        int[] points=new int[20]; Arrays.fill(points,450000);
        int[][] roles=new int[20][4];
        for (int i=0;i<20;i++) roles[i][i/8]=1;
        var uneven=TeamBalance.solve(points,new int[20],new int[20],roles,8,rand);
        assert Arrays.equals(uneven.gaps(),new double[]{265,0,0,225,0});
        System.out.println("Ranked history, 10000 splits, 250 exhaustive comparisons and 84 extreme cases passed");
        if (args.length>0) try (Scanner sc=new Scanner(new File(args[0]))) {
            while (sc.hasNextInt()) {
                int id=sc.nextInt(),k=sc.nextInt(),n=sc.nextInt();
                int[] r=new int[n],w=new int[n],p=new int[n];
                for (int i=0;i<n;i++) { r[i]=sc.nextInt(); w[i]=sc.nextInt(); p[i]=sc.nextInt(); }
                var result=TeamBalance.solve(r,w,p,k,rand);
                verify(result,Math.min(n,k),vectors(r,w,new int[n][4]),p);
                System.out.printf("#%d n=%d k=%d baseline=%.3f chosen=%.3f%n",id,n,k,result.minimum(),result.actual());
            }
        }
        for (int n:new int[]{20,24,32,48,64}) for (int k:new int[]{2,4,8}) {
            long[] times=new long[10];
            for (int round=0;round<times.length;round++) {
                int[] r=rand.ints(n,50000,720000).toArray(),w=rand.ints(n,-6,7).toArray(),p=rand.ints(n,0,9).toArray();
                int[][] weights=new int[n][4];
                for (int i=0;i<n;i++) weights[i]=rand.ints(4,0,4).toArray();
                long start=System.nanoTime();
                var plan=TeamBalance.solve(r,w,p,weights,k,rand);
                times[round]=System.nanoTime()-start;
                verify(plan,k,vectors(r,w,weights),p);
            }
            Arrays.sort(times);
            System.out.printf("%d players/%d teams median %.2f ms max %.2f ms%n",n,k,times[5]/1e6,times[9]/1e6);
        }
    }
}
