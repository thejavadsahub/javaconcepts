package concurrency;

//Author @dsa.java.hub
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * ReentrantLock vs synchronized when the lock is busy.
 * Thread A holds the lock for 500 ms. Thread B (main) wants it.
 *  - synchronized: B has no choice, it waits until A lets go, however long that takes.
 *  - ReentrantLock.tryLock(100 ms): B waits at most 100 ms, then gives up and can do something else.
 * ReentrantLock can also be interrupted while waiting and can be fair, which synchronized cannot.
 * The waits are real timings, so they differ by a few milliseconds per run.
 */
public class ReentrantLockVsSynchronized {

    static final Object MONITOR = new Object();
    static final ReentrantLock LOCK = new ReentrantLock();

    static Thread holder(Runnable holdTheLock, CountDownLatch lockIsHeld) {
        Thread thread = new Thread(holdTheLock);
        thread.start();
        try {
            lockIsHeld.await();                                  // do not continue until A really holds the lock
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return thread;
    }

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws Exception {
        CountDownLatch held = new CountDownLatch(1);
        Thread a = holder(() -> {
            synchronized (MONITOR) {
                held.countDown();
                sleep(500);
            }
        }, held);
        long start = System.nanoTime();
        synchronized (MONITOR) {                                 // B has to wait for A, however long it takes
            System.out.println("synchronized: got the lock after waiting " + (System.nanoTime() - start) / 1_000_000 + " ms");
        }
        a.join();

        CountDownLatch held2 = new CountDownLatch(1);
        Thread a2 = holder(() -> {
            LOCK.lock();
            try {
                held2.countDown();
                sleep(500);
            } finally {
                LOCK.unlock();
            }
        }, held2);
        start = System.nanoTime();
        boolean acquired = LOCK.tryLock(100, TimeUnit.MILLISECONDS);
        long waited = (System.nanoTime() - start) / 1_000_000;
        if (acquired) {
            LOCK.unlock();
            System.out.println("tryLock: got the lock after " + waited + " ms");
        } else {
            System.out.println("tryLock(100 ms): gave up after waiting " + waited + " ms -> B can do something else");
        }
        a2.join();
    }
}
