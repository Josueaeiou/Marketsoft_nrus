package marketsoft.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HashUtilTest {

    @Test
    void hashear_generaUnHashBCryptValido() {
        String hash = HashUtil.hashear("admin123".toCharArray());
        assertTrue(HashUtil.esHashValido(hash));
        assertNotEquals("admin123", hash);          // nunca se guarda la contraseña en claro
    }

    @Test
    void verificar_contrasenaCorrecta_devuelveTrue() {
        String hash = HashUtil.hashear("admin123".toCharArray());
        assertTrue(HashUtil.verificar("admin123".toCharArray(), hash));
    }

    @Test
    void verificar_contrasenaIncorrecta_devuelveFalse() {
        String hash = HashUtil.hashear("admin123".toCharArray());
        assertFalse(HashUtil.verificar("Admin123".toCharArray(), hash));
    }

    @Test
    void doHashesDelMismoTexto_sonDistintosPorLaSal() {
        String h1 = HashUtil.hashear("misma-clave".toCharArray());
        String h2 = HashUtil.hashear("misma-clave".toCharArray());
        assertNotEquals(h1, h2);
        assertTrue(HashUtil.verificar("misma-clave".toCharArray(), h1));
        assertTrue(HashUtil.verificar("misma-clave".toCharArray(), h2));
    }

    @Test
    void verificar_conTextoPlanoGuardado_devuelveFalse() {
        // base de datos antigua con la contraseña sin hash: no debe dejar entrar
        assertFalse(HashUtil.verificar("admin".toCharArray(), "admin"));
    }

    @Test
    void verificar_conDatosNulosOVacios_devuelveFalse() {
        assertFalse(HashUtil.verificar(null, "$2a$12$abc"));
        assertFalse(HashUtil.verificar(new char[0], "$2a$12$abc"));
        assertFalse(HashUtil.verificar("x".toCharArray(), null));
    }

    @Test
    void hashear_contrasenaVaciaONula_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> HashUtil.hashear(new char[0]));
        assertThrows(IllegalArgumentException.class, () -> HashUtil.hashear(null));
    }

    @Test
    void hashear_masDe72Caracteres_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> HashUtil.hashear("a".repeat(73).toCharArray()));
    }

    @Test
    void esHashValido_reconoceLosPrefijosDeBCrypt() {
        assertTrue(HashUtil.esHashValido("$2a$12$xxxxxxxx"));
        assertTrue(HashUtil.esHashValido("$2b$12$xxxxxxxx"));
        assertFalse(HashUtil.esHashValido("admin"));
        assertFalse(HashUtil.esHashValido(null));
    }
}
