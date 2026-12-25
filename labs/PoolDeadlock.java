import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Study B. Each thread needs two connections at once, as with a nested new transaction. */
public class PoolDeadlock {
    static final int THREADS = 8, TIMEOUT_MS = 300;

    /** Returns how many threads failed to get their second connection. */
    static int run(int poolSize) throws Exception {
        Semaphore pool = new Semaphore(poolSize, true);
        CountDownLatch holdingFirst = new CountDownLatch(Math.min(THREADS, poolSize));
        AtomicInteger failed = new AtomicInteger();
        try (var threads = Executors.newFixedThreadPool(THREADS)) {
            for (int i = 0; i < THREADS; i++) {
                threads.submit(() -> {
                    pool.acquire();                                   // outer transaction
                    try {
                        holdingFirst.countDown();
                        holdingFirst.await();                         // worst case: all hold one
                        if (pool.tryAcquire(TIMEOUT_MS, TimeUnit.MILLISECONDS)) pool.release();   // inner transaction
                        else failed.incrementAndGet();
                    } finally {
                        pool.release();
                    }
                    return null;
                });
            }
        }
        return failed.get();
    }

    public static void main(String[] args) throws Exception {
        int minimum = THREADS * (2 - 1) + 1;
        int tooSmall = run(THREADS), enough = run(minimum);
        System.out.println("pool of " + THREADS + ": " + tooSmall + " of " + THREADS + " threads timed out");
        System.out.println("pool of " + minimum + ": " + enough + " timed out");
        check(tooSmall > 0 && enough == 0, "one extra connection breaks the deadlock");
        // TRY: change the code so each thread needs one connection. How small can the pool be now?
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
