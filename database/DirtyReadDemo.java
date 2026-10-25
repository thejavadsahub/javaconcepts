package database;

//Author @dsa.java.hub

/**
 * Transactions: dirty read vs READ COMMITTED.
 *
 * This is a plain-Java model of what a real SQLite run showed. An account holds 100.
 *   Tx A starts a deposit (balance = 500) but has not committed yet.
 *   Tx B reads the balance to decide whether an order of 400 can be paid.
 *   Then Tx A fails and rolls back.
 * Under READ UNCOMMITTED, Tx B sees A's uncommitted 500 (a "dirty read") and approves an order the
 * account could never pay. Under READ COMMITTED, Tx B only sees committed data (100) and declines it.
 * (In the SQLite run, READ UNCOMMITTED was shared-cache mode with read_uncommitted, READ COMMITTED was WAL mode.)
 */
public class DirtyReadDemo {

    enum Isolation { READ_UNCOMMITTED, READ_COMMITTED }

    /** One account with a committed balance and, while a transaction is open, an uncommitted one. */
    static class Account {
        int committedBalance = 100;
        Integer uncommittedBalance = null;                   // null = no open transaction has changed it

        void update(int newBalance) {
            uncommittedBalance = newBalance;                 // written, but not committed
        }

        void rollback() {
            uncommittedBalance = null;                       // the change is thrown away
        }

        int read(Isolation isolation) {
            if (isolation == Isolation.READ_UNCOMMITTED && uncommittedBalance != null) {
                return uncommittedBalance;                   // peeks at data that may still be rolled back
            }
            return committedBalance;
        }
    }

    static void run(Isolation isolation, String label) {
        Account account = new Account();
        System.out.println(label);

        account.update(500);
        System.out.println("  Tx A: UPDATE accounts SET balance = 500   (not committed yet)");

        int seen = account.read(isolation);
        String decision = seen >= 400 ? "APPROVED" : "DECLINED";
        System.out.println("  Tx B: SELECT balance -> " + seen + "   then: order of 400 -> " + decision);

        account.rollback();
        System.out.println("  Tx A: ROLLBACK   (the 500 never existed)");

        int finalBalance = account.read(isolation);
        System.out.println(label + ": Tx B saw " + seen + " -> order of 400 " + decision
                + "; after rollback balance = " + finalBalance);
    }

    public static void main(String[] args) {
        run(Isolation.READ_UNCOMMITTED, "READ UNCOMMITTED");
        run(Isolation.READ_COMMITTED, "READ COMMITTED (WAL)");
    }
}
