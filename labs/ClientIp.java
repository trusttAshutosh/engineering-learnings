import java.util.*;

/** Lesson 12. Finding the client in X-Forwarded-For, and comparing addresses safely. */
public class ClientIp {
    static final Set<String> OUR_PROXIES = Set.of("10.0.0.5", "10.0.0.6");

    /** Walk from the right and skip the proxies we run. */
    static Optional<String> clientFrom(String forwardedFor) {
        List<String> hops = tokens(forwardedFor);
        for (int i = hops.size() - 1; i >= 0; i--) {
            if (!OUR_PROXIES.contains(hops.get(i))) return Optional.of(hops.get(i));
        }
        return Optional.empty();
    }

    static List<String> tokens(String s) {
        return s == null ? List.of() : Arrays.stream(s.split(",")).map(String::trim).filter(t -> !t.isEmpty()).toList();
    }

    static boolean overlap(String a, String b) { return !Collections.disjoint(tokens(a), tokens(b)); }

    public static void main(String[] args) {
        // The client sent a forged header "1.1.1.1"; our proxy appended the address it really saw.
        String header = "1.1.1.1, 203.0.113.9, 10.0.0.5";
        System.out.println("leftmost (forged): " + header.split(",")[0] + "   from the right: " + clientFrom(header).orElse("?"));
        check(clientFrom(header).equals(Optional.of("203.0.113.9")), "the forged value must be ignored");

        System.out.println("substring match of .11 and .1: " + "203.0.113.11".contains("203.0.113.1"));
        System.out.println("substring match with blank:   " + "203.0.113.11".contains(""));
        check(!overlap("203.0.113.11", "203.0.113.1") && !overlap("203.0.113.11", ""), "exact tokens only");
        check(overlap("203.0.113.9, 10.0.0.5", "203.0.113.9"), "real match");
        // TRY: both sides pass through 10.0.0.5. Should overlap() be true for them? Fix it.
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
