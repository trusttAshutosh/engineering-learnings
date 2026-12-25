import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;

/** Page D4. Two identical payments arrive together: search for a duplicate, or let a unique key decide. */
public class DoubleEntry {
    record Entry(String account, BigDecimal amount) {}

    final Map<String, BigDecimal> balances = new HashMap<>(Map.of(
            "wallet", new BigDecimal("500.00"), "merchant", BigDecimal.ZERO, "fees", BigDecimal.ZERO));
    final Set<String> references = ConcurrentHashMap.newKeySet();   // add() acts like a unique constraint
    final CyclicBarrier bothSearched = new CyclicBarrier(2);

    synchronized void post(List<Entry> entries) {                   // stands for locked balance rows
        BigDecimal sum = entries.stream().map(Entry::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sum.signum() != 0) throw new IllegalArgumentException("entries sum to " + sum);
        for (Entry e : entries) balances.merge(e.account(), e.amount(), BigDecimal::add);
    }

    static List<Entry> payment() {
        return List.of(new Entry("wallet", new BigDecimal("-100.00")),
                new Entry("merchant", new BigDecimal("98.00")), new Entry("fees", new BigDecimal("2.00")));
    }

    Void searchFirst(String ref) throws Exception {
        boolean found = references.contains(ref);
        bothSearched.await();                                       // both have searched, neither has saved
        if (!found) { references.add(ref); post(payment()); }
        return null;
    }

    Void uniqueKey(String ref) {
        if (references.add(ref)) post(payment());                   // exactly one caller gets true
        return null;
    }

    static BigDecimal walletAfterTwo(boolean unique) throws Exception {
        var ledger = new DoubleEntry();
        Callable<Void> call = () -> unique ? ledger.uniqueKey("PAY-1") : ledger.searchFirst("PAY-1");
        try (var threads = Executors.newFixedThreadPool(2)) {
            for (var f : threads.invokeAll(List.of(call, call))) f.get();
        }
        return ledger.balances.get("wallet");
    }

    public static void main(String[] args) throws Exception {
        BigDecimal searched = walletAfterTwo(false), unique = walletAfterTwo(true);
        System.out.println("search first: wallet " + searched + " (charged twice)");
        System.out.println("unique key:   wallet " + unique);
        check(searched.compareTo(new BigDecimal("300")) == 0, "both requests got through");
        check(unique.compareTo(new BigDecimal("400")) == 0, "charged once");

        try {
            new DoubleEntry().post(List.of(new Entry("wallet", new BigDecimal("-100.00")), new Entry("merchant", new BigDecimal("98.00"))));
            check(false, "must be refused");
        } catch (IllegalArgumentException e) {
            System.out.println("forgotten fee: refused, " + e.getMessage());
        }
        // TRY: write a reversal that brings all balances back without deleting anything.
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
