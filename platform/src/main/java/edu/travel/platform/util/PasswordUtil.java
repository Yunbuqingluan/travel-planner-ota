package edu.travel.platform.util;
import java.security.MessageDigest;
public final class PasswordUtil {
    private static final String SALT = "platform_salt_2026";
    private PasswordUtil() {}
    public static String hash(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest((SALT + raw).getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
