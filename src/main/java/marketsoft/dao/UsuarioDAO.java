package marketsoft.dao;

import marketsoft.config.ConexionSQLite;
import marketsoft.model.Usuario;
import marketsoft.util.HashUtil;

import java.sql.*;

public class UsuarioDAO implements IUsuarioDAO {

    /**
     * ¿Cuántos usuarios hay registrados? 0 => primer uso.
     */
    @Override
    public int contarUsuarios() {
        String sql = "SELECT COUNT(*) FROM usuarios";
        try (Statement st = ConexionSQLite.getConexion().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Login: busca el usuario, verifica el hash con BCrypt y devuelve el
     * Usuario (sin contraseña) o null si no coincide. Nunca compara en SQL.
     */
    @Override
    public Usuario autenticar(String usuario, char[] contrasena) {
        if (usuario == null || usuario.isBlank()
                || contrasena == null || contrasena.length == 0) {
            return null;
        }
        String sql = "SELECT id_usuario, usuario, contrasena, rol FROM usuarios WHERE usuario = ?";
        try (PreparedStatement ps = ConexionSQLite.getConexion().prepareStatement(sql)) {
            ps.setString(1, usuario.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String hash = rs.getString("contrasena");
                if (!HashUtil.verificar(contrasena, hash)) {
                    return null;
                }
                return new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("usuario"),
                        rs.getString("rol"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Crea admin + cajero en UNA transacción. El hashing se hace FUERA de la
     * transacción para no retener la conexión durante ~500 ms de cómputo. O
     * quedan los dos, o no queda ninguno.
     */
    @Override
    public boolean crearParInicial(String usuarioAdmin, char[] pwdAdmin,
            String usuarioCajero, char[] pwdCajero) {
        // 1) Hashear primero (lento, pero fuera de la transacción)
        String hashAdmin;
        String hashCajero;
        try {
            hashAdmin = HashUtil.hashear(pwdAdmin);
            hashCajero = HashUtil.hashear(pwdCajero);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }

        // 2) Insertar atómicamente
        Connection conn = ConexionSQLite.getConexion();
        String sql = "INSERT INTO usuarios (usuario, contrasena, rol) VALUES (?,?,?)";
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, usuarioAdmin);
                ps.setString(2, hashAdmin);
                ps.setString(3, "Administrador");
                ps.addBatch();

                ps.setString(1, usuarioCajero);
                ps.setString(2, hashCajero);
                ps.setString(3, "Cajero");
                ps.addBatch();

                ps.executeBatch();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    /**
     * Para una futura pantalla de "Cambiar contraseña".
     */
    public boolean actualizarContrasena(int idUsuario, char[] nuevaContrasena) {
        String sql = "UPDATE usuarios SET contrasena = ? WHERE id_usuario = ?";
        try (PreparedStatement ps = ConexionSQLite.getConexion().prepareStatement(sql)) {
            ps.setString(1, HashUtil.hashear(nuevaContrasena));
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
