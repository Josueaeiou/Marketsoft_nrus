package marketsoft.controller;

import marketsoft.dao.UsuarioDAO;
import marketsoft.dao.IUsuarioDAO;
import marketsoft.model.Usuario;

public class LoginController {

    private final IUsuarioDAO usuarioDAO;

    public LoginController() {
        this(new UsuarioDAO());
    }

    public LoginController(IUsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Usuario iniciarSesion(String usuario, char[] contrasena) {
        if (usuario == null || usuario.isBlank()
                || contrasena == null || contrasena.length == 0) {
            return null;
        }
        return usuarioDAO.autenticar(usuario, contrasena);
    }
}
