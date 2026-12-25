import java.util.*;

/** Lesson 20. Lowest load first, with a cap. Shows what happens when the run ignores its own assignments. */
public class FairAssign {
    static Map<String, Integer> assign(int tasks, Map<String, Integer> openTasks, int cap, boolean countOwn) {
        Map<String, Integer> given = new TreeMap<>();
        for (int t = 0; t < tasks; t++) {
            String best = null;
            int bestLoad = Integer.MAX_VALUE;
            for (String person : new TreeSet<>(openTasks.keySet())) {       // sorted, so ties are repeatable
                int load = openTasks.get(person) + (countOwn ? given.getOrDefault(person, 0) : 0);
                if (load < cap && load < bestLoad) { best = person; bestLoad = load; }
            }
            if (best == null) break;                                         // everyone is full: the rest waits
            given.merge(best, 1, Integer::sum);
        }
        return given;
    }

    public static void main(String[] args) {
        Map<String, Integer> open = Map.of("asha", 0, "ben", 2, "chen", 4);
        Map<String, Integer> stale = assign(9, open, 10, false), fair = assign(9, open, 10, true);
        System.out.println("ignoring own assignments: " + stale);
        System.out.println("counting them:            " + fair);
        check(stale.equals(Map.of("asha", 9)), "one person gets everything");
        check(fair.equals(Map.of("asha", 5, "ben", 3, "chen", 1)), "all end at 5 open tasks");

        int placed = assign(100, open, 6, true).values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("100 tasks, cap 6: placed " + placed + ", waiting " + (100 - placed));
        check(placed == 12, "the cap holds");
        // TRY: replace the inner loop with a PriorityQueue. Keep the tie-break and the results identical.
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
