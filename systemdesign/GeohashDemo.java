package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Geohash: find the drivers near you without checking every driver.
 *
 * A geohash turns a (latitude, longitude) point into a short string such as "tdr1wb". Every extra
 * character narrows the area, and points that are close together share the same prefix. If drivers are
 * stored in a map keyed by their geohash, a search only needs to look at the user's cell and the 8 cells
 * around it instead of measuring the distance to every driver.
 * 10,000 simulated drivers around Bengaluru (seeded Random, so every run is the same).
 */
public class GeohashDemo {

    static final String BASE32 = "0123456789bcdefghjkmnpqrstuvwxyz";
    static final int PRECISION = 6;                              // 6 characters: a cell of about 1.2 km x 0.6 km

    record Driver(int id, double lat, double lon) { }

    /** Standard geohash: alternately halve the longitude and latitude ranges, 5 bits per character. */
    static String encode(double lat, double lon, int precision) {
        double latMin = -90, latMax = 90, lonMin = -180, lonMax = 180;
        StringBuilder hash = new StringBuilder();
        boolean longitudeBit = true;
        int bits = 0;
        int index = 0;
        while (hash.length() < precision) {
            if (longitudeBit) {
                double mid = (lonMin + lonMax) / 2;
                if (lon >= mid) { index = index * 2 + 1; lonMin = mid; } else { index = index * 2; lonMax = mid; }
            } else {
                double mid = (latMin + latMax) / 2;
                if (lat >= mid) { index = index * 2 + 1; latMin = mid; } else { index = index * 2; latMax = mid; }
            }
            longitudeBit = !longitudeBit;
            if (++bits == 5) {
                hash.append(BASE32.charAt(index));
                bits = 0;
                index = 0;
            }
        }
        return hash.toString();
    }

    static double kilometres(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLon / 2), 2);
        return 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    static List<Driver> nearest(List<Driver> candidates, double lat, double lon, int count) {
        return candidates.stream()
                .sorted(Comparator.comparingDouble(d -> kilometres(lat, lon, d.lat(), d.lon())))
                .limit(count).toList();
    }

    public static void main(String[] args) {
        Random random = new Random(42);
        List<Driver> drivers = new ArrayList<>();
        for (int id = 1; id <= 10_000; id++) {
            drivers.add(new Driver(id, 12.8216 + random.nextDouble() * 0.3, 77.4446 + random.nextDouble() * 0.3));
        }

        Map<String, List<Driver>> index = new HashMap<>();       // geohash cell -> drivers inside it
        for (Driver d : drivers) {
            index.computeIfAbsent(encode(d.lat(), d.lon(), PRECISION), k -> new ArrayList<>()).add(d);
        }

        double userLat = 12.9352;
        double userLon = 77.6245;
        int latBits = (5 * PRECISION) / 2;                       // longitude gets the first bit, so latitude gets the smaller half
        int lonBits = 5 * PRECISION - latBits;
        double cellHeight = 180.0 / Math.pow(2, latBits);
        double cellWidth = 360.0 / Math.pow(2, lonBits);

        List<String> cells = new ArrayList<>();                  // the user's cell and the 8 around it
        List<Driver> candidates = new ArrayList<>();
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                String cell = encode(userLat + dy * cellHeight, userLon + dx * cellWidth, PRECISION);
                cells.add(cell);
                candidates.addAll(index.getOrDefault(cell, List.of()));
            }
        }

        System.out.println(drivers.size() + " drivers in " + index.size() + " geohash cells (precision " + PRECISION + ")");
        System.out.println("user at (" + userLat + ", " + userLon + ") is in cell " + encode(userLat, userLon, PRECISION));
        System.out.println("cells searched (own cell + 8 neighbours): " + cells);
        System.out.printf("drivers measured WITHOUT geohash: %,d%n", drivers.size());
        System.out.printf("drivers measured WITH geohash:    %,d (%.1f%% of all drivers)%n",
                candidates.size(), 100.0 * candidates.size() / drivers.size());

        List<Driver> byGeohash = nearest(candidates, userLat, userLon, 3);
        List<Driver> byBruteForce = nearest(drivers, userLat, userLon, 3);
        for (Driver d : byGeohash) {
            System.out.printf("  nearest: driver #%d at %.2f km%n", d.id(), kilometres(userLat, userLon, d.lat(), d.lon()));
        }
        System.out.println("same 3 drivers as checking everyone: " + byGeohash.equals(byBruteForce));
    }
}
