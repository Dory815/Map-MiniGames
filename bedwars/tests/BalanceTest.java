package bedwars.stats;
import java.util.*;
import java.io.*;
public class BalanceTest {
    static long brute(int[] points,int[] run,int[] last,int k,int i,int used,long[] sums,int[] pick,long target,int scale){
        if(i==points.length){
            if(used!=k)return Long.MAX_VALUE;
            {
                int[] count=new int[k];
                for (int t:pick) count[t]++;
                for (int c:count) if (c<i/k || c>(i+k-1)/k) return Long.MAX_VALUE;
            }
            long min=Long.MAX_VALUE,max=0;
            for(long p:sums){min=Math.min(min,p);max=Math.max(max,p);}
            if(target<0)return max-min;
            int pairs=0;
            for(int a=0;a<i;a++)for(int b=0;b<a;b++)if(last[a]>0&&last[a]==last[b]&&pick[a]==pick[b])pairs++;
            return Math.abs(max-min-target)+Math.min(8,pairs)*1000L*scale;
        }
        long best=Long.MAX_VALUE;
        for(int j=0;j<Math.min(k,used+1);j++){
            sums[j]+=TeamBalance.power(points[i],run[i]);
            pick[i]=j;
            best=Math.min(best,brute(points,run,last,k,i+1,Math.max(used,j+1),sums,pick,target,scale));
            sums[j]-=TeamBalance.power(points[i],run[i]);
        }
        return best;
    }
    static void verify(TeamBalance.Plan plan,int k) {
        for (int[] picked : new int[][]{plan.team(),plan.baseline()}) {
            int[] counts=new int[k];
            for (int t:picked) counts[t-1]++;
            for (int c:counts) assert c>=picked.length/k && c<=(picked.length+k-1)/k;
        }
    }
    public static void main(String[] args)throws Exception{
        Random rand=new Random(1220);
        assert TeamBalance.next(3,-1)==-1 && TeamBalance.next(-3,0)==0;
        for(int i=1;i<=8;i++)System.out.print(TeamBalance.adjustment(i)/1000.0+" ");
        System.out.println();
        for(int t=0;t<250;t++){
            int n=2+rand.nextInt(8),k=1+rand.nextInt(Math.min(8,n)),s=n/k;
            int[] r=rand.ints(n,50000,720000).toArray(),p=rand.ints(n,0,5).toArray(),w=rand.ints(n,-10,11).toArray();
            var out=TeamBalance.solve(r,w,p,k,rand);
            long min=brute(r,w,p,k,0,0,new long[k],new int[n],-1,s);
            verify(out,k);assert Math.round(out.minimum()*s*1000)==min;
            long target=min+s*Math.round(out.drawn()*1000);
            long cost=brute(r,w,p,k,0,0,new long[k],new int[n],target,s);
            assert Math.abs(Math.round(out.actual()*s*1000)-target)+1000L*s*Math.min(8,out.repeats())==cost;
        }
        for(int k=2;k<=8;k++)for(int n=1;n<=12;n++){
            int[] pts=new int[n];Arrays.fill(pts,30000);pts[0]=2000000;
            verify(TeamBalance.solve(pts,new int[n],new int[n],k,rand),k);
        }
        System.out.println("250 exhaustive comparisons and 84 extreme cases passed");
        int rounds=0,unproven=0,atLimit=0,diff=0,maxDiff=0;
        long slow=0;
        if(args.length>0)try(Scanner sc=new Scanner(new File(args[0]))){
            while(sc.hasNextInt()){
                int id=sc.nextInt(),k=sc.nextInt(),n=sc.nextInt();
                int[] r=new int[n],w=new int[n],p=new int[n];
                for(int i=0;i<n;i++){r[i]=sc.nextInt();w[i]=sc.nextInt();p[i]=sc.nextInt();}
                long begin=System.nanoTime();
                var out=TeamBalance.solve(r,w,p,k,rand);
                long time=System.nanoTime()-begin;
                slow=Math.max(slow,time);
                int[] count=new int[Math.min(k,n)];
                for(int c:out.team())count[c-1]++;
                Arrays.sort(count);assert count[0]>=1;
                verify(out,k);int delta=count[count.length-1]-count[0];
                if(delta>1)diff++;
                maxDiff=Math.max(delta,maxDiff);
                if(!out.exact())unproven++;
                if(!out.sampledAll())atLimit++;
                rounds++;
                if(!out.exact()||!out.sampledAll()||id==202||id==196||id==199)System.out.printf("#%d n=%d k=%d sizes=%s raw=%.3f selected=%.3f exact=%s all=%s %.2fms%n",id,n,k,Arrays.toString(count),out.minimum(),out.actual(),out.exact(),out.sampledAll(),time/1e6);
            }
        }
        System.out.printf("Replay %d / exact misses %d / secondary bounded %d / size diff>1 %d / max diff %d / slowest %.3f ms%n",rounds,unproven,atLimit,diff,maxDiff,slow/1e6);
        for(int n:new int[]{20,24,32,48,64}){
            int[] r=rand.ints(n,50000,720000).toArray();
            for(int k:new int[]{2,4,8}){
                long start=System.nanoTime();
                var o=TeamBalance.solve(r,new int[n],new int[n],k,rand);
                verify(o,k);assert Arrays.stream(o.team()).distinct().count()==k;
                System.out.printf("%d/%d exact=%s best=%.1f gap=%.1f %.1f ms%n",n,k,o.exact(),o.minimum(),o.actual(),(System.nanoTime()-start)/1e6);
            }
        }
    }
}
