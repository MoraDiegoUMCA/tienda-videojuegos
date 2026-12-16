package tienda.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import tienda.config.Constantes;

/**
 * Manejo seguro de contraseñas: nunca se guardan en texto plano.
 * Se guarda un hash PBKDF2 y una sal aleatoria distinta para cada usuario.
 */
public final class Seguridad {

    private static final SecureRandom AZAR = new SecureRandom();

    private Seguridad() {
    }

    public static String generarSalt() {
        byte[] bytes = new byte[16];
        AZAR.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    public static String hash(String clave, String saltBase64) {
        try {
            PBEKeySpec especificacion = new PBEKeySpec(clave.toCharArray(),
                    Base64.getDecoder().decode(saltBase64), Constantes.PBKDF2_ITERACIONES, 256);
            byte[] resultado = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion).getEncoded();
            return Base64.getEncoder().encodeToString(resultado);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("No se pudo calcular el hash de la contraseña", e);
        }
    }

    public static boolean verificar(String clave, String hashGuardado, String salt) {
        byte[] calculado = hash(clave, salt).getBytes(StandardCharsets.UTF_8);
        byte[] guardado = hashGuardado.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(calculado, guardado);
    }

    /** Identificador de sesión largo e imposible de adivinar. */
    public static String nuevoIdSesion() {
        byte[] bytes = new byte[32];
        AZAR.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
