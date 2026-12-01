package marketsoft.view;

import marketsoft.controller.BoletaController;
import marketsoft.model.Venta;
import marketsoft.util.Iconos;
import marketsoft.util.ImpresoraTicket;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.util.List;

/** Boleta de la venta recién registrada, con opciones para descargar (PDF), imprimir o salir. */
public class BoletaDialog extends JDialog {

    private final BoletaController controller;
    private final Venta venta;
    private final String cajero;
    private final List<String> lineas;

    public BoletaDialog(Window owner, Venta venta, String cajero) {
        this(owner, venta, cajero, new BoletaController());
    }

    public BoletaDialog(Window owner, Venta venta, String cajero, BoletaController controller) {
        super(owner, "Boleta de venta N° " + controller.numero(venta), ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.venta = venta;
        this.cajero = cajero;
        this.lineas = controller.generarLineas(venta, cajero);

        setLayout(new BorderLayout(0, 0));
        add(construirBanner(), BorderLayout.NORTH);
        add(construirBoleta(), BorderLayout.CENTER);
        add(construirBotones(), BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private JComponent construirBanner() {
        JLabel banner = new JLabel("Venta registrada · Total S/. " + String.format("%.2f", venta.getTotal())
                + " · Vuelto S/. " + String.format("%.2f", venta.getVuelto()));
        banner.setIcon(Iconos.verde(FontAwesomeSolid.CHECK_CIRCLE, Iconos.LG));
        banner.setIconTextGap(8);
        banner.setFont(new Font("Segoe UI", Font.BOLD, 14));
        banner.setForeground(UiHelper.VERDE);
        banner.setOpaque(true);
        banner.setBackground(UiHelper.FONDO_VERDE_SUAVE);
        banner.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return banner;
    }

    private JComponent construirBoleta() {
        JTextArea area = new JTextArea(String.join("\n", lineas));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBackground(Color.WHITE);
        area.setForeground(new Color(0x222222));
        area.setMargin(new Insets(14, 18, 14, 18));
        area.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xBDBDBD)));
        scroll.setPreferredSize(new Dimension(430, 440));

        JPanel marco = new JPanel(new BorderLayout());
        marco.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        marco.add(scroll, BorderLayout.CENTER);
        return marco;
    }

    private JComponent construirBotones() {
        JButton btnDescargar = boton("Descargar", Iconos.blanco(FontAwesomeSolid.SAVE, Iconos.MD),
                new Color(0x1565C0), Color.WHITE);
        btnDescargar.setMnemonic('D');
        btnDescargar.setToolTipText("Guardar la boleta como archivo PDF");
        btnDescargar.addActionListener(e -> descargar());

        JButton btnImprimir = boton("Imprimir", Iconos.blanco(FontAwesomeSolid.PRINT, Iconos.MD),
                new Color(0x2E7D32), Color.WHITE);
        btnImprimir.setMnemonic('I');
        btnImprimir.setToolTipText("Enviar la boleta a la impresora");
        btnImprimir.addActionListener(e -> imprimir());

        JButton btnSalir = boton("Salir (Esc)", Iconos.gris(FontAwesomeSolid.TIMES, Iconos.MD), null, null);
        btnSalir.setMnemonic('S');
        btnSalir.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        botones.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        botones.add(btnDescargar);
        botones.add(btnImprimir);
        botones.add(btnSalir);
        return botones;
    }

    private JButton boton(String texto, Icon icono, Color fondo, Color letra) {
        JButton b = new JButton(texto);
        b.setIcon(icono);
        b.setIconTextGap(8);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setMargin(new Insets(8, 18, 8, 18));
        if (fondo != null) {
            b.setBackground(fondo);
            b.setForeground(letra);
        }
        return b;
    }

    private void descargar() {
        JFileChooser fc = new JFileChooser(carpetaInicial());
        fc.setDialogTitle("Guardar boleta");
        fc.setSelectedFile(new File(fc.getCurrentDirectory(), controller.nombreArchivo(venta)));
        fc.setFileFilter(new FileNameExtensionFilter("Documento PDF (*.pdf)", "pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = fc.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".pdf")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".pdf");
        }
        if (destino.exists() && JOptionPane.showConfirmDialog(this,
                "El archivo ya existe. ¿Quieres reemplazarlo?", "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.guardarPdf(venta, cajero, destino);
            JOptionPane.showMessageDialog(this,
                    "✓ Boleta guardada en:\n" + destino.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar la boleta:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void imprimir() {
        try {
            ImpresoraTicket.imprimir(lineas, "Boleta " + controller.numero(venta));
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo imprimir:\n" + ex.getMessage(),
                    "Error de impresión", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static File carpetaInicial() {
        File home = new File(System.getProperty("user.home"));
        File docs = new File(home, "Documents");
        return docs.isDirectory() ? docs : home;
    }
}
