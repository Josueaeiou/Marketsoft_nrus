package marketsoft.controller;

import marketsoft.fakes.FakeReporteDAO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReporteControllerTest {

    @Test
    void rentabilidad_pasaElRangoDeFechasAlDAO() {
        FakeReporteDAO dao = new FakeReporteDAO();
        new ReporteController(dao).obtenerRentabilidad("2026-08-01", "2026-08-31");
        assertEquals("2026-08-01", dao.desdeRentabilidad);
        assertEquals("2026-08-31", dao.hastaRentabilidad);
    }

    @Test
    void ventasConCosto_pasaElRangoDeFechasAlDAO() {
        FakeReporteDAO dao = new FakeReporteDAO();
        new ReporteController(dao).obtenerVentasConCosto("2026-09-01", "2026-09-30");
        assertEquals("2026-09-01", dao.desdeVentas);
        assertEquals("2026-09-30", dao.hastaVentas);
    }
}
