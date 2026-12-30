package bedwars.stats;

public final class BedCreditTest {
    public static void main(String[] args) {
        for (int size=1;size<=64;size++) {
            for(int defenders=0;defenders<=size;defenders++) {
                int previous=500*Math.max(3*defenders,size);
                int changed=BedCredit.pointsMilli(defenders,size);
                if(2*changed!=3*previous) throw new AssertionError("Bed score mismatch");
            }
        }
        System.out.println("Verified 1.5x bed credit across team sizes 1..64.");
    }
}
