package systemdesign;

//Author @dsa.java.hub
import java.util.List;

/**
 * What happens when you type flipkart.com and press Enter: the 6 stops of a request.
 * The milliseconds are simulated, illustrative numbers (real ones vary a lot), but the order of the
 * stops and the reason each one exists are how real systems work:
 *   DNS -> CDN -> load balancer -> app server -> cache -> database.
 * Two journeys: the very first visit (nothing is cached) and a repeat visit (caches are warm).
 */
public class UrlRequestJourney {

    record Stop(String name, String job) { }

    static final List<Stop> STOPS = List.of(
            new Stop("DNS", "turns flipkart.com into an IP address"),
            new Stop("CDN", "an edge server near you; serves cached files, forwards the rest"),
            new Stop("Load balancer", "picks one healthy app server"),
            new Stop("App server", "runs the Java code that builds the page"),
            new Stop("Cache", "keeps hot data in memory (Redis)"),
            new Stop("Database", "the source of truth, the slowest stop"));

    /** Simulated milliseconds per stop. -1 means the stop is skipped on that journey. */
    static final int[] FIRST_VISIT = {40, 20, 2, 25, 3, 30};
    static final int[] REPEAT_VISIT = {0, 20, 2, 25, 3, -1};      // DNS answer is remembered, cache hit skips the database

    static void journey(String title, int[] millis) {
        System.out.println(title);
        int total = 0;
        for (int i = 0; i < STOPS.size(); i++) {
            Stop stop = STOPS.get(i);
            if (millis[i] < 0) {
                System.out.printf("  %d. %-14s skipped (the cache already had the answer)%n", i + 1, stop.name());
                continue;
            }
            total += millis[i];
            System.out.printf("  %d. %-14s %3d ms   total %3d ms   %s%n", i + 1, stop.name(), millis[i], total, stop.job());
        }
        System.out.println("  => page ready after " + total + " ms");
    }

    public static void main(String[] args) {
        System.out.println("You type flipkart.com and press Enter.");
        journey("First visit, nothing cached (cache miss, so the database is asked):", FIRST_VISIT);
        System.out.println();
        journey("Repeat visit, everything warm (DNS remembered, cache hit):", REPEAT_VISIT);
    }
}
