package bedwars.runtime;

import java.util.Arrays;

public final class RoleWeightsTest {
    public static void main(String[] args) {
        if (!RoleWeightsTest.class.desiredAssertionStatus()) throw new IllegalStateException("Use -ea");
        int[] legacy={2,3,4};
        int[] migrated=Lobby.readWeights(legacy);
        assert Arrays.equals(migrated,new int[]{2,3,4,0});
        migrated[1]=0;
        assert Arrays.equals(legacy,new int[]{2,3,4});
        int[] now={2,3,4,1};
        assert Arrays.equals(now,Lobby.readWeights(now));
        assert Arrays.equals(new int[4],Lobby.readWeights(null));
        for (int[] bad:new int[][]{{1,2},{1,2,3,4,0},{1,0,-1},{1,0,0,-1},
                {0,0,11},{5,5,0,1},{Integer.MAX_VALUE,2,1,0}}) {
            assert Arrays.equals(new int[4],Lobby.readWeights(bad));
        }
        System.out.println("Legacy role migration and four-role inventory limits verified.");
    }
}
