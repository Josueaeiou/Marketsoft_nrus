package marketsoft.dao;

import marketsoft.model.Usuario;

/** Contrato de acceso a datos: el controller depende de esta interfaz y no de la clase concreta. */
public interface IUsuarioDAO {

    Usuario autenticar(String usuario, char[] contrasena);

    int contarUsuarios();

    boolean crearParInicial(String usuarioAdmin, char[] pwdAdmin, String usuarioCajero, char[] pwdCajero);
}
