package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Sharding: one database vs 3 shards chosen by user_id % 3, with the same stream of queries.
 *
 * 24 queries arrive every 14.4 s, one every 0.6 s. Each query takes 1.2 s. A database lets at most
 * 3 queries wait in line, then the next one times out. All times are in tenths of a second.
 */
public class ShardingSim {

    static final int ARRIVAL_GAP = 6;       // 0.6 s between queries
    static final int SERVICE_TIME = 12;     // 1.2 s per query
    static final int MAX_WAITING = 3;
    static final int CYCLE = 144;           // 14.4 s per cycle of 24 queries
    static final int CYCLES = 8;
    static final int[] USER_IDS = {1, 5, 9, 2, 6, 10, 3, 7, 11, 4, 8, 12};

    /** Returns how many of the 24 queries time out in each cycle. */
    static int[] timeoutsPerCycle(int shards, int networkDelay) {
        int[] freeAt = new int[shards];                         // when each shard can start its next query
        Arrays.fill(freeAt, Integer.MIN_VALUE);
        List<List<int[]>> accepted = new ArrayList<>();         // per shard: {arrived at, started at}
        for (int s = 0; s < shards; s++) accepted.add(new ArrayList<>());

        int[] timeouts = new int[CYCLES];
        for (int cycle = 0; cycle < CYCLES; cycle++) {
            for (int query = 0; query < 24; query++) {
                int arrives = cycle * CYCLE + query * ARRIVAL_GAP + networkDelay;
                int shard = USER_IDS[query % 12] % shards;      // user_id % number of shards

                int waiting = 0;
                for (int[] other : accepted.get(shard)) {
                    if (other[0] <= arrives && arrives < other[1]) waiting++;   // arrived, but not started yet
                }
                if (waiting >= MAX_WAITING) {
                    timeouts[cycle]++;
                    continue;
                }
                int startsAt = Math.max(arrives, freeAt[shard]);
                freeAt[shard] = startsAt + SERVICE_TIME;
                accepted.get(shard).add(new int[]{arrives, startsAt});
            }
        }
        return timeouts;
    }

    public static void main(String[] args) {
        System.out.println("1 database : timeouts per 24 queries = " + Arrays.toString(timeoutsPerCycle(1, 5)));
        System.out.println("3 shards   : timeouts per 24 queries = " + Arrays.toString(timeoutsPerCycle(3, 7)));

        for (int shard = 0; shard < 3; shard++) {
            StringBuilder users = new StringBuilder();
            for (int id = 1; id <= 12; id++) {
                if (id % 3 == shard) users.append(id).append(' ');
            }
            System.out.println("shard " + shard + " holds users " + users.toString().trim());
        }
    }
}
