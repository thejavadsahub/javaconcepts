package systemdesign;

//Author @dsa.java.hub

/**
 * One iPhone left, two buyers (A and B) at the same moment. Three ways the database can handle it.
 * The steps are written out in the order they happen, so the unlucky interleaving is easy to follow.
 *
 *  1) No protection: both read stock = 1, both write stock = 0 -> two orders for one phone (lost update).
 *  2) Optimistic locking: no lock, but every row has a version. UPDATE ... WHERE version = 1 only
 *     succeeds for the first writer; the second one sees 0 rows updated, retries and finds it sold out.
 *  3) Pessimistic locking: SELECT ... FOR UPDATE locks the row. The second buyer waits for the first
 *     to commit, then reads stock = 0.
 */
public class OptimisticVsPessimisticLocking {

    static class Row {
        int stock = 1;
        int version = 1;
        String lockedBy = null;
    }

    static int orders;

    static void lostUpdate() {
        System.out.println("1) No protection");
        Row row = new Row();
        orders = 0;
        int seenByA = row.stock;
        System.out.println("   A: SELECT stock            -> " + seenByA);
        int seenByB = row.stock;
        System.out.println("   B: SELECT stock            -> " + seenByB);
        row.stock = seenByA - 1;
        orders++;
        System.out.println("   A: UPDATE stock = 0, order placed (orders = " + orders + ")");
        row.stock = seenByB - 1;
        orders++;
        System.out.println("   B: UPDATE stock = 0, order placed (orders = " + orders + ")   <- B used a stale read");
        System.out.println("   result: orders = " + orders + " for 1 iPhone, stock = " + row.stock + "  (LOST UPDATE)");
    }

    static void optimistic() {
        System.out.println("2) Optimistic locking (version column)");
        Row row = new Row();
        orders = 0;
        int versionSeenByA = row.version;
        System.out.println("   A: SELECT stock, version   -> stock " + row.stock + ", version " + versionSeenByA);
        int versionSeenByB = row.version;
        System.out.println("   B: SELECT stock, version   -> stock " + row.stock + ", version " + versionSeenByB);

        if (row.version == versionSeenByA) {
            row.stock = 0;
            row.version++;
            orders++;
            System.out.println("   A: UPDATE ... SET stock = 0, version = 2 WHERE version = 1  -> 1 row updated, order placed");
        }
        if (row.version == versionSeenByB) {
            orders++;
        } else {
            System.out.println("   B: UPDATE ... SET stock = 0, version = 2 WHERE version = 1  -> 0 rows updated (version is now "
                    + row.version + "), B must retry");
            System.out.println("   B: SELECT stock, version   -> stock " + row.stock + ", version " + row.version + "  -> sold out, no order");
        }
        System.out.println("   result: orders = " + orders + ", stock = " + row.stock);
    }

    static void pessimistic() {
        System.out.println("3) Pessimistic locking (SELECT ... FOR UPDATE)");
        Row row = new Row();
        orders = 0;
        row.lockedBy = "A";
        System.out.println("   A: SELECT stock FOR UPDATE -> stock " + row.stock + ", row locked by A");
        System.out.println("   B: SELECT stock FOR UPDATE -> BLOCKED, the row is locked by " + row.lockedBy);
        row.stock = 0;
        orders++;
        System.out.println("   A: UPDATE stock = 0, COMMIT -> order placed, lock released");
        row.lockedBy = "B";
        System.out.println("   B: (unblocked)             -> stock " + row.stock + "  -> sold out, no order");
        row.lockedBy = null;
        System.out.println("   result: orders = " + orders + ", stock = " + row.stock);
    }

    public static void main(String[] args) {
        lostUpdate();
        System.out.println();
        optimistic();
        System.out.println();
        pessimistic();
    }
}
