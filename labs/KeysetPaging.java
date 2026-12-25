import java.util.*;

/** Lesson 25. A job reads page by page and changes the rows it reads. Who is forgotten? */
public class KeysetPaging {
    static final int PAGE = 10;

    /** 100 customers that still have to be notified. */
    static TreeMap<Integer, Boolean> table() {
        var rows = new TreeMap<Integer, Boolean>();
        for (int id = 1; id <= 100; id++) rows.put(id, false);
        return rows;
    }

    /** SELECT id WHERE notified = false ORDER BY id LIMIT 10 OFFSET ? */
    static List<Integer> byOffset(TreeMap<Integer, Boolean> t, int offset) {
        return t.keySet().stream().filter(id -> !t.get(id)).skip(offset).limit(PAGE).toList();
    }

    /** SELECT id WHERE notified = false AND id > ? ORDER BY id LIMIT 10 */
    static List<Integer> after(TreeMap<Integer, Boolean> t, int lastId) {
        return t.tailMap(lastId, false).keySet().stream().filter(id -> !t.get(id)).limit(PAGE).toList();
    }

    public static void main(String[] args) {
        var a = table();
        for (int offset = 0; ; offset += PAGE) {
            var page = byOffset(a, offset);
            if (page.isEmpty()) break;
            page.forEach(id -> a.put(id, true));        // notified: no longer matches the filter
        }
        long missedByOffset = a.values().stream().filter(done -> !done).count();

        var b = table();
        for (int lastId = 0; ; ) {
            var page = after(b, lastId);
            if (page.isEmpty()) break;
            page.forEach(id -> b.put(id, true));
            lastId = page.getLast();
        }
        long missedByKeyset = b.values().stream().filter(done -> !done).count();

        System.out.println("offset paging: " + missedByOffset + " of 100 customers never notified, no error");
        System.out.println("keyset paging: " + missedByKeyset + " missed");
        check(missedByOffset == 50 && missedByKeyset == 0, "offset skips every second page");
        // TRY: insert id 0 while the keyset loop runs. Is it seen? What about id 101?
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
