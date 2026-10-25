package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;

/**
 * Cache write strategies on a shopping cart: write-through, write-back and write-around.
 *
 *  - Write-through: every write goes to the cache AND the database before the user gets an answer.
 *    Always consistent, but every write pays for two stores.
 *  - Write-back: the write goes to the cache only; the database is updated later in batches.
 *    Very fast, but for a while the cache and the database disagree, and a crash loses the unsaved writes.
 *  - Write-around: the write goes straight to the database and skips the cache. The cache keeps
 *    serving the old cart until the entry expires.
 */
public class CacheWriteStrategies {

    static String show(List<String> items) {
        return items.size() + " " + items;
    }

    static void line(String action, List<String> cache, List<String> db, String note) {
        System.out.printf("  %-14s cache says %-26s DB says %-26s %s%n", action, show(cache), show(db), note);
    }

    static void writeThrough(String[] items) {
        System.out.println("Write-through (cache and DB written together):");
        List<String> cache = new ArrayList<>();
        List<String> db = new ArrayList<>();
        for (String item : items) {
            cache.add(item);
            db.add(item);
            line("add " + item, cache, db, "same");
        }
    }

    static void writeBack(String[] items) {
        System.out.println("Write-back (cache first, DB flushed every 2 writes):");
        List<String> cache = new ArrayList<>();
        List<String> db = new ArrayList<>();
        int unsaved = 0;
        for (String item : items) {
            cache.add(item);
            unsaved++;
            if (unsaved == 2) {
                db.clear();
                db.addAll(cache);                                  // the batch flush
                unsaved = 0;
                line("add " + item, cache, db, "flushed, same");
            } else {
                String note = db.size() == cache.size() ? "same" : "<- the cache is ahead of the DB";
                line("add " + item, cache, db, note);
            }
        }
        System.out.println("  server crashes before the next flush: the cache is gone, only the DB survives");
        List<String> recovered = new ArrayList<>(db);
        line("after restart", recovered, db, "the last write (" + items[items.length - 1] + ") is lost");
    }

    static void writeAround(String[] items) {
        System.out.println("Write-around (DB only, the cache is skipped):");
        List<String> cache = new ArrayList<>(List.of(items[0]));  // the cart was cached when it had one item
        List<String> db = new ArrayList<>(List.of(items[0]));
        line("cart cached", cache, db, "same");
        for (int i = 1; i < items.length; i++) {
            db.add(items[i]);                                      // the cache is NOT touched
            line("add " + items[i], cache, db, "<- the cache is stale until it expires");
        }
        cache.clear();                                             // the cache entry expires
        cache.addAll(db);                                          // the next read misses and reloads from the DB
        line("cache expires", cache, db, "reloaded, same again");
    }

    public static void main(String[] args) {
        String[] items = {"phone", "case", "charger"};
        writeThrough(items);
        System.out.println();
        writeBack(items);
        System.out.println();
        writeAround(items);
    }
}
