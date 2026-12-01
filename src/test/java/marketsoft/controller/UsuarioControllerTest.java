package marketsoft.controller;

import marketsoft.fakes.FakeUsuarioDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UsuarioControllerTest {

    private FakeUsuarioDAO dao;
    private UsuarioController ctrl;

    @BeforeEach
    void preparar() {
        dao = new FakeUsuarioDAO();
        ctrl = new UsuarioController(dao);
    }

    @Test
    void sinUsuarios_esPrimerUso() {
        dao.totalUsuarios = 0;
        assertTrue(ctrl.esPrimerUso());
    }

    @Test
    void conUsuarios_noEsPrimerUso() {
        dao.totalUsuarios = 2;
        assertFalse(ctrl.esPrimerUso());
    }

    @Test
    void crearUsuariosIniciales_delegaLosNombresAlDAO() {
        assertTrue(ctrl.crearUsuariosIniciales("admin", "admin123".toCharArray(), "caja1", "caja12345".toCharArray()));
        assertEquals("admin", dao.adminCreado);
        assertEquals("caja1", dao.cajeroCreado);
    }

    @Test
    void crearUsuariosIniciales_propagaElFallo() {
        dao.resultadoCrear = false;
        assertFalse(ctrl.crearUsuariosIniciales("a", "1".toCharArray(), "c", "2".toCharArray()));
    }
}
