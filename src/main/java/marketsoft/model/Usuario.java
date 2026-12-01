package marketsoft.model;

/**
 * Usuario de sesión. NO contiene la contraseña ni el hash: el hash vive solo en
 * la BD y se consulta/valida en UsuarioDAO.
 */
public class Usuario {

    private int idUsuario;
    private String usuario;
    private String rol; // "Administrador" o "Cajero"

    public Usuario() {
    }

    public Usuario(int idUsuario, String usuario, String rol) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.rol = rol;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}