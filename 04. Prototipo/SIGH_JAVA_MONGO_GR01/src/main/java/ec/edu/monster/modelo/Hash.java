package ec.edu.monster.modelo;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Contraseñas con PBKDF2-HMAC-SHA256 y sal aleatoria por usuario.
public final class Hash {
    private static final int ITERACIONES = 210_000;
    private static final SecureRandom AZAR = new SecureRandom();

    private Hash() {
    }

    public static String nuevaSal() {
        byte[] sal = new byte[16];
        AZAR.nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal);
    }

    public static String derivar(String clave, String salBase64) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), Base64.getDecoder().decode(salBase64),
                    ITERACIONES, 256);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 no disponible", e);
        }
    }

    public static boolean coincide(String clave, String salBase64, String hashBase64) {
        return MessageDigest.isEqual(derivar(clave, salBase64).getBytes(), hashBase64.getBytes());
    }
}
