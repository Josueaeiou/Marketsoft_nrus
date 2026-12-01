package marketsoft.util;

import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

class PdfTicketTest {

    private static String comoTexto(byte[] pdf) {
        return new String(pdf, StandardCharsets.ISO_8859_1);
    }

    @Test
    void empiezaYTerminaComoUnPdf() {
        String s = comoTexto(PdfTicket.generar(List.of("Hola")));
        assertTrue(s.startsWith("%PDF-1.4"));
        assertTrue(s.trim().endsWith("%%EOF"));
    }

    @Test
    void escapaLosParentesisYLaBarraInvertida() {
        String s = comoTexto(PdfTicket.generar(List.of("Pack (ahorro) \\ fin")));
        assertTrue(s.contains("Pack \\(ahorro\\) \\\\ fin"));
    }

    @Test
    void codificaLasTildesEnWindows1252NoEnUtf8() {
        byte[] pdf = PdfTicket.generar(List.of("Costeño"));
        String s = comoTexto(pdf);
        assertTrue(s.contains("Coste\u00F1o"), "debe usar el byte 0xF1 para la ñ");
        assertFalse(s.contains("\u00C3\u00B1"), "no debe usar la ñ de UTF-8 (2 bytes)");
    }

    @Test
    void startxrefApuntaALaTablaXref() {
        String s = comoTexto(PdfTicket.generar(List.of("a", "b")));
        Matcher m = Pattern.compile("startxref\\n(\\d+)\\n").matcher(s);
        assertTrue(m.find());
        int offset = Integer.parseInt(m.group(1));
        assertTrue(s.startsWith("xref", offset));
    }

    @Test
    void masLineasHacenLaPaginaMasAlta() {
        List<String> muchas = new ArrayList<>();
        for (int i = 0; i < 80; i++) {
            muchas.add("linea " + i);
        }
        assertTrue(alto(PdfTicket.generar(muchas)) > alto(PdfTicket.generar(List.of("una sola"))));
    }

    private static double alto(byte[] pdf) {
        Matcher m = Pattern.compile("/MediaBox \\[0 0 [\\d.]+ ([\\d.]+)\\]").matcher(comoTexto(pdf));
        assertTrue(m.find());
        return Double.parseDouble(m.group(1));
    }
}
