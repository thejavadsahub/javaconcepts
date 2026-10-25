package systemdesign;

//Author @dsa.java.hub
import java.util.PriorityQueue;
import java.util.Random;

/**
 * Retry storm: fixed retries vs exponential backoff with jitter.
 *
 * A service that can accept 100 requests per second comes back after an outage, and 1,000 clients
 * all retry. With a FIXED delay (retry again after exactly 1 s) the clients stay in lockstep: the
 * same crowd hits the server every second and keeps it overloaded. With exponential backoff
 * (wait 2 s, then 4 s, then 8 s, 16 s ...) PLUS jitter (add a random extra of up to the same amount)
 * the retries spread out, so the load falls away. The random numbers are seeded, so every run prints the same table.
 */
public class RetryBackoffJitter {

    static final int CLIENTS = 1000;
    static final int CAPACITY_PER_SECOND = 100;
    static final int SECONDS_SHOWN = 20;
    static final double BASE_SECONDS = 2.0;                      // the first backoff step

    record Attempt(double time, int client, int number) { }

    static void simulate(String name, boolean backoffWithJitter) {
        Random random = new Random(7);
        int[] accepted = new int[1000];                              // accepted requests per second
        int[] requests = new int[1000];                              // all requests per second
        PriorityQueue<Attempt> queue = new PriorityQueue<>(
                (a, b) -> a.time() != b.time() ? Double.compare(a.time(), b.time()) : Integer.compare(a.client(), b.client()));
        for (int client = 0; client < CLIENTS; client++) queue.add(new Attempt(0, client, 1));

        int lastSecond = 0;
        int total = 0;
        while (!queue.isEmpty()) {
            Attempt attempt = queue.poll();
            int second = (int) attempt.time();
            requests[second]++;
            total++;
            lastSecond = Math.max(lastSecond, second);
            if (accepted[second] < CAPACITY_PER_SECOND) {
                accepted[second]++;                                  // served: this client is done
            } else {
                double wait;
                if (backoffWithJitter) {
                    double step = Math.min(30.0, BASE_SECONDS * Math.pow(2, attempt.number() - 1));   // backoff: 2 s, 4 s, 8 s ... up to 30 s
                    wait = step + random.nextDouble() * step;                            // jitter: a random time between 1x and 2x the step
                } else {
                    wait = 1.0;                                                          // fixed: always exactly 1 s
                }
                queue.add(new Attempt(attempt.time() + wait, attempt.client(), attempt.number() + 1));
            }
        }

        StringBuilder row = new StringBuilder();
        int peak = 0;
        for (int s = 0; s <= lastSecond; s++) peak = Math.max(peak, requests[s]);
        for (int s = 0; s < SECONDS_SHOWN; s++) row.append(String.format("%5d", requests[s]));
        System.out.println(name);
        System.out.println("  requests per second, t = 0.." + (SECONDS_SHOWN - 1) + " s:");
        System.out.println("  " + row);
        System.out.println("  peak " + peak + " req/s | total requests sent " + total
                + " | last client served at t = " + lastSecond + " s");
    }

    public static void main(String[] args) {
        System.out.println(CLIENTS + " clients retry after an outage; the server accepts " + CAPACITY_PER_SECOND + " requests per second.");
        simulate("Fixed 1 s retry:", false);
        simulate("Exponential backoff + jitter:", true);
    }
}
