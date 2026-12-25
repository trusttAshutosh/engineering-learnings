import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Lesson 1. Many requests for one order: check-then-insert against claim-then-look. */
public class ClaimRace {
    record Row(long id, String orderId) {}

    static final int REQUESTS = 8;
    static final Map<Long, Row> table = new ConcurrentHashMap<>();
    static final AtomicLong ids = new AtomicLong();
    static final AtomicInteger providerCalls = new AtomicInteger();

    static void callProvider() {
        providerCalls.incrementAndGet();
        pause(50);
    }

    static long insert(String orderId) {
        long id = ids.incrementAndGet();
        table.put(id, new Row(id, orderId));
        return id;
    }

    static void naive(String orderId) {
        boolean exists = table.values().stream().anyMatch(r -> r.orderId().equals(orderId));
        if (!exists) {
            callProvider();
            insert(orderId);
        }
    }

    /** Insert first (this is the "commit"), then look for others. Whoever looks last sees the other row. */
    static void claimed(String orderId) {
        long mine = insert(orderId);
        boolean others = table.values().stream().anyMatch(r -> r.orderId().equals(orderId) && r.id() != mine);
        if (others) {
            table.remove(mine);
            return; // the caller is told "in progress, retry"
        }
        callProvider();
    }

    static int run(java.util.function.Consumer<String> handler) throws Exception {
        table.clear();
        providerCalls.set(0);
        CyclicBarrier start = new CyclicBarrier(REQUESTS);
        try (var pool = Executors.newFixedThreadPool(REQUESTS)) {
            for (int i = 0; i < REQUESTS; i++) {
                pool.submit(() -> { start.await(); handler.accept("order-7"); return null; });
            }
        }
        return providerCalls.get();
    }

    public static void main(String[] args) throws Exception {
        int naiveCalls = run(ClaimRace::naive);
        System.out.println("naive:   provider calls = " + naiveCalls + ", rows = " + table.size());
        check(naiveCalls > 1, "the race should show");

        int worst = 0, nobody = 0;
        for (int i = 0; i < 50; i++) {
            int calls = run(ClaimRace::claimed);
            worst = Math.max(worst, calls);
            if (calls == 0) nobody++;
        }
        System.out.println("claimed: most provider calls in 50 rounds = " + worst + ", rounds where all backed off = " + nobody);
        check(worst <= 1, "never two winners");
        // TRY: swap the two steps in claimed() (look, then insert) and run again.
    }

    static void pause(long ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }
    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
