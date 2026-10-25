package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Load balancer: round robin vs least connections.
 *
 * 12 requests arrive, one per second, for 3 servers. Every 3rd request is heavy (6 s of work),
 * the others are light (1 s). A server's "connections" are the requests it is still working on.
 */
public class LoadBalancerDemo {

    static final int SERVERS = 3;
    static final int[] WORK_SECONDS = {6, 1, 1, 6, 1, 1, 6, 1, 1, 6, 1, 1};

    static int leastConnections(int[] active) {
        int best = 0;
        for (int s = 1; s < SERVERS; s++) {
            if (active[s] < active[best]) best = s;      // ties go to the lower server number
        }
        return best;
    }

    static void simulate(String name, boolean roundRobin) {
        List<List<Integer>> finishTimes = new ArrayList<>();      // per server: when each of its requests ends
        for (int s = 0; s < SERVERS; s++) finishTimes.add(new ArrayList<>());
        int[] busySeconds = new int[SERVERS];
        int[] peak = new int[SERVERS];

        System.out.println(name);
        for (int request = 0; request < WORK_SECONDS.length; request++) {
            int now = request;                                    // one request arrives every second

            int[] active = new int[SERVERS];
            for (int s = 0; s < SERVERS; s++) {
                for (int finish : finishTimes.get(s)) {
                    if (finish > now) active[s]++;
                }
            }

            int chosen = roundRobin ? request % SERVERS : leastConnections(active);
            finishTimes.get(chosen).add(now + WORK_SECONDS[request]);
            busySeconds[chosen] += WORK_SECONDS[request];
            peak[chosen] = Math.max(peak[chosen], active[chosen] + 1);

            System.out.printf("  t=%2ds request %2d (%ds of work)  connections before %s -> S%d%n",
                    now, request + 1, WORK_SECONDS[request], Arrays.toString(active), chosen + 1);
        }
        System.out.println("  busy seconds per server: " + Arrays.toString(busySeconds));
        System.out.println("  peak connections per server: " + Arrays.toString(peak));
    }

    public static void main(String[] args) {
        simulate("Round robin (S1, S2, S3, S1, ... ignores how busy each server is)", true);
        System.out.println();
        simulate("Least connections (picks the server with the fewest active requests)", false);
    }
}
