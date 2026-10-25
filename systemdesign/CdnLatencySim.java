package systemdesign;

//Author @dsa.java.hub

/**
 * CDN: edge servers vs one origin. The round-trip times are illustrative numbers, not measurements.
 *
 * Users in 3 regions each make 4 requests inside one cache TTL window.
 * Without a CDN every request travels to the origin. With a CDN the first request per region misses
 * (user -> edge -> origin) and the other three are served by the nearby edge.
 */
public class CdnLatencySim {

    public static void main(String[] args) {
        String[] regions = {"Mumbai", "London", "Sydney"};
        int[] originRtt = {200, 80, 220};            // ms from each region to the origin
        int edgeRtt = 20;                            // ms from any user to the nearest edge
        int requestsPerRegion = 4;

        double totalWithoutCdn = 0;
        double totalWithCdn = 0;
        for (int i = 0; i < regions.length; i++) {
            int withoutCdn = requestsPerRegion * originRtt[i];
            int firstRequest = edgeRtt + originRtt[i];                         // cache miss: edge asks the origin
            int withCdn = firstRequest + (requestsPerRegion - 1) * edgeRtt;    // the other requests are edge hits
            totalWithoutCdn += withoutCdn;
            totalWithCdn += withCdn;
            System.out.printf("%-7s no CDN %d ms each | CDN miss %d ms, then hits %d ms%n",
                    regions[i], originRtt[i], firstRequest, edgeRtt);
        }

        int totalRequests = regions.length * requestsPerRegion;
        System.out.printf("average: no CDN %.1f ms, CDN %.1f ms; origin requests %d vs %d%n",
                totalWithoutCdn / totalRequests, totalWithCdn / totalRequests, totalRequests, regions.length);
    }
}
