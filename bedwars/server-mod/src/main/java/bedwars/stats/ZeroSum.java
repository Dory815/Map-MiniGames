package bedwars.stats;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

/** Final rating changes in thousandths. Only the enrolled roster participates. */
final class ZeroSum {
    private ZeroSum() {}

    static int[] settle(int[] before, long[] raw, String[] ids, int matchId, int floor) {
        int[] result = new int[raw.length];
        var free = new ArrayList<Integer>(raw.length);
        for (int i=0; i<raw.length; i++) free.add(i);
        free.sort(Comparator.comparing(i -> ids[i]));
        // total = raw changes of free players + actual changes of floor-bound players.
        long total = Arrays.stream(raw).sum();
        while (!free.isEmpty()) {
            int count = free.size();
            long shift = Math.floorDiv(total, count);
            int remainder = Math.floorMod(total, count);
            for (var it = free.iterator(); it.hasNext();) {
                int i = it.next();
                int minimum = Math.subtractExact(floor, before[i]);
                if (raw[i] - shift <= minimum) {
                    result[i] = minimum;
                    total += minimum - raw[i];
                    it.remove();
                }
            }
            // Recompute the mean after fixing players at the floor.
            if (free.size() != count) continue;
            // Rotate the extra thousandths by match ID, independent of team order.
            int first = Math.floorMod(matchId, count);
            for (int j=0; j<count; j++) {
                int i = free.get((first + j) % count);
                result[i] = Math.toIntExact(raw[i] - shift - (j < remainder ? 1 : 0));
            }
            break;
        }
        if (Arrays.stream(result).asLongStream().sum() != 0)
            throw new IllegalStateException("Bed Wars rating total changed");
        return result;
    }
}
