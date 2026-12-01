package marketsoft.fakes;

import marketsoft.dao.IUsuarioDAO;
import marketsoft.model.Usuario;

/** DAO falso: no usa SQLite; devuelve lo que la prueba configure. */
public class FakeUsuarioDAO implements IUsuarioDAO {

    public Usuario respuesta = null;
    public int totalUsuarios = 0;
    public boolean resultadoCrear = true;
    public int llamadasAutenticar = 0;
    public String ultimoUsuario;
    public char[] ultimaContrasena;
    public String adminCreado, cajeroCreado;

    @Override
    public Usuario autenticar(String usuario, char[] contrasena) {
        llamadasAutenticar++;
        ultimoUsuario = usuario;
        ultimaContrasena = contrasena;
        return respuesta;
    }

    @Override
    public int contarUsuarios() {
        return totalUsuarios;
    }

    @Override
    public boolean crearParInicial(String usuarioAdmin, char[] pwdAdmin, String usuarioCajero, char[] pwdCajero) {
        adminCreado = usuarioAdmin;
        cajeroCreado = usuarioCajero;
        return resultadoCrear;
    }
}
