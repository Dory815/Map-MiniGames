package bedwars.stats;

import java.util.Arrays;
import java.util.random.RandomGenerator;

/** No game state: all weights and differences are in thousandths. */
public final class TeamBalance {
    private TeamBalance() {}
    public static final int HEAD = 80_000, SIGMA = 8_000, MAX_SHIFT = 96_000;
    private static final int LIMIT = 1_500_000;
    public record Plan(int[] team, int[] baseline, double minimum, double drawn, double actual, int repeats, boolean exact, boolean sampledAll) {}

    // Missing a match does not break a streak. A draw resets it.
    public static int next(int previous, int outcome) {
        if (outcome == 0) return 0;
        return Integer.signum(previous) == outcome ? previous+outcome : outcome;
    }
    static int adjustment(int run) {
        int length = Math.min(6, Math.abs(run));
        if (length < 2) return 0;
        return Integer.signum(run) * Math.min(MAX_SHIFT, (int)Math.round(12000 * (Math.pow(1.7,length-1)-1)));
    }
    public static long power(int rating, int run) {
        // Keep a player worth at least one head, even after a long losing streak.
        return HEAD + Math.max(1L,(long)rating + adjustment(run));
    }

    public static Plan solve(int[] rating, int[] streak, int[] previous, int teams, RandomGenerator rng) {
        int n = rating.length;
        if (n == 0 || previous.length != n || streak.length != n || teams < 1 || teams > 8)
            throw new IllegalArgumentException("Invalid roster");
        int k = Math.min(n,teams);
        Integer[] order = new Integer[n];
        for (int i=0;i<n;i++) order[i]=i;
        shuffle(order,rng);
        Arrays.sort(order,(i,j)->Long.compare(power(rating[j],streak[j]),power(rating[i],streak[i])));
        Search s = new Search(n,k,rng);
        for (int i=0;i<n;i++) {
            int j=order[i];
            s.weight[i]=power(rating[j],streak[j]);
            s.old[i]=previous[j]>=1 && previous[j]<=8 ? previous[j] : 0;
            s.total+=s.weight[i];
        }
        s.search(0,0,0);
        int[] baseline=s.best.clone();
        boolean exact = !s.stopped || s.bestGap==0;
        long min=s.bestGap;
        // Noise is drawn only after finding the smallest spread. The absolute
        // Gaussian sets a target excess gap; repeats move candidates down the list.
        long noise=Math.min(3L*SIGMA, Math.round(Math.abs(rng.nextGaussian())*SIGMA));
        s.target=min+noise*s.scale;
        s.cost=s.target-min+s.penalty(s.repeats);
        s.second=true; s.nodes=0; s.stopped=false; s.ties=0;
        s.search(0,0,0);
        Integer[] colors=new Integer[k];
        for (int i=0;i<k;i++) colors[i]=i+1;
        shuffle(colors,rng);
        int[] out=new int[n];
        int[] initial=new int[n];
        for(int i=0;i<n;i++) {
            out[order[i]]=colors[s.best[i]];
            initial[order[i]]=colors[baseline[i]];
        }
        return new Plan(out,initial,min/(1000.0*s.scale),noise/1000.0,s.bestGap/(1000.0*s.scale),s.repeats,exact,!s.stopped);
    }
    private static void shuffle(Integer[] a, RandomGenerator rng) {
        for(int i=a.length-1;i>0;i--) {
            int j=rng.nextInt(i+1);
            Integer t=a[i]; a[i]=a[j]; a[j]=t;
        }
    }

    private static final class Search {
        final int n,k,scale;
        final RandomGenerator rng;
        final long[] weight,sums;
        final int[] old,choice,best,counts,sizes;
        final int[][] order;
        long total, target, bestGap=Long.MAX_VALUE, cost;
        int repeats,nodes,ties;
        boolean stopped,second;
        Search(int n,int k,RandomGenerator rng) {
            this.n=n; this.k=k; this.rng=rng; scale=n/k;
            old=new int[n]; weight=new long[n]; sums=new long[k];
            choice=new int[n]; best=new int[n]; counts=new int[9*k]; sizes=new int[k]; order=new int[n][k];
        }
        long penalty(int pairs) { return 1000L * scale * Math.min(pairs,8); }
        // Canonical team openings eliminate color permutations. Visit the
        // lightest team first, so a feasible greedy solution always comes first.
        void search(int i,int used,int pairs) {
            if(stopped || (!second && bestGap==0)) return;
            if(++nodes>(n>17 && k>2 ? LIMIT/6 : LIMIT)) {stopped=true; return;}
            if(i==n) {
                long lo=sums[0],hi=lo;
                for(int t=1;t<k;t++) {lo=Math.min(lo,sums[t]); hi=Math.max(hi,sums[t]);}
                long gap=hi-lo;
                if(second) {
                    long value=Math.abs(gap-target)+penalty(pairs);
                    if(value>cost) return;
                    if(value<cost) ties=0;
                    if(rng.nextInt(++ties)!=0) return;
                    cost=value;
                } else if(gap>=bestGap) return;
                System.arraycopy(choice,0,best,0,n);
                bestGap=gap; repeats=pairs;
                return;
            }
            // Every team needs scale players. Only n % k players can occupy
            // an extra seat. Apply this in both the optimum and sampling passes.
            int extras = 0;
            for (int size : sizes) if (size > scale) extras++;
            int first=(n-i==k-used)?used:0, last=Math.min(used+1,k);
            int[] list=order[i];
            int m=0;
            for(int t=first;t<last;t++){
                if (sizes[t] > scale || (sizes[t] == scale && extras == n%k)) continue;
                int j=m++;
                while(j>0 && sums[list[j-1]]>sums[t]) {list[j]=list[j-1];j--;}
                list[j]=t;
            }
            for(int a=0;a<m && !stopped;a++) {
                int t=list[a], slot=9*t+old[i];
                int repeat=pairs+(old[i]==0?0:counts[slot]);
                if(second && penalty(repeat)>cost) continue;
                long maxGap=second?target+cost-penalty(repeat):bestGap;
                long w=sums[t]+weight[i];
                // For final maximum M and spread D: total >= k*M - (k-1)*D.
                if(maxGap!=Long.MAX_VALUE && k*w>total+(k-1)*maxGap) continue;
                choice[i]=t; sums[t]=w; counts[slot]++; sizes[t]++;
                search(i+1,Math.max(used,t+1),repeat);
                sizes[t]--; counts[slot]--; sums[t]-=weight[i];
            }
        }
    }
}
