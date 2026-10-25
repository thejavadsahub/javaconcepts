package systemdesign;

//Author @dsa.java.hub

/**
 * Connection pool: why opening a database connection for every request is slow.
 *
 * Opening a connection means a TCP handshake, TLS and a login: here 30 ms. The query itself takes 5 ms.
 * 20 requests arrive at the same moment. Without a pool every request pays 30 + 5 = 35 ms.
 * With a pool of K connections opened once at startup, a request only pays the 5 ms query, but if all
 * K connections are busy it must wait its turn, so a pool that is too small becomes the bottleneck.
 * The times are simulated so the result is the same on every machine.
 *
 * HikariCP (the default pool in Spring Boot) does exactly this: it opens maximumPoolSize connections
 * (default 10) and keeps them open, hands one out in microseconds, takes it back when you close() it,
 * and throws a timeout error if no connection frees up within connectionTimeout (default 30 s).
 */
public class ConnectionPoolDemo {

    static final int REQUESTS = 20;
    static final int OPEN_MILLIS = 30;
    static final int QUERY_MILLIS = 5;

    public static void main(String[] args) {
        int perRequest = OPEN_MILLIS + QUERY_MILLIS;
        System.out.println("No pool: every request opens its own connection");
        System.out.println("  connections opened: " + REQUESTS + " (" + REQUESTS * OPEN_MILLIS + " ms spent only on opening them)");
        System.out.printf("  every request takes %d ms (%d open + %d query)%n%n", perRequest, OPEN_MILLIS, QUERY_MILLIS);

        System.out.println("With a pool (connections opened once at startup, then reused):");
        for (int poolSize : new int[]{1, 5, 10, 20}) {
            int[] freeAt = new int[poolSize];                         // when each pooled connection becomes free
            int slowest = 0;
            int totalLatency = 0;
            for (int request = 0; request < REQUESTS; request++) {
                int connection = 0;                                   // take the connection that frees up first
                for (int c = 1; c < poolSize; c++) {
                    if (freeAt[c] < freeAt[connection]) connection = c;
                }
                freeAt[connection] += QUERY_MILLIS;                   // all requests arrived at t = 0, so latency = finish time
                totalLatency += freeAt[connection];
                slowest = Math.max(slowest, freeAt[connection]);
            }
            System.out.printf("  pool of %2d: connections opened %2d, average latency %5.1f ms, slowest %3d ms%s%n",
                    poolSize, poolSize, (double) totalLatency / REQUESTS, slowest,
                    poolSize == 1 ? "   <- one connection is a queue" : "");
        }
        System.out.println("rule of thumb: a small pool (about 10) is usually enough; a huge pool just moves the queue into the database");
    }
}
