import java.util.Random;

/** Study D. A service is down and 1000 requests arrive. Fixed attempts against retries that must pay. */
public class RetryStorm {
    static final int REQUESTS = 1000, MAX_ATTEMPTS = 3, BUCKET = 500, COST = 5;

    /** Returns the calls that reach the service. down = every call fails; otherwise every 50th first try fails. */
    static int run(boolean withBucket, boolean down) {
        int calls = 0, tokens = BUCKET;
        for (int r = 1; r <= REQUESTS; r++) {
            for (int attempt = 1; ; attempt++) {
                calls++;
                boolean failed = down || (r % 50 == 0 && attempt == 1);
                if (!failed) {
                    // success returns what the last retry cost, or one token if there was no retry
                    tokens = Math.min(BUCKET, tokens + (attempt > 1 ? COST : 1));
                    break;
                }
                if (attempt == MAX_ATTEMPTS) break;
                if (withBucket) {
                    if (tokens < COST) break;       // cannot pay: give up now, do not add load
                    tokens -= COST;
                }
            }
        }
        return calls;
    }

    /** Full jitter: random between 0 and the exponential limit. Attempt 1 is the first try, without a wait. */
    static long delayMs(int attempt, long base, long max, Random random) {
        if (attempt == 1) return 0;
        long limit = Math.min(max, base << Math.min(attempt - 2, 20));
        return random.nextLong(limit);
    }

    public static void main(String[] args) {
        int storm = run(false, true), paid = run(true, true), blips = run(true, false);
        System.out.println("service down, fixed attempts: " + storm + " calls");
        System.out.println("service down, token bucket:   " + paid + " calls");
        System.out.println("a few failures, token bucket: " + blips + " calls (every failure was retried)");
        check(storm == 3000 && paid == 1100 && blips == 1020, "expected load");

        Random random = new Random(7);
        for (int client = 1; client <= 3; client++) {
            long second = delayMs(2, 100, 20_000, random), third = delayMs(3, 100, 20_000, random);
            System.out.println("client " + client + " waits " + second + " ms, then " + third + " ms");
            check(second < 100 && third < 200, "within the limit");
        }
        // TRY: let the service recover after request 500. How long until retries work again?
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
