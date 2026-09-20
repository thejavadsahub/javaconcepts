package concurrency;

//Author @dsa.java.hub
public class ConcurrentCollectionsIntro {

    public static void main(String[] args) throws InterruptedException {
        int threadCount = 4;
        int keysPerThread = 10_000;

        // A plain HashMap is NOT safe for concurrent modification: the result is undefined
        // (lost entries, corrupted internals). ConcurrentHashMap handles it for us.
        java.util.Map<Integer, String> map = new java.util.concurrent.ConcurrentHashMap<>();

        java.util.List<Thread> threads = new java.util.ArrayList<>();
        for (int t = 0; t < threadCount; t++) {
            int start = t * keysPerThread;
            Thread thread = new Thread(() -> {
                for (int key = start; key < start + keysPerThread; key++) {
                    map.put(key, "value-" + key);
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("Threads:       " + threadCount + " (each inserting " + keysPerThread + " keys)");
        System.out.println("Expected size: " + (threadCount * keysPerThread));
        System.out.println("Actual size:   " + map.size());
    }
}
