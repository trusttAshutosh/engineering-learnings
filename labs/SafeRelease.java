import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Lesson 22. Job A outlives its lock. What does its clean-up do to job B? */
public class SafeRelease {
    record Lock(String token, long expiresAt) {}

    final Map<String, Lock> store = new ConcurrentHashMap<>();
    long now = 0;                                         // a fake clock, so the lab needs no waiting

    boolean take(String key, String token, long ttl) {
        Lock mine = new Lock(token, now + ttl);
        return store.compute(key, (k, held) -> held == null || held.expiresAt() <= now ? mine : held) == mine;
    }

    void deleteBlindly(String key) { store.remove(key); }

    /** Compare and delete in one atomic step. */
    boolean release(String key, String token) {
        boolean[] released = {false};
        store.computeIfPresent(key, (k, held) -> {
            released[0] = held.token().equals(token);
            return released[0] ? null : held;
        });
        return released[0];
    }

    /** Returns true if job C can start while B is still working. */
    static boolean cStartsBesideB(boolean useToken) {
        var locks = new SafeRelease();
        check(locks.take("report", "A", 60), "A starts at second 0");
        locks.now = 61;
        check(locks.take("report", "B", 60), "A's lock expired, B starts");
        locks.now = 70;                                   // A finishes late and cleans up
        if (useToken) check(!locks.release("report", "A"), "A is told that it is no longer the owner");
        else locks.deleteBlindly("report");
        return locks.take("report", "C", 60);
    }

    public static void main(String[] args) {
        boolean blind = cStartsBesideB(false), token = cStartsBesideB(true);
        System.out.println("delete blindly:  C runs beside B = " + blind);
        System.out.println("compare token:   C runs beside B = " + token);
        check(blind && !token, "only the owner may release");
        // TRY: A and B still overlapped from second 61 to 70. What would prevent that?
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
