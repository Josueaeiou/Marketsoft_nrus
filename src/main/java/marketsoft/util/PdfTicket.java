package marketsoft.util;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Genera un PDF de una sola página con ancho de ticket (80 mm) a partir de líneas de texto.
 * No usa librerías externas: escribe directamente el formato PDF con la fuente estándar Courier.
 */
public final class PdfTicket {

    private static final double ANCHO_PT = 226.77;   // 80 mm
    private static final double MARGEN_X = 14;
    private static final double MARGEN_Y = 16;
    private static final double TAMANO_FUENTE = 8;
    private static final double INTERLINEADO = 10.5;
    private static final Charset WIN_ANSI = Charset.forName("windows-1252");

    private PdfTicket() {
    }

    public static byte[] generar(List<String> lineas) {
        double alto = Math.max(160, MARGEN_Y * 2 + lineas.size() * INTERLINEADO + 6);
        double yInicial = alto - MARGEN_Y - TAMANO_FUENTE;

        ByteArrayOutputStream contenido = new ByteArrayOutputStream();
        escribir(contenido, String.format(Locale.US, "BT\n/F1 %.1f Tf\n%.1f TL\n%.2f %.2f Td\n",
                TAMANO_FUENTE, INTERLINEADO, MARGEN_X, yInicial));
        for (String linea : lineas) {
            escribir(contenido, "(");
            escribirEscapado(contenido, linea == null ? "" : linea);
            escribir(contenido, ") Tj T*\n");
        }
        escribir(contenido, "ET\n");
        byte[] stream = contenido.toByteArray();

        List<byte[]> objetos = new ArrayList<>();
        objetos.add(ascii("<< /Type /Catalog /Pages 2 0 R >>"));
        objetos.add(ascii("<< /Type /Pages /Kids [3 0 R] /Count 1 >>"));
        objetos.add(ascii(String.format(Locale.US,
                "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.2f %.2f] "
                + "/Resources << /Font << /F1 5 0 R >> >> /Contents 4 0 R >>", ANCHO_PT, alto)));
        ByteArrayOutputStream obj4 = new ByteArrayOutputStream();
        escribir(obj4, "<< /Length " + stream.length + " >>\nstream\n");
        obj4.write(stream, 0, stream.length);
        escribir(obj4, "\nendstream");
        objetos.add(obj4.toByteArray());
        objetos.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>"));

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        escribir(pdf, "%PDF-1.4\n");
        int[] offsets = new int[objetos.size() + 1];
        for (int i = 0; i < objetos.size(); i++) {
            offsets[i + 1] = pdf.size();
            escribir(pdf, (i + 1) + " 0 obj\n");
            byte[] o = objetos.get(i);
            pdf.write(o, 0, o.length);
            escribir(pdf, "\nendobj\n");
        }
        int inicioXref = pdf.size();
        escribir(pdf, "xref\n0 " + (objetos.size() + 1) + "\n");
        escribir(pdf, "0000000000 65535 f \n");
        for (int i = 1; i <= objetos.size(); i++) {
            escribir(pdf, String.format(Locale.US, "%010d 00000 n \n", offsets[i]));
        }
        escribir(pdf, "trailer\n<< /Size " + (objetos.size() + 1) + " /Root 1 0 R >>\nstartxref\n"
                + inicioXref + "\n%%EOF\n");
        return pdf.toByteArray();
    }

    private static byte[] ascii(String s) {
        return s.getBytes(StandardCharsets.US_ASCII);
    }

    private static void escribir(ByteArrayOutputStream out, String s) {
        byte[] b = s.getBytes(StandardCharsets.US_ASCII);
        out.write(b, 0, b.length);
    }

    /** Escribe el texto en Windows-1252 escapando los caracteres especiales de PDF: ( ) \ */
    private static void escribirEscapado(ByteArrayOutputStream out, String texto) {
        for (byte b : texto.getBytes(WIN_ANSI)) {
            if (b == '(' || b == ')' || b == '\\') {
                out.write('\\');
            }
            out.write(b);
        }
    }
}
