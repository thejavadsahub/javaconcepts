package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Distributed lock: the last item in stock and two servers that both try to sell it.
 *
 * Redis "SET key value NX" is modelled with ConcurrentHashMap.putIfAbsent (only one caller wins).
 * Releasing the lock is "delete only if the value is still mine", modelled with remove(key, value).
 */
public class DistributedLockDemo {

    static volatile int stock;                                          // the shared "database"
    static final AtomicInteger orders = new AtomicInteger();
    static final ConcurrentHashMap<String, String> redis = new ConcurrentHashMap<>();

    static boolean setNx(String key, String value) {
        return redis.putIfAbsent(key, value) == null;
    }

    static void deleteIfMine(String key, String value) {
        redis.remove(key, value);
    }

    static void sell(String server, boolean useLock, List<String> log) throws Exception {
        if (useLock) {
            while (!setNx("lock:item42", server)) {
                log.add(server + ": lock busy, wait");
                Thread.sleep(20);
            }
            log.add(server + ": got lock");
        }

        int seen = stock;                                               // read the stock...
        Thread.sleep(10);                                               // ...then spend some time (network, DB)
        if (seen > 0) {
            stock = seen - 1;
            orders.incrementAndGet();
            log.add(server + ": saw " + seen + ", SOLD");
        } else {
            log.add(server + ": saw 0, sold out");
        }

        if (useLock) deleteIfMine("lock:item42", server);
    }

    static void run(boolean useLock) throws Exception {
        stock = 1;
        orders.set(0);
        redis.clear();
        List<String> log = Collections.synchronizedList(new ArrayList<>());

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch startTogether = new CountDownLatch(1);
        for (String server : List.of("server-A", "server-B")) {
            pool.submit(() -> {
                startTogether.await();
                sell(server, useLock, log);
                return null;
            });
        }
        startTogether.countDown();
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println((useLock ? "WITH lock: " : "NO lock:   ") + "orders=" + orders + " for 1 item | " + log);
    }

    public static void main(String[] args) throws Exception {
        for (int i = 0; i < 3; i++) {
            run(false);
            run(true);
        }
    }
}
