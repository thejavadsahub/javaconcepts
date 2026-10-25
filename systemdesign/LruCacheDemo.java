package systemdesign;

//Author @dsa.java.hub
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * LRU cache with a capacity of 4.
 * LinkedHashMap with accessOrder = true moves an entry to the end every time it is read or written,
 * so the first entry is always the least recently used one.
 */
public class LruCacheDemo {

    static final int CAPACITY = 4;

    public static void main(String[] args) {
        String[] evicted = {null};                       // remembers which key was just thrown out

        Map<String, String> cache = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                if (size() > CAPACITY) {
                    evicted[0] = eldest.getKey();
                    return true;
                }
                return false;
            }
        };

        for (String key : new String[]{"D", "B", "F", "E"}) {
            cache.put(key, "v" + key);                   // warm the cache (oldest first)
        }
        System.out.println("start  " + cache.keySet());

        String[] requests = {"C", "A", "E", "B", "C", "F", "D", "B", "E", "B", "F", "E"};
        int hits = 0;
        for (String key : requests) {
            evicted[0] = null;
            if (cache.get(key) != null) {
                hits++;
                System.out.println(key + " HIT          " + cache.keySet());
            } else {
                cache.put(key, "v" + key);               // miss: load it, and the oldest entry may be evicted
                System.out.println(key + " MISS evict " + evicted[0] + " " + cache.keySet());
            }
        }
        System.out.println("hits " + hits + "/" + requests.length + "  end " + cache.keySet());
    }
}
