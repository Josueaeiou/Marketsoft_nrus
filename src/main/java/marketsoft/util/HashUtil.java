package marketsoft.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Hashing y verificación de contraseñas con BCrypt.
 *
 * - El "hash" resultante es self-contained: incluye algoritmo + costo + sal
 *   embebidos en el propio string ($2a$12$...), así que verificar solo
 *   requiere la contraseña y el hash guardado.
 * - Trabajamos con char[] (no String) para que el llamador pueda limpiar
 *   con Arrays.fill al terminar.
 * - BCrypt trunca entradas > 72 bytes. Validamos ese límite explícitamente.
 */
public final class HashUtil {

    /** Costo BCrypt = 2^COSTO rondas. 12 ≈ 250 ms por hash en hardware moderno. */
    private static final int COSTO = 12;

    /** BCrypt solo considera los primeros 72 bytes. */
    private static final int MAX_BYTES = 72;

    private HashUtil() {}

    public static String hashear(char[] contrasena) {
        validar(contrasena);
        String plano = new String(contrasena);
        try {
            return BCrypt.hashpw(plano, BCrypt.gensalt(COSTO));
        } finally {
            plano = null; // best-effort; los String son inmutables
        }
    }

    public static boolean verificar(char[] contrasena, String hashGuardado) {
        if (contrasena == null || contrasena.length == 0) return false;
        if (!esHashValido(hashGuardado)) return false;
        try {
            return BCrypt.checkpw(new String(contrasena), hashGuardado);
        } catch (IllegalArgumentException e) {
            return false; // hash con formato corrupto
        }
    }

    /** Verdadero si el string tiene pinta de hash BCrypt válido. */
    public static boolean esHashValido(String valor) {
        if (valor == null) return false;
        return valor.startsWith("$2a$") || valor.startsWith("$2b$") || valor.startsWith("$2y$");
    }

    private static void validar(char[] contrasena) {
        if (contrasena == null || contrasena.length == 0) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }
        if (contrasena.length > MAX_BYTES) {
            throw new IllegalArgumentException(
                "La contraseña no puede superar los " + MAX_BYTES + " caracteres.");
        }
    }
}