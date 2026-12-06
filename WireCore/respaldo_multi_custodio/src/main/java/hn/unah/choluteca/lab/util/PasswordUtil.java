package hn.unah.choluteca.lab.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Utilidad criptográfica para hashing SHA-256 con sal única por usuario y verificación en tiempo constante.
 */
public final class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String generateSalt() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    public static String sha256Hex(String salt, String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] input = ((salt == null ? "" : salt) + (plainPassword == null ? "" : plainPassword))
                    .getBytes(StandardCharsets.UTF_8);
            byte[] hash = digest.digest(input);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible en el entorno JVM.", ex);
        }
    }

    public static boolean verify(String salt, String plainPassword, String expectedHash) {
        if (expectedHash == null || plainPassword == null) {
            return false;
        }
        String computed = sha256Hex(salt, plainPassword);
        return MessageDigest.isEqual(
                computed.toLowerCase().getBytes(StandardCharsets.UTF_8),
                expectedHash.trim().toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }
}
