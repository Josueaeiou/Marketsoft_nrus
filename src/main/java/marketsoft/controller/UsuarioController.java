package marketsoft.controller;

import marketsoft.dao.IUsuarioDAO;
import marketsoft.dao.UsuarioDAO;

/** Lógica de alta inicial de usuarios (primer uso de la aplicación). */
public class UsuarioController {

    private final IUsuarioDAO usuarioDAO;

    public UsuarioController() {
        this(new UsuarioDAO());
    }

    public UsuarioController(IUsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    /** Verdadero si todavía no existe ningún usuario (hay que mostrar la configuración inicial). */
    public boolean esPrimerUso() {
        return usuarioDAO.contarUsuarios() == 0;
    }

    /** Crea las cuentas de Administrador y Cajero en una sola operación. */
    public boolean crearUsuariosIniciales(String usuarioAdmin, char[] pwdAdmin, String usuarioCajero, char[] pwdCajero) {
        return usuarioDAO.crearParInicial(usuarioAdmin, pwdAdmin, usuarioCajero, pwdCajero);
    }
}
