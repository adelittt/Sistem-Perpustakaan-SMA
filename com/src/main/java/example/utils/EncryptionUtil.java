package example.utils;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Utility class untuk menangani hashing password menggunakan PBKDF2.
 * Ini menghindari ketergantungan ke jBCrypt sehingga tidak memicu
 * masalah module-info pada project yang memakai JPMS.
 */
public class EncryptionUtil {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 100_000;
    private static final int KEY_LENGTH = 256; // bits
    private static final int SALT_LENGTH = 16; // bytes

    private static final SecureRandom RANDOM = new SecureRandom();

    // Format stored: iterations:saltBase64:hashBase64
    public static String hashPassword(String password) {
        try {
            byte[] salt = new byte[SALT_LENGTH];
            RANDOM.nextBytes(salt);
            byte[] hash = pbkdf2(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    public static boolean verifyPassword(String password, String stored) {
        try {
            if (isStoredAsPBKDF2(stored)) {
                String[] parts = stored.split(":");
                int iterations = Integer.parseInt(parts[0]);
                byte[] salt = Base64.getDecoder().decode(parts[1]);
                byte[] hash = Base64.getDecoder().decode(parts[2]);
                byte[] testHash = pbkdf2(password.toCharArray(), salt, iterations, hash.length * 8);
                return slowEquals(hash, testHash);
            } else {
                // Fallback for legacy plaintext passwords: compare directly.
                // This allows existing users (pre-migration) to login; upon
                // successful login the application should re-hash the password.
                return stored != null && stored.equals(password);
            }
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isStoredAsPBKDF2(String stored) {
        if (stored == null) return false;
        String[] parts = stored.split(":");
        if (parts.length != 3) return false;
        try {
            Integer.parseInt(parts[0]);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isStrongPassword(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        return password.matches(regex);
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLength)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLength);
        SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
        return skf.generateSecret(spec).getEncoded();
    }

    // Compares two byte arrays in constant time to prevent timing attacks
    private static boolean slowEquals(byte[] a, byte[] b) {
        int diff = a.length ^ b.length;
        for (int i = 0; i < Math.min(a.length, b.length); i++) diff |= a[i] ^ b[i];
        return diff == 0;
    }
}
