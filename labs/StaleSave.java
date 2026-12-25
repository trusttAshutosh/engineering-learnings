import java.util.*;

/** Lesson 31. A slow request fails, and wipes out what another request saved. */
public class StaleSave {
    record Order(String status, String customerType) {}

    static Order row;                                        // the one row in our "database"

    /** ORM style: writes every column of the copy. */
    static void saveWholeCopy(Order copy) { row = copy; }

    /** UPDATE orders SET status = ? WHERE id = ? AND status = ? */
    static int updateStatus(String to, String expected) {
        if (!row.status().equals(expected)) return 0;
        row = new Order(to, row.customerType());
        return 1;
    }

    public static void main(String[] args) {
        // Bug: A loads, B saves, A fails late and saves its old copy.
        row = new Order("PENDING", null);
        Order copyOfA = row;
        row = new Order("PENDING", "NEW");                   // B commits the customer type
        saveWholeCopy(new Order("FAILED", copyOfA.customerType()));
        System.out.println("whole copy:   " + row);
        check(row.customerType() == null, "B's data is gone, and nobody was told");

        // Fix: A changes only what it knows about.
        row = new Order("PENDING", null);
        row = new Order("PENDING", "NEW");
        int changed = updateStatus("FAILED", "PENDING");
        System.out.println("one column:   " + row);
        check(changed == 1 && "NEW".equals(row.customerType()), "B's data survives");

        // And if B had already finished the order, A must not turn it into a failure.
        row = new Order("DONE", "NEW");
        changed = updateStatus("FAILED", "PENDING");
        System.out.println("already done: " + row + ", rows changed: " + changed);
        check(changed == 0 && row.status().equals("DONE"), "a finished order stays finished");
        // TRY: add a version number to Order and refuse a save whose version is old.
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
