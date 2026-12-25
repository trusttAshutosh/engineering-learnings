import java.util.*;
import java.util.stream.*;

/** Lesson 13. Counts queries for a tree lookup, one by one and batched. */
public class NPlusOne {
    record Area(int id, String name, String path) {}   // path = ancestor ids, "1.10"

    static final Map<Integer, Area> db = new HashMap<>();
    static int queries;

    static Area findById(int id) { queries++; return db.get(id); }
    static List<Area> findAllById(Collection<Integer> ids) {
        if (ids.isEmpty()) return List.of();
        queries++;
        return ids.stream().map(db::get).filter(Objects::nonNull).toList();
    }
    static List<Integer> ancestors(Area a) {
        return Arrays.stream(a.path().split("\\.")).filter(s -> !s.isEmpty()).map(Integer::valueOf).toList();
    }

    static List<String> oneByOne(List<Integer> leafIds) {
        List<String> out = new ArrayList<>();
        for (int id : leafIds) {
            Area leaf = findById(id);
            out.add(leaf.name() + " < " + ancestors(leaf).stream().map(p -> findById(p).name()).collect(Collectors.joining(" < ")));
        }
        return out;
    }

    static List<String> batched(List<Integer> leafIds) {
        List<Area> leaves = findAllById(new HashSet<>(leafIds));
        Set<Integer> parents = leaves.stream().flatMap(l -> ancestors(l).stream()).collect(Collectors.toSet());
        Map<Integer, Area> byId = Stream.concat(leaves.stream(), findAllById(parents).stream())
                .collect(Collectors.toMap(Area::id, a -> a, (a, b) -> a));
        return leafIds.stream().map(byId::get).map(leaf -> leaf.name() + " < "
                + ancestors(leaf).stream().map(p -> byId.get(p).name()).collect(Collectors.joining(" < "))).toList();
    }

    public static void main(String[] args) {
        db.put(1, new Area(1, "Country", ""));
        db.put(10, new Area(10, "State", "1"));
        List<Integer> leaves = IntStream.range(100, 120).boxed().toList();
        leaves.forEach(i -> db.put(i, new Area(i, "Town" + i, "1.10")));

        queries = 0;
        List<String> slow = oneByOne(leaves);
        int slowQueries = queries;
        queries = 0;
        List<String> fast = batched(leaves);
        System.out.println("one by one: " + slowQueries + " queries, batched: " + queries + " queries");
        check(slow.equals(fast), "same result");
        check(slowQueries == 60 && queries == 2, "query counts");
        // TRY: ask for a town that does not exist. How do the two versions differ? What should happen?
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
