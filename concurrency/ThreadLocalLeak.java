package concurrency;

//Author @dsa.java.hub
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * ThreadLocal leak on a reused pool thread.
 *
 * Web servers reuse threads from a pool. A ThreadLocal belongs to the THREAD, not to the request, so
 * whatever request A stored is still there when request B runs on the same thread afterwards. If B
 * does not set its own value, it reads A's data: user A's identity inside user B's request.
 * The fix is to call remove() in a finally block when the request ends.
 * A pool with ONE thread makes the reuse certain so the output is the same on every run.
 */
public class ThreadLocalLeak {

    static final ThreadLocal<String> CURRENT_USER = new ThreadLocal<>();

    /** Simulates a request: it may log in a user, then reads "who am I?". */
    static void handleRequest(String request, String loginAs, boolean cleanUp) {
        try {
            if (loginAs != null) CURRENT_USER.set(loginAs);
            System.out.println("  " + request + " on " + Thread.currentThread().getName() + ": current user = " + CURRENT_USER.get());
        } finally {
            if (cleanUp) CURRENT_USER.remove();                 // the fix: clear the thread's copy when the request is done
        }
    }

    static void scenario(String title, boolean cleanUp) throws Exception {
        System.out.println(title);
        ExecutorService pool = Executors.newFixedThreadPool(1);  // one thread, reused for every request
        try {
            Future<?> first = pool.submit(() -> handleRequest("request 1 (user A logs in)", "A", cleanUp));
            first.get();
            Future<?> second = pool.submit(() -> handleRequest("request 2 (anonymous visitor)", null, cleanUp));
            second.get();
        } finally {
            pool.shutdown();
        }
    }

    public static void main(String[] args) throws Exception {
        scenario("Without remove():", false);
        scenario("With remove() in finally:", true);
    }
}
