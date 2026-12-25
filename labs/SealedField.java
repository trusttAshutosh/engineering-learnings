import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;

/** Lesson 10. AES-GCM that fails closed, and a link token stored only as a hash. */
public class SealedField {
    static final SecureRandom RANDOM = new SecureRandom();
    static final String PREFIX = "v1:";
    static final int IV = 12, TAG_BITS = 128;

    static String encrypt(String plain, SecretKey key) throws GeneralSecurityException {
        byte[] iv = new byte[IV];
        RANDOM.nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        byte[] body = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        return PREFIX + Base64.getEncoder().encodeToString(ByteBuffer.allocate(IV + body.length).put(iv).put(body).array());
    }

    static String decrypt(String stored, SecretKey key) throws GeneralSecurityException {
        if (!stored.startsWith(PREFIX)) throw new GeneralSecurityException("not written by encrypt()");
        byte[] b = Base64.getDecoder().decode(stored.substring(PREFIX.length()));
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, b, 0, IV));
        return new String(c.doFinal(b, IV, b.length - IV), StandardCharsets.UTF_8);
    }

    /** The bug: a size limit, and plain text on failure. */
    static String leakyEncrypt(String plain, SecretKey key) {
        try {
            if (plain.length() > 1000) throw new IllegalStateException("too long");
            return encrypt(plain, key);
        } catch (Exception e) {
            return plain;
        }
    }

    static String sha256(String s) throws GeneralSecurityException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
    }

    public static void main(String[] args) throws Exception {
        KeyGenerator g = KeyGenerator.getInstance("AES");
        g.init(256);
        SecretKey key = g.generateKey();
        String document = "phone=5550100;" + "x".repeat(5000);

        System.out.println("leaky helper stores readable phone: " + leakyEncrypt(document, key).contains("5550100"));
        check(leakyEncrypt(document, key).contains("5550100"), "the bug should show");

        String stored = encrypt(document, key);
        check(!stored.contains("5550100") && decrypt(stored, key).equals(document), "round trip");
        check(!encrypt("a", key).equals(encrypt("a", key)), "a new IV gives a new result each time");

        byte[] raw = Base64.getDecoder().decode(stored.substring(3));
        raw[20] ^= 1;
        boolean refused = false;
        try { decrypt(PREFIX + Base64.getEncoder().encodeToString(raw), key); } catch (AEADBadTagException e) { refused = true; }
        System.out.println("changed ciphertext refused: " + refused);
        check(refused, "GCM must detect the change");

        byte[] t = new byte[32];
        RANDOM.nextBytes(t);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(t);   // goes into the link
        Map<String, String> links = Map.of(sha256(token), "order-7");               // goes into the database
        System.out.println("lookup by hash finds: " + links.get(sha256(token)));
        check("order-7".equals(links.get(sha256(token))) && !links.containsKey(token), "only the hash is stored");
        // TRY: use a constant IV and see which check fails.
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
