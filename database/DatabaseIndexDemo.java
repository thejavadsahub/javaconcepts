package database;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;

/**
 * Database index: full table scan vs B-tree lookup.
 *
 * The table has 1,000,000 rows. Without an index the database must read rows one by one.
 * A B-tree index keeps the ids sorted in pages of 100 entries, with a small tree of pages on top,
 * so a lookup reads one page per level: 3 pages for a million rows, however big the table is.
 * The cost: every INSERT or UPDATE must also update the index.
 */
public class DatabaseIndexDemo {

    static final int ROWS = 1_000_000;
    static final int PAGE_SIZE = 100;                        // entries per index page

    /** A static B-tree: levels.get(0) holds every key (the leaf pages), each higher level the first key of each page below. */
    static class BTreeIndex {
        final List<int[]> levels = new ArrayList<>();

        BTreeIndex(int[] sortedKeys) {
            int[] level = sortedKeys;
            levels.add(level);
            while (level.length > PAGE_SIZE) {
                int[] parent = new int[(level.length + PAGE_SIZE - 1) / PAGE_SIZE];
                for (int page = 0; page < parent.length; page++) {
                    parent[page] = level[page * PAGE_SIZE];  // the smallest key stored in that child page
                }
                levels.add(parent);
                level = parent;
            }
        }

        /** Returns the number of pages read; 'found' tells whether the key exists. */
        int lookup(int key, boolean[] found) {
            int pagesRead = 0;
            int page = 0;                                    // start at the root page
            for (int level = levels.size() - 1; level >= 0; level--) {
                int[] keys = levels.get(level);
                int from = page * PAGE_SIZE;
                int to = Math.min(from + PAGE_SIZE, keys.length);
                pagesRead++;                                 // reading this page from disk

                int position = from;                         // the last entry in this page that is <= key
                for (int i = from; i < to && keys[i] <= key; i++) position = i;

                if (level == 0) {
                    found[0] = keys[position] == key;        // leaf page: is the exact id here?
                } else {
                    page = position;                         // the entry number is the child page number
                }
            }
            return pagesRead;
        }
    }

    public static void main(String[] args) {
        int[] ids = new int[ROWS];                           // the table: row i has id i + 1
        for (int i = 0; i < ROWS; i++) ids[i] = i + 1;
        BTreeIndex index = new BTreeIndex(ids.clone());

        System.out.printf("users table: %,d rows | index: %d keys per page -> pages per level: ", ROWS, PAGE_SIZE);
        for (int level = index.levels.size() - 1; level >= 0; level--) {
            int pages = (index.levels.get(level).length + PAGE_SIZE - 1) / PAGE_SIZE;
            System.out.printf("%,d%s", pages, level > 0 ? " -> " : "");
        }
        System.out.println(" (root -> leaf), height " + index.levels.size());

        int[] queries = {750_000, 1_000_001};
        for (int id : queries) {
            System.out.printf("%nSELECT * FROM users WHERE id = %,d%n", id);

            int rowsScanned = 0;                             // full table scan: read every row until a match
            boolean scanFound = false;
            for (int row : ids) {
                rowsScanned++;
                if (row == id) {
                    scanFound = true;
                    break;
                }
            }
            System.out.printf("  full scan : read %,d rows -> %s%n", rowsScanned, scanFound ? "found" : "not found");

            boolean[] found = new boolean[1];
            int pagesRead = index.lookup(id, found);
            System.out.printf("  B-tree    : read %d pages -> %s%n", pagesRead, found[0] ? "found" : "not found");
        }
    }
}
