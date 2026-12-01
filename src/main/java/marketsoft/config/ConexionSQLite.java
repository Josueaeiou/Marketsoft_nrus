package marketsoft.config;

import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionSQLite {

    private static final String NOMBRE_CARPETA_APP = "MarketSoftNRUS";
    private static final String NOMBRE_ARCHIVO_DB = "marketsoft.db";
    private static Connection conexion;

    private ConexionSQLite() {
    }

    private static String obtenerRutaBaseDeDatos() {
        String appData = System.getenv("APPDATA");
        String carpetaBase = (appData != null && !appData.isBlank())
                ? appData
                : System.getProperty("user.home");
        File carpetaApp = new File(carpetaBase, NOMBRE_CARPETA_APP);
        if (!carpetaApp.exists()) {
            carpetaApp.mkdirs();
        }
        return new File(carpetaApp, NOMBRE_ARCHIVO_DB).getAbsolutePath();
    }

    public static String getRutaArchivoDb() {
        return obtenerRutaBaseDeDatos();
    }

    public static Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                String url = "jdbc:sqlite:" + obtenerRutaBaseDeDatos();
                conexion = DriverManager.getConnection(url);
                conexion.createStatement().execute("PRAGMA foreign_keys = ON;");
                inicializarBaseDeDatos();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conexion;
    }

    private static void inicializarBaseDeDatos() {
        try (InputStream is = ConexionSQLite.class.getResourceAsStream("/schema.sql")) {
            if (is == null) {
                System.err.println("No se encontró /schema.sql en el classpath.");
                return;
            }
            String script = new String(is.readAllBytes());
            try (Statement st = conexion.createStatement()) {
                for (String sentencia : script.split(";")) {
                    String limpia = sentencia.trim();
                    if (limpia.isEmpty()) {
                        continue;
                    }
                    try {
                        st.execute(limpia);
                    } catch (SQLException ex) {
                        System.err.println("Aviso al ejecutar sentencia de schema.sql: " + ex.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ⚠ YA NO se siembran usuarios admin/cajero.
        // La creación se hace desde SetupInicialView en el primer arranque.
        // Sembrar categorías base
        try (Statement st = conexion.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM categorias")) {
            boolean vacia = rs.next() && rs.getInt(1) == 0;
            if (vacia) {
                for (String c : categoriasBase()) {
                    st.execute("INSERT INTO categorias (nombre) VALUES ('" + c.replace("'", "''") + "')");
                }
            } else {
                for (String c : categoriasBase()) {
                    try {
                        st.execute("INSERT OR IGNORE INTO categorias (nombre) VALUES ('" + c.replace("'", "''") + "')");
                    } catch (SQLException ignored) {
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static String[] categoriasBase() {
        return new String[]{"Abarrotes", "Bebidas", "Lácteos", "Snacks",
            "Limpieza del hogar", "Higiene personal", "Galletas y Panadería",
            "Golosinas y Chocolates", "Embutidos y Congelados", "Licores y Cigarrillos",
            "Mascotas", "Librería y Bazar"};
    }

    public static void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
