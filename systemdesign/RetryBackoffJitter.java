package systemdesign;

//Author @dsa.java.hub
import java.util.PriorityQueue;
import java.util.Random;

/**
 * Retry storm: fixed-interval retries vs exponential backoff with jitter.
 *
 * The server can handle 100 requests per second. Every request above that in the same second FAILS
 * (it times out) and the client has to retry. 1,000 clients all start at t = 0, so the first second is
 * a 10x overload for both strategies.
 *
 *  - Fixed interval: every failed client retries again exactly 1 s later. They stay in lockstep, so the
 *    same crowd arrives as one wave every second, and the server is overloaded in every one of those seconds.
 *  - Exponential backoff + jitter: the wait doubles after each failure (2 s, 4 s, 8 s ... up to 30 s) and a
 *    random extra of up to the same amount is added. The crowd spreads out, so far fewer requests hit the server
 *    in any one second and it gets time to recover.
 *
 * The numbers are computed by the simulation, not typed in. The random numbers are seeded, so the
 * table below is the same on every run. The last lines also show the result over 20 different seeds.
 * Honest note: backoff is NOT better at everything. Clients that wait longer finish later.
 */
public class RetryBackoffJitter {

    static final int CLIENTS = 1000;
    static final int CAPACITY_PER_SECOND = 100;
    static final int SECONDS_SHOWN = 20;
    static final double BASE_SECONDS = 2.0;                      // the first backoff step

    record Attempt(double time, int client, int number) { }

    record Result(int[] requestsPerSecond, int totalRequests, int failedRequests, int secondsOverCapacity,
                  int serverRecoveredAt, int lastClientServedAt, int peak) { }

    static Result simulate(boolean backoffWithJitter, long seed) {
        Random random = new Random(seed);
        int[] requests = new int[5000];                              // all requests that arrive in each second
        int[] served = new int[5000];                                // requests the server managed to handle in each second
        PriorityQueue<Attempt> queue = new PriorityQueue<>(
                (a, b) -> a.time() != b.time() ? Double.compare(a.time(), b.time()) : Integer.compare(a.client(), b.client()));
        for (int client = 0; client < CLIENTS; client++) queue.add(new Attempt(0, client, 1));

        int failed = 0;
        int total = 0;
        int lastSecond = 0;
        while (!queue.isEmpty()) {
            Attempt attempt = queue.poll();
            int second = (int) attempt.time();
            requests[second]++;
            total++;
            lastSecond = Math.max(lastSecond, second);
            if (served[second] < CAPACITY_PER_SECOND) {
                served[second]++;                                    // handled: this client is done
            } else {
                failed++;                                            // above capacity: the request fails and the client retries
                double wait;
                if (backoffWithJitter) {
                    double step = Math.min(30.0, BASE_SECONDS * Math.pow(2, attempt.number() - 1));
                    wait = step + random.nextDouble() * step;        // backoff, plus a random extra (jitter)
                } else {
                    wait = 1.0;                                      // fixed: always exactly 1 s
                }
                queue.add(new Attempt(attempt.time() + wait, attempt.client(), attempt.number() + 1));
            }
        }

        int secondsOver = 0;
        int lastOverloaded = -1;
        int peak = 0;
        for (int s = 0; s <= lastSecond; s++) {
            peak = Math.max(peak, requests[s]);
            if (requests[s] > CAPACITY_PER_SECOND) {
                secondsOver++;
                lastOverloaded = s;
            }
        }
        return new Result(requests, total, failed, secondsOver, lastOverloaded + 1, lastSecond, peak);
    }

    static void print(String name, Result r) {
        StringBuilder row = new StringBuilder();
        for (int s = 0; s < SECONDS_SHOWN; s++) row.append(String.format("%5d", r.requestsPerSecond()[s]));
        System.out.println(name);
        System.out.println("  requests per second, t = 0.." + (SECONDS_SHOWN - 1) + " s:");
        System.out.println("  " + row);
        System.out.println("  peak " + r.peak() + " req/s | requests sent " + r.totalRequests() + " | FAILED " + r.failedRequests());
        System.out.println("  seconds over capacity: " + r.secondsOverCapacity() + " | server no longer overloaded from t = "
                + r.serverRecoveredAt() + " s | last client served at t = " + r.lastClientServedAt() + " s");
    }

    static String winner(String metric, int fixed, int jitter, String lowerIs) {
        String result = fixed == jitter ? "tie" : (fixed < jitter ? "fixed" : "backoff + jitter");
        return String.format("  %-34s fixed %4d | backoff + jitter %4d -> %s%s", metric, fixed, jitter, result, lowerIs);
    }

    public static void main(String[] args) {
        System.out.println(CLIENTS + " clients, the server handles " + CAPACITY_PER_SECOND
                + " requests per second and fails everything above that.");
        Result fixed = simulate(false, 7);
        Result jitter = simulate(true, 7);
        print("Fixed 1 s retry:", fixed);
        print("Exponential backoff + jitter (seed 7):", jitter);

        System.out.println("Who wins which metric (lower is better):");
        System.out.println(winner("failed requests", fixed.failedRequests(), jitter.failedRequests(), ""));
        System.out.println(winner("total requests sent", fixed.totalRequests(), jitter.totalRequests(), ""));
        System.out.println(winner("seconds over capacity", fixed.secondsOverCapacity(), jitter.secondsOverCapacity(), ""));
        System.out.println(winner("server no longer overloaded (s)", fixed.serverRecoveredAt(), jitter.serverRecoveredAt(), ""));
        System.out.println(winner("last client served (seconds)", fixed.lastClientServedAt(), jitter.lastClientServedAt(), ""));

        int minFailed = Integer.MAX_VALUE, maxFailed = 0, minLast = Integer.MAX_VALUE, maxLast = 0;
        for (long seed = 1; seed <= 20; seed++) {
            Result r = simulate(true, seed);
            minFailed = Math.min(minFailed, r.failedRequests());
            maxFailed = Math.max(maxFailed, r.failedRequests());
            minLast = Math.min(minLast, r.lastClientServedAt());
            maxLast = Math.max(maxLast, r.lastClientServedAt());
        }
        System.out.println("Backoff + jitter over 20 random seeds: failed requests " + minFailed + ".." + maxFailed
                + ", last client served at t = " + minLast + ".." + maxLast + " s (fixed is always "
                + fixed.failedRequests() + " failed, last client at t = " + fixed.lastClientServedAt() + " s)");
    }
}
