package marketsoft.util;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.util.List;

/** Imprime líneas de texto con la impresora que elija el usuario (ticket o página normal). */
public final class ImpresoraTicket {

    private static final double ANCHO_TICKET_PT = 226;   // 80 mm
    private static final int COLUMNAS = 40;

    private ImpresoraTicket() {
    }

    /** @return false si el usuario canceló el cuadro de impresión. */
    public static boolean imprimir(List<String> lineas, String titulo) throws PrinterException {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName(titulo);
        job.setPrintable(new TicketPrintable(lineas));
        if (!job.printDialog()) {
            return false;
        }
        job.print();
        return true;
    }

    private static final class TicketPrintable implements Printable {

        private final List<String> lineas;

        TicketPrintable(List<String> lineas) {
            this.lineas = lineas;
        }

        @Override
        public int print(Graphics g, PageFormat pf, int pagina) {
            Graphics2D g2 = (Graphics2D) g;
            g2.translate(pf.getImageableX(), pf.getImageableY());

            double ancho = Math.min(ANCHO_TICKET_PT, pf.getImageableWidth());
            int tamano = 9;
            Font fuente = new Font(Font.MONOSPACED, Font.PLAIN, tamano);
            FontMetrics fm = g2.getFontMetrics(fuente);
            while (tamano > 5 && COLUMNAS * fm.charWidth('0') > ancho) {
                tamano--;
                fuente = new Font(Font.MONOSPACED, Font.PLAIN, tamano);
                fm = g2.getFontMetrics(fuente);
            }
            g2.setFont(fuente);

            int alturaLinea = fm.getHeight();
            int porPagina = Math.max(1, (int) (pf.getImageableHeight() / alturaLinea));
            int inicio = pagina * porPagina;
            if (inicio >= lineas.size()) {
                return NO_SUCH_PAGE;
            }
            int y = fm.getAscent();
            for (int i = inicio; i < Math.min(lineas.size(), inicio + porPagina); i++) {
                g2.drawString(lineas.get(i), 0, y);
                y += alturaLinea;
            }
            return PAGE_EXISTS;
        }
    }
}
