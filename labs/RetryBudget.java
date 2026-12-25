import java.util.concurrent.*;

/** Lesson 5. A dependency that hangs: bounded waits, a retry, and a lock sized from the same numbers. */
public class RetryBudget {
    static final long WAIT_MS = 150, DELAY_MS = 50, MARGIN_MS = 50;
    static final int ATTEMPTS = 2;

    static long worstCaseMs() { return ATTEMPTS * WAIT_MS + (ATTEMPTS - 1) * DELAY_MS; }

    static String callWithRetry(Callable<String> remote, ExecutorService pool) throws Exception {
        for (int attempt = 1; ; attempt++) {
            Future<String> f = pool.submit(remote);
            try {
                return f.get(WAIT_MS, TimeUnit.MILLISECONDS);
            } catch (TimeoutException e) {          // only timeouts are retried; other errors go straight up
                f.cancel(true);
                if (attempt == ATTEMPTS) throw e;
                Thread.sleep(DELAY_MS);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        long lockTtl = worstCaseMs() + MARGIN_MS;
        System.out.println("worst case " + worstCaseMs() + " ms, lock TTL " + lockTtl + " ms");
        try (var pool = Executors.newCachedThreadPool()) {
            int[] calls = {0};
            String ok = callWithRetry(() -> {
                if (calls[0]++ == 0) Thread.sleep(10_000);   // the first connection is dead
                return "answer";
            }, pool);
            System.out.println("dead connection, then fine: " + ok + " after " + calls[0] + " calls");
            check(ok.equals("answer") && calls[0] == 2, "one retry should be enough");

            long start = System.nanoTime();
            boolean gaveUp = false;
            try {
                callWithRetry(() -> { Thread.sleep(10_000); return "never"; }, pool);
            } catch (TimeoutException e) { gaveUp = true; }
            long took = (System.nanoTime() - start) / 1_000_000;
            System.out.println("always hanging: gave up after " + took + " ms");
            check(gaveUp && took < 5_000, "the call must be bounded");
            check(lockTtl > worstCaseMs(), "the lock must outlive the work");
        }
        // TRY: set ATTEMPTS = 5. Would it still fit a caller that waits 600 ms?
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
