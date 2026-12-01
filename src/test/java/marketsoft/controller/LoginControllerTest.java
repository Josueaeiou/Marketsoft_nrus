package marketsoft.controller;

import marketsoft.fakes.FakeUsuarioDAO;
import marketsoft.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginControllerTest {

    private FakeUsuarioDAO dao;
    private LoginController ctrl;

    @BeforeEach
    void preparar() {
        dao = new FakeUsuarioDAO();
        ctrl = new LoginController(dao);   // inyección: sin base de datos
    }

    @Test
    void credencialesValidas_devuelveElUsuario() {
        dao.respuesta = new Usuario(1, "admin", "Administrador");
        Usuario u = ctrl.iniciarSesion("admin", "admin123".toCharArray());
        assertNotNull(u);
        assertEquals("Administrador", u.getRol());
        assertEquals("admin", dao.ultimoUsuario);
    }

    @Test
    void credencialesIncorrectas_devuelveNull() {
        dao.respuesta = null;
        assertNull(ctrl.iniciarSesion("admin", "mala".toCharArray()));
        assertEquals(1, dao.llamadasAutenticar);
    }

    @Test
    void usuarioEnBlanco_noConsultaLaBaseDeDatos() {
        assertNull(ctrl.iniciarSesion("   ", "x".toCharArray()));
        assertEquals(0, dao.llamadasAutenticar);
    }

    @Test
    void contrasenaVacia_noConsultaLaBaseDeDatos() {
        assertNull(ctrl.iniciarSesion("admin", new char[0]));
        assertEquals(0, dao.llamadasAutenticar);
    }

    @Test
    void datosNulos_noConsultanLaBaseDeDatos() {
        assertNull(ctrl.iniciarSesion(null, null));
        assertNull(ctrl.iniciarSesion("admin", null));
        assertEquals(0, dao.llamadasAutenticar);
    }
}
