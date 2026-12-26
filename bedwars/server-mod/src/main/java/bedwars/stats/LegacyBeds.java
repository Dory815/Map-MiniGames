package bedwars.stats;

import java.util.Arrays;
import java.util.TreeMap;
import java.util.HexFormat;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Properties;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

// Older rounds recorded only each player's number of beds. Known target events
// are bound to a fingerprint of the complete roster, teams and bed counts.
final class LegacyBeds {
    private static final Properties TARGETS = readTargets();
    private static Properties readTargets() {
        Properties targets = new Properties();
        try (var in = LegacyBeds.class.getResourceAsStream("/legacy-bed-targets.properties")) {
            if (in == null) throw new IllegalStateException("Missing archived bed target table");
            targets.load(in);
        } catch (java.io.IOException e) { throw new ExceptionInInitializerError(e); }
        return targets;
    }
    static String fingerprint(ListTag roster) {
        try {
            var hash = MessageDigest.getInstance("SHA-256");
            var buf = ByteBuffer.allocate(24);
            for (int i=0;i<roster.size();i++) {
                var p = roster.getCompoundOrEmpty(i);
                buf.clear();
                for (int v : p.getIntArray("uuid").orElseThrow()) buf.putInt(v);
                buf.putInt(p.getIntOr("team",0)).putInt(p.getIntOr("beds",0));
                hash.update(buf.array());
            }
            return HexFormat.of().formatHex(hash.digest());
        } catch (NoSuchAlgorithmException e) { throw new AssertionError(e); }
    }
    static int credit(CompoundTag player, ListTag roster, String fingerprint) {
        if (player.contains("bedKillCredit")) return player.getIntOr("bedKillCredit",0);
        int beds = player.getIntOr("beds",0);
        if (beds <= 0) return 0;
        var sizes = new TreeMap<Integer,Integer>();
        int own = player.getIntOr("team",0);
        for (int i=0;i<roster.size();i++) {
            int team = roster.getCompoundOrEmpty(i).getIntOr("team",0);
            if (team!=own && team>0) sizes.merge(team,1,Integer::sum);
        }
        var id = player.read("uuid",UUIDUtil.CODEC).orElseThrow();
        String targets = TARGETS.getProperty(fingerprint+"."+id);
        if (targets != null) {
            String[] teams = targets.split(",");
            if (teams.length != beds) throw new IllegalStateException("Invalid archived bed target count");
            return Arrays.stream(teams).mapToInt(t -> sizes.get(Integer.valueOf(t))*3/2).sum();
        }
        // A bed can break once. Smallest distinct opposing teams yield the
        // guaranteed minimum even for unknown targets in uneven multi-team rounds.
        return sizes.values().stream().sorted().limit(beds).mapToInt(n -> n*3/2).sum();
    }
}
