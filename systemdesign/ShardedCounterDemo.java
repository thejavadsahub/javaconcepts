package systemdesign;

//Author @dsa.java.hub
import java.util.Arrays;

/**
 * Sharded counter: the likes of a viral reel.
 *
 * "UPDATE reels SET likes = likes + 1" locks the row, so one row can only absorb about 1,000
 * updates per second here (1 ms each). A viral reel gets 5,000 likes per second, so likes pile up
 * in a queue and users wait. A sharded counter spreads the likes over N rows (round robin), each
 * handling its own 1,000 per second, and the total is the SUM of the N rows.
 * Time is simulated in milliseconds, so the numbers are the same on every run.
 */
public class ShardedCounterDemo {

    static final int LIKES_PER_MILLISECOND = 5;                  // 5,000 likes per second
    static final int SECONDS = 5;

    static void simulate(int shards) {
        long[] stored = new long[shards];                        // the value in each shard row
        long[] waiting = new long[shards];                       // likes queued up for each shard row
        long nextShard = 0;

        for (int ms = 0; ms < SECONDS * 1000; ms++) {
            for (int like = 0; like < LIKES_PER_MILLISECOND; like++) {
                waiting[(int) (nextShard++ % shards)]++;         // a new like goes to the next shard
            }
            for (int s = 0; s < shards; s++) {
                if (waiting[s] > 0) {                            // each row finishes one update per millisecond
                    waiting[s]--;
                    stored[s]++;
                }
            }
        }

        long counted = Arrays.stream(stored).sum();
        long backlog = Arrays.stream(waiting).sum();
        long offered = (long) LIKES_PER_MILLISECOND * SECONDS * 1000;
        System.out.printf("%2d row%s: %,d likes arrived, %,d counted, %,d still waiting after %d s  (can absorb %,d per second)%s%n",
                shards, shards == 1 ? " " : "s", offered, counted, backlog, SECONDS, shards * 1000L,
                backlog > 0 ? "   <- the queue keeps growing" : "");
        if (shards > 1) {
            System.out.println("         total likes = sum of " + shards + " rows = " + counted + "  " + Arrays.toString(stored));
        }
    }

    public static void main(String[] args) {
        System.out.println("A viral reel: " + LIKES_PER_MILLISECOND * 1000 + " likes per second for " + SECONDS + " seconds");
        simulate(1);
        simulate(4);
        simulate(8);
    }
}
