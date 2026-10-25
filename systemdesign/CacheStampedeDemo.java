package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Cache stampede (thundering herd). A hot cache key expires exactly when a sale starts, so 100
 * requests arrive at the same moment, all see "cache empty", and all ask the database for the same row.
 * Request coalescing (also called single-flight) lets ONE request load the value while the others
 * wait for its answer, so the database is hit once.
 */
public class CacheStampedeDemo {

    static final int REQUESTS = 100;
    static final long DATABASE_MILLIS = 200;                          // how long one database query takes

    static final Map<String, String> cache = new ConcurrentHashMap<>();
    static final Map<String, CompletableFuture<String>> inFlight = new ConcurrentHashMap<>();
    static final AtomicInteger databaseHits = new AtomicInteger();

    static String queryDatabase(String key) {
        databaseHits.incrementAndGet();
        try {
            Thread.sleep(DATABASE_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "details of " + key;
    }

    /** Every request that misses the cache goes to the database itself. */
    static String getWithoutCoalescing(String key) {
        String value = cache.get(key);
        if (value == null) {
            value = queryDatabase(key);
            cache.put(key, value);
        }
        return value;
    }

    /** The first request to miss becomes the leader and loads the value; the others wait for the leader. */
    static String getWithCoalescing(String key) {
        String value = cache.get(key);
        if (value != null) return value;

        CompletableFuture<String> mine = new CompletableFuture<>();
        CompletableFuture<String> leader = inFlight.putIfAbsent(key, mine);
        if (leader != null) {
            return leader.join();                                     // someone is already loading it: wait for that answer
        }
        try {
            value = cache.get(key);                                   // check again: the previous leader may have just finished
            if (value == null) {
                value = queryDatabase(key);
                cache.put(key, value);
            }
            mine.complete(value);
            return value;
        } finally {
            inFlight.remove(key);
        }
    }

    static void run(String label, boolean coalesce) throws InterruptedException {
        cache.clear();                                                // the key just expired
        databaseHits.set(0);
        CountDownLatch saleStarts = new CountDownLatch(1);
        List<Thread> requests = new ArrayList<>();
        for (int i = 0; i < REQUESTS; i++) {
            Thread request = new Thread(() -> {
                try {
                    saleStarts.await();
                } catch (InterruptedException e) {
                    return;
                }
                if (coalesce) getWithCoalescing("product:iphone");
                else getWithoutCoalescing("product:iphone");
            });
            requests.add(request);
            request.start();
        }
        long start = System.nanoTime();
        saleStarts.countDown();                                       // the sale starts: all requests run at once
        for (Thread request : requests) request.join();
        long millis = (System.nanoTime() - start) / 1_000_000;
        System.out.println(label + ": " + REQUESTS + " requests -> database hits = " + databaseHits.get()
                + " (all requests answered in about " + (millis / 100) * 100 + " ms)");
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("The cache key expires at the moment the sale starts, and " + REQUESTS + " requests arrive together.");
        run("without coalescing", false);
        run("with coalescing   ", true);
    }
}
