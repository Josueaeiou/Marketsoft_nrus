package marketsoft.controller;

import marketsoft.model.DetalleVenta;
import marketsoft.model.Venta;
import marketsoft.util.FechaUtil;
import marketsoft.util.PdfTicket;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Arma el contenido de la boleta (comprobante interno de venta) y la guarda como PDF.
 * No depende de la base de datos: recibe la venta ya registrada.
 */
public class BoletaController {

    public static final int ANCHO = 40;
    /** Nombre que sale en la cabecera de la boleta. Cámbienlo por el de su bodega. */
    public static final String NOMBRE_NEGOCIO = "BODEGA - MARKETSOFT NRUS";

    private static final int COL_CANT = 3;
    private static final int COL_IMPORTE = 9;
    private static final int COL_DESC = ANCHO - COL_CANT - COL_IMPORTE - 2;

    private final String nombreNegocio;

    public BoletaController() {
        this(NOMBRE_NEGOCIO);
    }

    public BoletaController(String nombreNegocio) {
        this.nombreNegocio = nombreNegocio;
    }

    public String numero(Venta venta) {
        return String.format("%06d", venta.getIdVenta());
    }

    public String nombreArchivo(Venta venta) {
        return "boleta_" + numero(venta) + ".pdf";
    }

    public List<String> generarLineas(Venta venta, String cajero) {
        List<String> l = new ArrayList<>();
        l.add(centrar(nombreNegocio));
        l.add(centrar("BOLETA DE VENTA N° " + numero(venta)));
        l.add(separador());
        l.add("Fecha : " + (venta.getFechaHora() != null ? FechaUtil.formatearLima(venta.getFechaHora()) : "-"));
        if (cajero != null && !cajero.isBlank()) {
            l.add("Cajero: " + cajero.trim());
        }
        if (venta.getNombreCliente() != null && !venta.getNombreCliente().isBlank()) {
            l.add("Cliente: " + venta.getNombreCliente().trim());
        }
        if (venta.getDniCliente() != null && !venta.getDniCliente().isBlank()) {
            l.add("DNI    : " + venta.getDniCliente().trim());
        }
        l.add(separador());
        l.add(String.format("%-" + COL_CANT + "s %-" + COL_DESC + "s %" + COL_IMPORTE + "s",
                "CAN", "DESCRIPCION", "IMPORTE"));
        for (DetalleVenta d : venta.getDetalles()) {
            List<String> partes = envolver(d.getNombreProducto(), COL_DESC);
            for (int i = 0; i < partes.size(); i++) {
                if (i == 0) {
                    l.add(String.format("%" + COL_CANT + "d %-" + COL_DESC + "s %" + COL_IMPORTE + "s",
                            d.getCantidad(), partes.get(i), dinero(d.getSubtotal())));
                } else {
                    l.add(" ".repeat(COL_CANT + 1) + partes.get(i));
                }
            }
            if (d.getCantidad() > 1) {
                l.add(" ".repeat(COL_CANT + 1) + d.getCantidad() + " x " + dinero(d.getPrecioUnitario()));
            }
        }
        l.add(separador());
        l.add(izqDer("TOTAL", "S/ " + dinero(venta.getTotal())));
        l.add(izqDer("Medio de pago", venta.getMetodoPago() == null ? "-" : venta.getMetodoPago()));
        l.add(izqDer("Recibido", "S/ " + dinero(venta.getMontoRecibido())));
        l.add(izqDer("Vuelto", "S/ " + dinero(venta.getVuelto())));
        l.add(separador());
        l.add(centrar("¡Gracias por su compra!"));
        l.add(centrar("Comprobante interno"));
        l.add(centrar("No es comprobante electrónico SUNAT"));
        return l;
    }

    public void guardarPdf(Venta venta, String cajero, File destino) throws IOException {
        Files.write(destino.toPath(), PdfTicket.generar(generarLineas(venta, cajero)));
    }

    // ---------- utilidades de formato ----------
    private static String dinero(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private static String separador() {
        return "-".repeat(ANCHO);
    }

    private static String centrar(String texto) {
        String t = texto.length() > ANCHO ? texto.substring(0, ANCHO) : texto;
        return " ".repeat((ANCHO - t.length()) / 2) + t;
    }

    private static String izqDer(String izq, String der) {
        int libre = ANCHO - der.length() - 1;
        String i = izq.length() > libre ? izq.substring(0, Math.max(0, libre)) : izq;
        return i + " ".repeat(ANCHO - i.length() - der.length()) + der;
    }

    /** Parte un texto largo en varias líneas sin cortar palabras (salvo que una palabra sea más larga que el ancho). */
    static List<String> envolver(String texto, int ancho) {
        List<String> partes = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        for (String palabra : (texto == null ? "" : texto.trim()).split("\\s+")) {
            while (palabra.length() > ancho) {
                if (actual.length() > 0) {
                    partes.add(actual.toString());
                    actual.setLength(0);
                }
                partes.add(palabra.substring(0, ancho));
                palabra = palabra.substring(ancho);
            }
            if (actual.length() + palabra.length() + (actual.length() > 0 ? 1 : 0) > ancho) {
                partes.add(actual.toString());
                actual.setLength(0);
            }
            if (actual.length() > 0) {
                actual.append(' ');
            }
            actual.append(palabra);
        }
        if (actual.length() > 0 || partes.isEmpty()) {
            partes.add(actual.toString());
        }
        return partes;
    }
}
