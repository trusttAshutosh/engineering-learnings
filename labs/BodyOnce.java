import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Lesson 14. A stream can be read once, and binary data does not survive a trip through String. */
public class BodyOnce {
    /** Keeps the raw bytes and hands out a new stream for every reader. */
    static class Buffered {
        private final byte[] raw;
        Buffered(InputStream in, int maxBytes) throws IOException {
            raw = in.readNBytes(maxBytes + 1);
            if (raw.length > maxBytes) throw new IOException("body too large");
        }
        InputStream open() { return new ByteArrayInputStream(raw); }
    }

    public static void main(String[] args) throws IOException {
        byte[] image = new byte[1000];
        new Random(1).nextBytes(image);

        InputStream body = new ByteArrayInputStream(image);
        int first = body.readAllBytes().length, second = body.readAllBytes().length;
        System.out.println("first reader got " + first + " bytes, second reader got " + second);
        check(second == 0, "the second reader finds nothing");

        byte[] viaText = new String(image, StandardCharsets.UTF_8).getBytes(StandardCharsets.UTF_8);
        System.out.println("image intact after String: " + Arrays.equals(image, viaText) + " (" + viaText.length + " bytes)");
        check(!Arrays.equals(image, viaText), "corruption should show");
        byte[] text = "plain text".getBytes(StandardCharsets.UTF_8);
        check(Arrays.equals(text, new String(text, StandardCharsets.UTF_8).getBytes(StandardCharsets.UTF_8)), "text survives, which hides the bug");

        Buffered buffered = new Buffered(new ByteArrayInputStream(image), 5000);
        check(Arrays.equals(image, buffered.open().readAllBytes()) && Arrays.equals(image, buffered.open().readAllBytes()), "every reader gets everything");
        System.out.println("buffered bytes: both readers got the full body");
        // TRY: lower the limit to 500. What should a gateway answer (which status code)?
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
