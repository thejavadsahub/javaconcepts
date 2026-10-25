package systemdesign;

//Author @dsa.java.hub
import java.util.HashMap;
import java.util.Map;

/**
 * URL shortener end to end: a counter id becomes a short base62 code, and reads go through a cache.
 */
public class UrlShortener {

    static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    static String encode(long id) {
        StringBuilder code = new StringBuilder();
        do {
            code.append(ALPHABET.charAt((int) (id % 62)));
            id /= 62;
        } while (id > 0);
        return code.reverse().toString();
    }

    static long decode(String code) {
        long value = 0;
        for (char c : code.toCharArray()) value = value * 62 + ALPHABET.indexOf(c);
        return value;
    }

    public static void main(String[] args) {
        long counter = 1_000_000L;                                  // the next id from a database counter
        Map<String, String> database = new HashMap<>();
        Map<String, String> cache = new HashMap<>();

        String code = encode(counter);
        database.put(code, "https://example.com/blog/2026/10/system-design-url-shortener?utm_source=ig");
        System.out.println("id " + counter + " -> base62 '" + code + "' (decode back " + decode(code) + ")");

        for (int visit = 1; visit <= 2; visit++) {
            String longUrl = cache.get(code);
            String path;
            if (longUrl == null) {
                longUrl = database.get(code);                       // cache miss: read the database
                cache.put(code, longUrl);                           // and remember it for next time
                path = "cache MISS -> DB -> cache set -> 301";
            } else {
                path = "cache HIT -> 301";
            }
            System.out.println("GET /" + code + " visit " + visit + ": " + path);
        }
        System.out.printf("62^6 = %,d   62^7 = %,d%n", (long) Math.pow(62, 6), (long) Math.pow(62, 7));
    }
}
