package concurrency;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread pool vs new Thread() for every task.
 * 20,000 tiny tasks: one new Thread per task (20,000 threads are created and thrown away) against a
 * fixed pool of 3 threads that are created once and reused. The milliseconds differ per machine.
 * Round 0 includes JVM warm-up, round 1 shows the steady state.
 */
public class ThreadPoolDemo {

    static void tinyWork(AtomicLong total) {
        long sum = 0;
        for (int i = 0; i < 200; i++) sum += i;
        total.addAndGet(sum);
    }

    public static void main(String[] args) throws Exception {
        int tasks = 20_000;
        AtomicLong total = new AtomicLong();

        for (int round = 0; round < 2; round++) {
            // a new Thread for every task
            Set<String> threadNames = ConcurrentHashMap.newKeySet();
            long start = System.nanoTime();
            List<Thread> threads = new ArrayList<>();
            for (int i = 0; i < tasks; i++) {
                Thread thread = new Thread(() -> {
                    threadNames.add(Thread.currentThread().getName());
                    tinyWork(total);
                });
                thread.start();
                threads.add(thread);
            }
            for (Thread thread : threads) thread.join();
            long newThreadMillis = (System.nanoTime() - start) / 1_000_000;
            int threadsCreated = threadNames.size();

            // a pool of 3 reusable threads
            Set<String> poolThreadNames = ConcurrentHashMap.newKeySet();
            start = System.nanoTime();
            ExecutorService pool = Executors.newFixedThreadPool(3);
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < tasks; i++) {
                futures.add(pool.submit(() -> {
                    poolThreadNames.add(Thread.currentThread().getName());
                    tinyWork(total);
                }));
            }
            for (Future<?> future : futures) future.get();
            pool.shutdown();
            long poolMillis = (System.nanoTime() - start) / 1_000_000;

            System.out.printf("round %d: new Thread per task %d ms (%d threads created) | pool of 3: %d ms (%d threads)%n",
                    round, newThreadMillis, threadsCreated, poolMillis, poolThreadNames.size());
        }
    }
}
