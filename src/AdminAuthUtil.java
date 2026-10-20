
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AdminAuthUtil {

    private static final int ITERATIONS = 210000;
    private static final int KEY_LENGTH = 256;

    public static String hashPassword(char[] password, byte[] salt)
            throws Exception {

        PBEKeySpec spec =
            new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);

        try {
            byte[] hash = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .getEncoded();

            return Base64.getEncoder().encodeToString(hash);
        } finally {
            spec.clearPassword();
        }
    }

    public static String createSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static boolean verifyPassword(
            char[] password, String storedSalt, String storedHash)
            throws Exception {

        byte[] salt = Base64.getDecoder().decode(storedSalt);
        byte[] expected = Base64.getDecoder().decode(storedHash);
        byte[] actual = Base64.getDecoder().decode(
            hashPassword(password, salt));

        return MessageDigest.isEqual(expected, actual);
    }
}
