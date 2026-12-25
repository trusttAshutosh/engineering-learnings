import java.util.*;

/** Lesson 6. 100 rows, a partner that allows 20 per second. Uses a simulated clock, so it runs instantly. */
public class PacedBatch {
    static final int ROWS = 100, PER_SECOND = 20;

    /** Every row asks at time 0 and gives up after maxWait seconds. Returns the ids that were never checked. */
    static List<Integer> allAtOnce(int maxWaitSeconds) {
        List<Integer> rejected = new ArrayList<>();
        for (int id = 1; id <= ROWS; id++) {
            int permitAt = (id - 1) / PER_SECOND;    // second in which this row's permit is free
            if (permitAt > maxWaitSeconds) rejected.add(id);
        }
        return rejected;
    }

    /** One reader waits for each permit before it hands the row out. Returns the seconds needed. */
    static int paced(List<Integer> checked) {
        int second = 0, usedThisSecond = 0;
        for (int id = 1; id <= ROWS; id++) {
            if (usedThisSecond == PER_SECOND) { second++; usedThisSecond = 0; }
            usedThisSecond++;
            checked.add(id);
        }
        return second + 1;
    }

    public static void main(String[] args) {
        List<Integer> monday = allAtOnce(1), tuesday = allAtOnce(1);
        System.out.println("all at once: " + monday.size() + " rows rejected, ids " + monday.get(0) + ".." + monday.get(monday.size() - 1));
        System.out.println("same rows rejected the next day: " + monday.equals(tuesday));
        check(!monday.isEmpty() && monday.equals(tuesday), "the tail starves on every run");

        List<Integer> checked = new ArrayList<>();
        int seconds = paced(checked);
        System.out.println("paced: " + checked.size() + " rows checked in " + seconds + " s");
        check(checked.size() == ROWS && seconds == 5, "every row is checked at the allowed rate");
        // TRY: how long do 36,000 rows take? Does that fit an hourly schedule? And with 3 servers?
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
