package marketsoft.controller;

import marketsoft.model.DetalleVenta;
import marketsoft.model.Venta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BoletaControllerTest {

    private BoletaController ctrl;
    private Venta venta;

    @BeforeEach
    void preparar() {
        ctrl = new BoletaController("BODEGA DE PRUEBA");
        venta = new Venta();
        venta.setIdVenta(123);
        venta.setFechaHora(LocalDateTime.of(2026, 9, 2, 10, 41));
        venta.setTotal(31.70);
        venta.setMontoRecibido(50.00);
        venta.setVuelto(18.30);
        venta.setMetodoPago("Efectivo");
        venta.agregarDetalle(new DetalleVenta(1, "Arroz Costeño 1kg", 2, 4.20, 3.00));
        venta.agregarDetalle(new DetalleVenta(2, "Gaseosa Inca Kola 1.5L", 3, 6.50, 4.00));
    }

    private String boleta(String cajero) {
        return String.join("\n", ctrl.generarLineas(venta, cajero));
    }

    @Test
    void numero_tieneSeisDigitos() {
        assertEquals("000123", ctrl.numero(venta));
        assertEquals("boleta_000123.pdf", ctrl.nombreArchivo(venta));
    }

    @Test
    void cabecera_incluyeNegocioNumeroYFecha() {
        String b = boleta("cajero1");
        assertTrue(b.contains("BODEGA DE PRUEBA"));
        assertTrue(b.contains("BOLETA DE VENTA N° 000123"));
        assertTrue(b.contains("02/09/2026 10:41"));
        assertTrue(b.contains("Cajero: cajero1"));
    }

    @Test
    void ningunaLineaSuperaElAnchoDelTicket() {
        venta.agregarDetalle(new DetalleVenta(3, "Leche Gloria Evaporada Entera Lata 400g (Pack ahorro)", 1, 3.80, 3.00));
        for (String linea : ctrl.generarLineas(venta, "cajero1")) {
            assertTrue(linea.length() <= BoletaController.ANCHO, "línea muy ancha: [" + linea + "]");
        }
    }

    @Test
    void incluyeTotalPagoYVuelto() {
        String b = boleta("c");
        assertTrue(b.contains("S/ 31.70"));
        assertTrue(b.contains("S/ 50.00"));
        assertTrue(b.contains("S/ 18.30"));
        assertTrue(b.contains("Efectivo"));
    }

    @Test
    void productosConMasDeUnaUnidad_muestranElPrecioUnitario() {
        String b = boleta("c");
        assertTrue(b.contains("2 x 4.20"));
        assertTrue(b.contains("3 x 6.50"));
    }

    @Test
    void sinCajeroNiCliente_noSalenEsasLineas() {
        String b = boleta("  ");
        assertFalse(b.contains("Cajero:"));
        assertFalse(b.contains("Cliente:"));
        assertFalse(b.contains("DNI"));
    }

    @Test
    void conCliente_salenNombreYDni() {
        venta.setNombreCliente("Juan Pérez");
        venta.setDniCliente("45678912");
        String b = boleta("c");
        assertTrue(b.contains("Cliente: Juan Pérez"));
        assertTrue(b.contains("45678912"));
    }

    @Test
    void avisaQueEsUnComprobanteInterno() {
        assertTrue(boleta("c").contains("No es comprobante electrónico SUNAT"));
    }

    @Test
    void envolver_noCortaPalabrasYRespetaElAncho() {
        List<String> partes = BoletaController.envolver("Leche Gloria Evaporada Entera Lata 400g", 20);
        assertTrue(partes.size() >= 2);
        for (String p : partes) {
            assertTrue(p.length() <= 20);
        }
        assertEquals("Leche Gloria Evaporada Entera Lata 400g", String.join(" ", partes));
    }

    @Test
    void envolver_palabraMasLargaQueElAncho_seParte() {
        List<String> partes = BoletaController.envolver("Supercalifragilisticoespialidoso", 10);
        for (String p : partes) {
            assertTrue(p.length() <= 10);
        }
        assertEquals("Supercalifragilisticoespialidoso", String.join("", partes));
    }

    @Test
    void guardarPdf_creaUnArchivoPdfValido(@TempDir Path carpeta) throws Exception {
        File destino = carpeta.resolve(ctrl.nombreArchivo(venta)).toFile();
        ctrl.guardarPdf(venta, "cajero1", destino);
        assertTrue(destino.exists());
        String contenido = new String(Files.readAllBytes(destino.toPath()), StandardCharsets.ISO_8859_1);
        assertTrue(contenido.startsWith("%PDF-1.4"));
        assertTrue(contenido.trim().endsWith("%%EOF"));
    }
}
