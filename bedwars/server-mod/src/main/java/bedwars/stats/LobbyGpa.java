package bedwars.stats;

import java.math.BigDecimal;
import java.util.List;

/** Display only. All inputs are original rating thousandths, outputs are GPA hundredths. */
final class LobbyGpa {
    private LobbyGpa() {}
    private static final double MIN = 50, CENTER = 207, MAX = 700;
    private static final double RANGE = MAX - CENTER;
    // Fixed calibration from the 30 profiles on 12/14. No live rank or player count input.
    private static final double FAST = 0.2 / -Math.expm1(-RANGE / 60);
    private static final double SLOW = 0.6 / -Math.expm1(-RANGE / 300);
    private static final double SLOPE = FAST / 60 + SLOW / 300;
    private static final double LOW = (3.50 - SLOPE * (CENTER - MIN)) / tail(CENTER - MIN);
    private static double tail(double gap) {
        return Math.expm1(gap / 18) - gap / 18;
    }
    static int hundredths(long milli) {
        if (milli >= 700_000) return 430;
        if (milli <= 50_000) return 0;
        double x = milli / 1000.0 - CENTER;
        // Both branches have the same value and derivative at CENTER.
        double value = x < 0 ? 3.50 + SLOPE * x - LOW * tail(-x)
                : 3.50 - FAST * Math.expm1(-x / 60) - SLOW * Math.expm1(-x / 300);
        // Reserve displayed 4.30 for a genuine rating of at least 700.
        return Math.clamp(Math.round(value * 100), 0, 429);
    }
    static String format(int hundredths) {
        return BigDecimal.valueOf(hundredths, 2).toPlainString();
    }
    static String change(int milli, Integer delta) {
        if (delta == null) return "—";
        int diff = hundredths(milli) - hundredths((long)milli - delta);
        return (diff > 0 ? "+" : "") + format(diff);
    }
    private record Band(int minimum, String label) {}
    private static final List<Band> BANDS = List.of(
        new Band(400,"A+"), new Band(370,"A"), new Band(340,"A-"),
        new Band(310,"B+"), new Band(290,"B"), new Band(270,"B-"),
        new Band(240,"C+"), new Band(200,"C"), new Band(170,"C-"),
        new Band(100,"D"), new Band(0,"F"));
    static String grade(int hundredths) {
        for (var band : BANDS) if (hundredths >= band.minimum()) return band.label();
        return "F";
    }
}
