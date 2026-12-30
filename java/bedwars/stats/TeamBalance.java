package bedwars.stats;

import java.util.Arrays;
import java.util.random.RandomGenerator;

/** Pure matchmaker. All arithmetic inside the search uses thousandths of a point. */
public final class TeamBalance {
    private TeamBalance() {}
    // Keep the on-disk order stable: resources, combat, beds, defense.
    public static final int ROLES = 4;
    private static final int DIMENSIONS = 1 + ROLES;
    public static final int HEAD = 80_000, SIGMA = 8_000, MAX_SHIFT = 96_000;
    public record Plan(int[] team, int[] baseline, double minimum, double drawn, double actual,
                       int repeats, boolean exact, boolean sampledAll, double[] gaps) {}

    public static int next(int previous, int outcome) {
        if (outcome == 0) return 0;
        return Integer.signum(previous) == outcome ? previous+outcome : outcome;
    }
    static int adjustment(int run) {
        int length = (int)Math.min(6, Math.abs((long)run));
        if (length < 2) return 0;
        return Integer.signum(run) * Math.min(MAX_SHIFT, (int)Math.round(12000 * (Math.pow(1.7,length-1)-1)));
    }
    public static long power(int rating, int run) {
        return HEAD + Math.max(1L,(long)rating + adjustment(run));
    }

    // 先修正玩家总分，再按实际投入分配。80 分人数补偿只参与总战力比较。
    // 最大余数法保留每个千分位。未投入时四项均分，不消耗未分配的铁粒。
    public static long[] split(int rating, int run, int[] weights) {
        if (weights.length != ROLES) throw new IllegalArgumentException("Expected four role weights");
        long slots=0;
        for (int weight:weights) {
            if (weight<0) throw new IllegalArgumentException("Negative role weight");
            slots+=weight;
        }
        boolean uniform=slots==0;
        if (uniform) slots=ROLES;
        long points=power(rating,run)-HEAD, left=points;
        long[] parts=new long[ROLES], remainder=new long[ROLES];
        for (int d=0;d<ROLES;d++) {
            long product=points*(uniform?1:weights[d]);
            parts[d]=product/slots;
            remainder[d]=product%slots;
            left-=parts[d];
        }
        while (left-- > 0) {
            int d=0;
            for (int j=1;j<ROLES;j++) if (remainder[j]>remainder[d]) d=j;
            parts[d]++;
            remainder[d]=-1;
        }
        return parts;
    }

    public static Plan solve(int[] rating, int[] streak, int[] previous, int teams, RandomGenerator rng) {
        return solve(rating,streak,previous,new int[rating.length][ROLES],teams,rng);
    }
    public static Plan solve(int[] rating, int[] streak, int[] previous, int[][] weights, int teams,
                             RandomGenerator rng) {
        int n=rating.length;
        if (n==0 || previous.length!=n || streak.length!=n || weights.length!=n || teams<1 || teams>8)
            throw new IllegalArgumentException("Invalid roster");
        int k=Math.min(n,teams);
        Search s=new Search(n,k,rng);
        for (int i=0;i<n;i++) {
            s.value[i][0]=power(rating[i],streak[i]);
            System.arraycopy(split(rating[i],streak[i],weights[i]),0,s.value[i],1,ROLES);
            s.old[i]=previous[i]>=1 && previous[i]<=8 ? previous[i] : 0;
        }

        // 小规模穷举全部无色分组。大规模从多个均分初始解出发，避免深搜被固定前缀截断。
        boolean enumerate = k==1 || k==n || n<=10 || (k==2 && n<=18);
        if (enumerate) s.enumerate(0,0,0);
        else s.refine();
        int[] baseline=s.best.clone();
        long min=s.bestGap;
        long noise=Math.min(3L*SIGMA,Math.round(Math.abs(rng.nextGaussian())*SIGMA));
        s.target=min+noise*2*s.scale;
        s.second=true;
        s.bestCost=s.cost(min,s.bestPairs);
        s.ties=0;
        if (enumerate) s.enumerate(0,0,0);
        else s.refine();

        int[] colors=new int[k];
        for (int i=0;i<k;i++) colors[i]=i+1;
        shuffle(colors,rng);
        s.load(s.best);
        double[] gaps=new double[DIMENSIONS];
        for (int d=0;d<DIMENSIONS;d++) gaps[d]=s.range(d)/(1000.0*s.scale);
        int[] team=new int[n];
        for (int i=0;i<n;i++) {
            team[i]=colors[s.best[i]];
            baseline[i]=colors[baseline[i]];
        }
        return new Plan(team,baseline,min/(2000.0*s.scale),noise/1000.0,s.bestGap/(2000.0*s.scale),
                s.bestPairs,enumerate || min==0,enumerate,gaps);
    }

    private static void shuffle(int[] a, RandomGenerator rng) {
        for (int i=a.length-1;i>0;i--) {
            int j=rng.nextInt(i+1), t=a[i];
            a[i]=a[j]; a[j]=t;
        }
    }

    private static final class Search {
        final int n,k,scale;
        final RandomGenerator rng;
        final long[][] value, sums;
        final int[] old,choice,best,counts,sizes;
        long target, bestGap=Long.MAX_VALUE, bestCost=Long.MAX_VALUE;
        int pairs,bestPairs,ties;
        boolean second;
        Search(int n,int k,RandomGenerator rng) {
            this.n=n; this.k=k; this.rng=rng; scale=n/k;
            old=new int[n]; value=new long[n][DIMENSIONS]; sums=new long[k][DIMENSIONS];
            choice=new int[n]; best=new int[n]; counts=new int[9*k]; sizes=new int[k];
        }
        long range(int d) {
            long low=sums[0][d], high=low;
            for (int t=1;t<k;t++) {
                long v=sums[t][d];
                low=Math.min(low,v); high=Math.max(high,v);
            }
            return high-low;
        }
        // 总战力和四个模块各自取最大队与最小队之差。存双倍值，避免半千分位舍入；
        // 当人数、分配比例均相同时，忽略千分位舍入后五项极差之和为原总分差的两倍。
        long gap() {
            long sum=0;
            for(int d=0;d<DIMENSIONS;d++) sum+=range(d);
            return sum;
        }
        long cost(long gap,int repeats) {
            return second ? Math.abs(gap-target)+2000L*scale*Math.min(repeats,8) : gap;
        }
        void consider(long gap) {
            long candidate=cost(gap,pairs);
            if (candidate>bestCost) return;
            if (candidate<bestCost) ties=0;
            if (rng.nextInt(++ties)!=0) return;
            System.arraycopy(choice,0,best,0,n);
            bestGap=gap; bestPairs=pairs; bestCost=candidate;
        }
        void add(int i,int t) {
            choice[i]=t;
            sizes[t]++;
            if (old[i]!=0) pairs+=counts[9*t+old[i]]++;
            for (int d=0;d<DIMENSIONS;d++) sums[t][d]+=value[i][d];
        }
        void remove(int i,int t) {
            sizes[t]--;
            if (old[i]!=0) pairs-=--counts[9*t+old[i]];
            for (int d=0;d<DIMENSIONS;d++) sums[t][d]-=value[i][d];
        }
        void load(int[] assignment) {
            Arrays.fill(sizes,0);
            Arrays.fill(counts,0);
            for (long[] sum:sums) Arrays.fill(sum,0);
            pairs=0;
            for (int i=0;i<n;i++) add(i,assignment[i]);
        }
        // 队伍按第一次出现的顺序编号，消除颜色排列造成的重复。
        void enumerate(int i,int used,int extras) {
            if (i==n) { consider(gap()); return; }
            for (int t=0;t<Math.min(used+1,k);t++) {
                boolean extra=sizes[t]==scale;
                if (sizes[t]>scale || (extra && extras==n%k)) continue;
                add(i,t);
                enumerate(i+1,Math.max(used,t+1),extras+(extra?1:0));
                remove(i,t);
            }
        }
        // 交换两队中的玩家，或从人数多一人的队移动一人。两种操作都保持人数约束。
        void exchange(int i,int j,int t) {
            int from=choice[i];
            remove(i,from);
            if (j>=0) { remove(j,t); add(j,from); }
            add(i,t);
        }
        int fromIndex,otherIndex,destination;
        long bestMove;
        double bestSpread;

        // 当多支队并列最大或最小时，单次交换不一定改变极差。此时以离均差
        // 平方和引导下一步。各维度总和固定，比较平方和即可。
        double dispersion() {
            double sum=0;
            for (long[] team:sums) for (long score:team) sum+=(double)score*score;
            return sum;
        }
        void tryMove(int i,int j,int t) {
            int from=choice[i];
            exchange(i,j,t);
            long candidate=cost(gap(),pairs);
            if (candidate<bestMove || (candidate==bestMove && dispersion()<bestSpread)) {
                bestMove=candidate;
                bestSpread=dispersion();
                fromIndex=i;
                otherIndex=j;
                destination=t;
            }
            exchange(i,j,from);
        }
        void refine() {
            int[] seed=new int[n];
            for (int i=0;i<n;i++) seed[i]=i%k;
            // 限制每轮尝试的邻域数量，避免大房间开局时主线程搜索过久。
            int remaining=32_000;
            for (int trial=0;trial<32 && remaining>0;trial++) {
                if (trial==0 && second) load(best);
                else { shuffle(seed,rng); load(seed); }
                long current=gap();
                consider(current);
                while (remaining>0) {
                    bestMove=cost(current,pairs);
                    bestSpread=dispersion();
                    fromIndex=-1;
                    for (int i=0;i<n && remaining>0;i++) {
                        int from=choice[i];
                        if (sizes[from]>scale) {
                            for (int t=0;t<k && remaining>0;t++) if (sizes[t]==scale) {
                                tryMove(i,-1,t);
                                remaining--;
                            }
                        }
                        for (int j=i+1;j<n && remaining>0;j++) if (choice[j]!=from) {
                            tryMove(i,j,choice[j]);
                            remaining--;
                        }
                    }
                    if (fromIndex<0) break;
                    exchange(fromIndex,otherIndex,destination);
                    current=gap();
                    consider(current);
                }
            }
        }
    }
}
