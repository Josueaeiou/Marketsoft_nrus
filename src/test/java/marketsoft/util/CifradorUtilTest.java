package marketsoft.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class CifradorUtilTest {

    private static final String CONTENIDO = "Base de datos de prueba: ventas, productos y usuarios. Ñandú";

    private File crearOriginal(Path carpeta) throws IOException {
        File f = carpeta.resolve("original.db").toFile();
        Files.write(f.toPath(), CONTENIDO.getBytes(StandardCharsets.UTF_8));
        return f;
    }

    @Test
    void cifrarYDescifrar_devuelveElMismoContenido(@TempDir Path carpeta) throws Exception {
        File original = crearOriginal(carpeta);
        File cifrado = carpeta.resolve("respaldo.enc").toFile();
        File restaurado = carpeta.resolve("restaurado.db").toFile();

        CifradorUtil.cifrarArchivo(original, cifrado, "clave-segura-1".toCharArray());
        CifradorUtil.descifrarArchivo(cifrado, restaurado, "clave-segura-1".toCharArray());

        assertEquals(CONTENIDO, new String(Files.readAllBytes(restaurado.toPath()), StandardCharsets.UTF_8));
    }

    @Test
    void elArchivoCifrado_noContieneElTextoOriginal(@TempDir Path carpeta) throws Exception {
        File cifrado = carpeta.resolve("respaldo.enc").toFile();
        CifradorUtil.cifrarArchivo(crearOriginal(carpeta), cifrado, "clave-segura-1".toCharArray());
        String crudo = new String(Files.readAllBytes(cifrado.toPath()), StandardCharsets.ISO_8859_1);
        assertFalse(crudo.contains("ventas, productos"));
    }

    @Test
    void conContrasenaIncorrecta_nuncaDevuelveDatosEnSilencio(@TempDir Path carpeta) throws Exception {
        File cifrado = carpeta.resolve("respaldo.enc").toFile();
        CifradorUtil.cifrarArchivo(crearOriginal(carpeta), cifrado, "clave-segura-1".toCharArray());
        File salida = carpeta.resolve("restaurado.db").toFile();
        assertThrows(Exception.class,
                () -> CifradorUtil.descifrarArchivo(cifrado, salida, "otra-clave".toCharArray()));
    }

    @Test
    void archivoDemasiadoPequeno_noEsUnRespaldoValido(@TempDir Path carpeta) throws Exception {
        File corto = carpeta.resolve("corto.enc").toFile();
        Files.write(corto.toPath(), new byte[]{1, 2, 3});
        assertThrows(IOException.class,
                () -> CifradorUtil.descifrarArchivo(corto, carpeta.resolve("x.db").toFile(), "clave".toCharArray()));
    }
}
