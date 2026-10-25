package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;

/**
 * Offset pagination vs cursor (keyset) pagination.
 *
 * OFFSET:  SELECT ... ORDER BY id LIMIT 20 OFFSET 99980
 *          The database cannot jump to row 99,981, it has to walk past the first 99,980 rows. The deeper the page, the slower it gets.
 * CURSOR:  SELECT ... WHERE id > :lastSeenId ORDER BY id LIMIT 20
 *          An index finds :lastSeenId directly and reads only the next 20 rows, whatever page you are on.
 * Offset also breaks when rows are added between two page loads (duplicates), cursor does not.
 */
public class OffsetVsCursorPagination {

    static final int ROWS = 1_000_000;
    static final int PAGE_SIZE = 20;

    /** Rows the database reads for an offset query: all the skipped rows plus the page itself. */
    static int offsetRowsScanned(int page) {
        return (page - 1) * PAGE_SIZE + PAGE_SIZE;
    }

    /** Steps an index needs to find the cursor position (binary search over ids 1..ROWS). */
    static int indexSeekSteps(int lastSeenId) {
        int low = 1;
        int high = ROWS;
        int steps = 0;
        while (low < high) {
            int mid = low + (high - low) / 2;
            steps++;
            if (mid <= lastSeenId) low = mid + 1;
            else high = mid;
        }
        return steps;
    }

    static List<Integer> slice(List<Integer> feed, int from, int size) {
        return new ArrayList<>(feed.subList(Math.min(from, feed.size()), Math.min(from + size, feed.size())));
    }

    public static void main(String[] args) {
        System.out.printf("Table with %,d rows, page size %d%n", ROWS, PAGE_SIZE);
        for (int page : new int[]{1, 5000}) {
            int lastSeenId = (page - 1) * PAGE_SIZE;
            System.out.printf("  page %,5d | OFFSET scans %,7d rows | CURSOR scans %d rows (after an index seek of %d steps)%n",
                    page, offsetRowsScanned(page), PAGE_SIZE, indexSeekSteps(lastSeenId));
        }

        System.out.println();
        System.out.println("A news feed (newest first) with page size 10. Three new posts arrive between page 1 and page 2:");
        List<Integer> feed = new ArrayList<>();
        for (int id = 30; id >= 1; id--) feed.add(id);
        List<Integer> page1 = slice(feed, 0, 10);
        System.out.println("  page 1: " + page1);

        for (int newPost = 31; newPost <= 33; newPost++) feed.add(0, newPost);
        System.out.println("  page 2 by OFFSET 10 : " + slice(feed, 10, 10) + "   <- 23, 22, 21 shown twice");

        int cursor = page1.get(page1.size() - 1);                     // the last id the user saw
        List<Integer> byCursor = new ArrayList<>();
        for (int id : feed) {
            if (id < cursor && byCursor.size() < 10) byCursor.add(id);
        }
        System.out.println("  page 2 by CURSOR id < " + cursor + ": " + byCursor + "   <- no repeats, no gaps");
    }
}
