import java.util.*;

/** Page D2. A workflow stops in the middle. What does the next run do? */
public class ResumableWorkflow {
    enum Status { RUNNING, SUCCESS, FAILED }
    static final List<String> STEPS = List.of("read", "validate", "assign", "notify");

    final Map<String, Status> stored = new HashMap<>();   // stands for a table with a unique key
    final List<String> work = new ArrayList<>();          // what was really done
    boolean assignIsBroken = true;

    /** Returns true if the run reports success. */
    boolean run(String file, boolean skipAnyExisting) {
        for (String step : STEPS) {
            String key = step + ":file:" + file;          // business input, not the run id
            Status before = stored.get(key);
            boolean skip = skipAnyExisting ? before != null : before == Status.SUCCESS;
            if (skip) continue;
            stored.put(key, Status.RUNNING);
            if (step.equals("assign") && assignIsBroken) {
                stored.put(key, Status.FAILED);
                return false;
            }
            work.add(step);
            stored.put(key, Status.SUCCESS);
        }
        return true;
    }

    static List<String> failThenRunAgain(boolean skipAnyExisting) {
        var flow = new ResumableWorkflow();
        boolean first = flow.run("381", skipAnyExisting);
        flow.assignIsBroken = false;                      // the cause is fixed
        boolean second = flow.run("381", skipAnyExisting);
        System.out.println("  first run ok: " + first + ", second run ok: " + second + ", work done: " + flow.work);
        check(!first && second, "first fails, second reports success");
        return flow.work;
    }

    public static void main(String[] args) {
        System.out.println("skip a step if any row exists:");
        var wrong = failThenRunAgain(true);
        check(!wrong.contains("assign"), "bug: assign never happened, yet the run says success");

        System.out.println("skip a step only after SUCCESS:");
        var right = failThenRunAgain(false);
        check(right.equals(STEPS), "each step done exactly once");
        // TRY: stop the program between work.add and SUCCESS. Which step is done twice on the next run?
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
