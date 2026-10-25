package systemdesign;

//Author @dsa.java.hub
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;

/**
 * Bloom filter for "is this username taken?".
 *
 * Each name sets 3 bits in a 16-bit array. If any of a new name's 3 bits is 0 the name is definitely
 * free. If all 3 are 1 the name MAYBE exists (another set of names could have flipped those bits),
 * so you still ask the database. A Bloom filter never gives a false "not taken", only false "maybe".
 */
public class BloomFilterDemo {

    static final int BITS = 16;
    static final int HASHES = 3;

    /** Double hashing: bit i = (h1 + i * h2) mod BITS. */
    static int[] positions(String name) {
        int h1 = name.hashCode();
        int h2 = (h1 >>> 16) | 1;
        int[] result = new int[HASHES];
        for (int i = 0; i < HASHES; i++) {
            result[i] = Math.floorMod(h1 + i * h2, BITS);
        }
        return result;
    }

    public static void main(String[] args) {
        String[] candidates = {"alex", "nakul", "priya", "rahul", "sara", "tom", "zara", "ivan", "mia", "leo", "omar",
                "kim", "ravi", "neha", "dev", "jay", "ali", "ben", "sam", "joe", "ana", "eva", "raj", "ola"};
        List<String> taken = List.of("nakul", "priya", "rahul");

        BitSet bits = new BitSet(BITS);
        for (String name : taken) {
            for (int position : positions(name)) bits.set(position);
            System.out.println("add " + name + " -> " + Arrays.toString(positions(name)));
        }
        System.out.println("bits: " + bits);

        for (String name : candidates) {
            if (taken.contains(name)) continue;
            int[] positions = positions(name);
            boolean maybe = true;
            for (int position : positions) maybe &= bits.get(position);
            System.out.println("query " + name + " " + Arrays.toString(positions)
                    + " -> " + (maybe ? "MAYBE (false positive)" : "definitely NOT"));
        }

        // How big must the filter be for 1% false positives?
        double falsePositiveRate = 0.01;
        double bitsPerItem = -Math.log(falsePositiveRate) / (Math.log(2) * Math.log(2));
        int hashes = (int) Math.round(bitsPerItem * Math.log(2));
        System.out.printf("1%% false positives: %.2f bits per item, k = %d; 1,000,000 usernames -> %.2f MB%n",
                bitsPerItem, hashes, bitsPerItem * 1e6 / 8 / 1e6);
    }
}
