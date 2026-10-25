package systemdesign;

//Author @dsa.java.hub
import java.util.Random;

/**
 * The 5 levels of caching between a user and the data: browser, CDN, app memory, Redis, DB buffer.
 * A request walks down the levels and stops at the first one that has the answer. The deeper it
 * goes, the slower it gets. The latencies are illustrative numbers and the hit rates are made up,
 * but the shape is real: most requests never reach the database.
 * A seeded Random makes the 10,000 simulated requests identical on every run.
 */
public class CachingLevels {

    record Level(String name, String whatItHolds, double answerMillis, double hitRate) { }

    static final Level[] LEVELS = {
            new Level("Browser cache", "files and responses stored on the user's device", 1, 0.40),
            new Level("CDN edge", "static files and pages near the user", 20, 0.50),
            new Level("App memory", "an in-process cache inside the Java server", 25, 0.40),
            new Level("Redis", "a shared in-memory cache for every server", 30, 0.60),
            new Level("DB buffer pool", "table pages the database keeps in RAM", 40, 0.80)};
    static final double DISK_MILLIS = 100;                    // nothing cached anywhere: read from disk

    public static void main(String[] args) {
        int requests = 10_000;
        int[] answeredAt = new int[LEVELS.length + 1];        // the last slot counts requests that reached the disk
        double totalMillis = 0;
        Random random = new Random(42);

        for (int i = 0; i < requests; i++) {
            int level = 0;
            while (level < LEVELS.length && random.nextDouble() >= LEVELS[level].hitRate()) {
                level++;                                      // miss: go one level deeper
            }
            answeredAt[level]++;
            totalMillis += level < LEVELS.length ? LEVELS[level].answerMillis() : DISK_MILLIS;
        }

        System.out.printf("%-3s %-15s %-9s %-16s %s%n", "#", "level", "latency", "answered here", "what it holds");
        for (int i = 0; i < LEVELS.length; i++) {
            Level level = LEVELS[i];
            System.out.printf("%-3d %-15s %4.0f ms   %,6d (%4.1f%%)   %s%n", i + 1, level.name(), level.answerMillis(),
                    answeredAt[i], 100.0 * answeredAt[i] / requests, level.whatItHolds());
        }
        System.out.printf("%-3s %-15s %4.0f ms   %,6d (%4.1f%%)   %s%n", "-", "Disk", DISK_MILLIS,
                answeredAt[LEVELS.length], 100.0 * answeredAt[LEVELS.length] / requests, "nothing cached: the slow path");
        System.out.printf("average latency with 5 cache levels: %.1f ms | with no caches: %.0f ms%n",
                totalMillis / requests, DISK_MILLIS);
    }
}
