package systemdesign;

//Author @dsa.java.hub
import java.util.Map;
import java.util.TreeMap;

/**
 * Consistent hashing vs hash % N when a 4th server joins 3 existing ones.
 *
 * Servers and keys are placed on a ring of 360 positions. A key belongs to the first server
 * clockwise from its position, so a new server only takes keys from its neighbour.
 * With hash % N the divisor changes, so most keys change servers.
 */
public class ConsistentHashingDemo {

    // A..D are short labels for the hosts node1, node3, node5 and node16.
    // The ring position of a server is the hash of its host name.
    static final String[] LABELS = {"A", "B", "C", "D"};
    static final String[] HOSTS = {"node1", "node3", "node5", "node16"};

    static int position(String text) {
        int h = text.hashCode();
        h ^= h >>> 16;                                   // scramble the bits so positions spread out
        h *= 0x45d9f3b;
        h ^= h >>> 16;
        return Math.floorMod(h, 360);
    }

    static String owner(TreeMap<Integer, String> ring, int position) {
        Map.Entry<Integer, String> entry = ring.ceilingEntry(position);   // first server clockwise
        if (entry == null) entry = ring.firstEntry();                     // wrap around the ring
        return entry.getValue();
    }

    public static void main(String[] args) {
        TreeMap<Integer, String> ringBefore = new TreeMap<>();            // servers A, B, C
        TreeMap<Integer, String> ringAfter = new TreeMap<>();             // servers A, B, C, D
        for (int i = 0; i < 4; i++) {
            if (i < 3) ringBefore.put(position(HOSTS[i]), LABELS[i]);
            ringAfter.put(position(HOSTS[i]), LABELS[i]);
        }
        System.out.println("servers " + ringAfter);

        int movedOnRing = 0;
        int movedByModulo = 0;
        for (int i = 1; i <= 12; i++) {
            String key = "user" + i;
            int pos = position(key);

            String ring3 = owner(ringBefore, pos);
            String ring4 = owner(ringAfter, pos);
            String mod3 = LABELS[Math.floorMod(key.hashCode(), 3)];
            String mod4 = LABELS[Math.floorMod(key.hashCode(), 4)];

            if (!ring3.equals(ring4)) movedOnRing++;
            if (!mod3.equals(mod4)) movedByModulo++;
            System.out.println(key + " pos " + pos + " ring " + ring3 + "->" + ring4 + "  mod " + mod3 + "->" + mod4);
        }
        System.out.println("moved: ring " + movedOnRing + "/12, hash % N " + movedByModulo + "/12");
    }
}
