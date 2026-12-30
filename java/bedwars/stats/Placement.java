package bedwars.stats;

/** V10. Inputs and results in thousandths. Round only the final opponent average. */
public final class Placement {
    private Placement() {}
    public static int[] scores(long[] sums, int[] sizes, int[] ends) {
        int teams = 0, players = 0;
        for (int size : sizes) if (size > 0) { teams++; players += size; }
        int[] scores = new int[sizes.length];
        if (teams < 2) return scores;
        long scale = 1000L * (players / teams);
        long divisor = scale * (teams - 1);
        for (int a = 1; a < sizes.length; a++) {
            if (sizes[a] == 0) continue;
            long total = 0;
            for (int b = 1; b < sizes.length; b++) {
                if (a == b || sizes[b] == 0) continue;
                // K=24, E=clamp(0.5 + (A-B)/400, 0.05, 0.95).
                long correction = Math.clamp(60L * (sums[a] - sums[b]), -10800L * scale, 10800L * scale);
                total += Integer.compare(ends[a], ends[b]) * 12000L * scale - correction;
            }
            scores[a] = Math.toIntExact(Long.signum(total) * ((Math.abs(total) + divisor / 2) / divisor));
        }
        return scores;
    }
}
