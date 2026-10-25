package concurrency;

//Author @dsa.java.hub
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * CompletableFuture: 3 independent calls of about 1 second each, one after another vs all at once.
 * Sequential time is the SUM of the calls, parallel time is the LONGEST call.
 * (Think of a page that needs a user, their orders and recommendations from 3 different services.)
 * These are real timings, so the exact milliseconds change a little on each run.
 * A pool with 3 threads is created on purpose: it makes the result the same on every machine.
 */
public class CompletableFutureParallel {

    static String callService(String name) {
        try {
            Thread.sleep(1000);                                  // pretend this is a slow network call
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return name + " ok";
    }

    public static void main(String[] args) {
        long start = System.nanoTime();
        String user = callService("user");
        String orders = callService("orders");
        String recommendations = callService("recommendations");
        long sequential = (System.nanoTime() - start) / 1_000_000;
        System.out.println("sequential: " + user + ", " + orders + ", " + recommendations + " -> " + sequential + " ms");

        ExecutorService pool = Executors.newFixedThreadPool(3);
        try {
            start = System.nanoTime();
            CompletableFuture<String> userFuture = CompletableFuture.supplyAsync(() -> callService("user"), pool);
            CompletableFuture<String> ordersFuture = CompletableFuture.supplyAsync(() -> callService("orders"), pool);
            CompletableFuture<String> recommendationsFuture = CompletableFuture.supplyAsync(() -> callService("recommendations"), pool);
            CompletableFuture.allOf(userFuture, ordersFuture, recommendationsFuture).join();   // wait for all three
            long parallel = (System.nanoTime() - start) / 1_000_000;
            System.out.println("parallel:   " + userFuture.join() + ", " + ordersFuture.join() + ", "
                    + recommendationsFuture.join() + " -> " + parallel + " ms");
        } finally {
            pool.shutdown();
        }
    }
}
