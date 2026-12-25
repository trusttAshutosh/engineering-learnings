import java.util.*;
import java.util.concurrent.*;

/** Lesson 38: one deposit may pay for one order only. Run: java labs/OneDeposit.java */
public class OneDeposit {
    record Deposit(String reference, int amount) {}
    record Order(String name, int amount) {}

    static final List<Deposit> STATEMENT = List.of(new Deposit("REF-1", 500));

    /** Bug: asks "does a deposit fit?" and never records that it was used. */
    static boolean paidNaive(Order o) {
        return STATEMENT.stream().anyMatch(d -> d.amount() == o.amount());
    }

    /** Stands in for a table with a UNIQUE column: putIfAbsent is the insert that can be refused. */
    static final ConcurrentMap<String, String> CLAIMS = new ConcurrentHashMap<>();

    static boolean paidWithClaim(Order o) {
        for (Deposit d : STATEMENT)
            if (d.amount() == o.amount() && CLAIMS.putIfAbsent(d.reference(), o.name()) == null) return true;
        return false;
    }

    /** Frees only a claim that is still owned by this order. */
    static void release(Order o) {
        for (Deposit d : STATEMENT) CLAIMS.remove(d.reference(), o.name());
    }

    static int paidAtOnce(List<Order> orders) throws Exception {
        CountDownLatch go = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(orders.size())) {
            List<Future<Boolean>> all = new ArrayList<>();
            for (Order o : orders) all.add(pool.submit(() -> { go.await(); return paidWithClaim(o); }));
            go.countDown();
            int paid = 0;
            for (Future<Boolean> f : all) if (f.get()) paid++;
            return paid;
        }
    }

    public static void main(String[] args) throws Exception {
        Order ana = new Order("Ana", 500), ben = new Order("Ben", 500);

        System.out.println("One deposit of 500, two orders of 500.");
        System.out.println("Without a claim: Ana paid=" + paidNaive(ana) + ", Ben paid=" + paidNaive(ben));
        check(paidNaive(ana) && paidNaive(ben), "the bug should show");

        for (int i = 0; i < 1000; i++) {
            CLAIMS.clear();
            check(paidAtOnce(List.of(ana, ben)) == 1, "exactly one order may win");
        }
        System.out.println("With a claim: one winner in each of 1000 races");

        CLAIMS.clear();
        check(paidWithClaim(ana) && !paidWithClaim(ben), "Ana holds the deposit");
        release(ben);
        check(!paidWithClaim(ben), "Ben cannot free Ana's deposit");
        release(ana);
        check(paidWithClaim(ana), "after a failed order the money can be used again");
        System.out.println("Released after a failed order: the next attempt is paid");
        // TRY: delete release(ana) and run again. What would the customer see?
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
