package marketsoft.view;

import marketsoft.controller.MermaController;
import marketsoft.controller.ReporteController;
import marketsoft.controller.RespaldoController;
import marketsoft.model.FilaReporte;
import marketsoft.model.FilaVenta;
import marketsoft.model.Merma;
import marketsoft.util.FechaUtil;
import marketsoft.util.Iconos;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ReportesPanel extends JPanel {

    private final ReporteController reporteController = new ReporteController();
    private final MermaController mermaController = new MermaController();

    private JTextField txtDesde, txtHasta;
    private DefaultTableModel modeloReporte, modeloMermas;
    private JTable tabla, tablaMermas;
    private JLabel lblVenta, lblCosto, lblGanancia, lblNVentas, lblPerdida, lblMermasN;
    private JTabbedPane tabs;

    public ReportesPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelFiltros.setBorder(BorderFactory.createTitledBorder(
                "Rango (AAAA-MM-DD) — aplica a ambas pestañas"));

        txtDesde = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
        txtHasta = new JTextField(LocalDate.now().toString(), 10);
        txtDesde.putClientProperty("JTextField.placeholderText", "2026-09-01");
        txtHasta.putClientProperty("JTextField.placeholderText", "2026-09-28");

        JButton btnGenerar = new JButton("Generar");
        btnGenerar.setBackground(new Color(0x1565C0));
        btnGenerar.setForeground(Color.WHITE);
        btnGenerar.setIcon(Iconos.blanco(FontAwesomeSolid.CHART_BAR, Iconos.MD));
        btnGenerar.setIconTextGap(6);
        btnGenerar.addActionListener(e -> generarReporte());

        panelFiltros.add(new JLabel("Desde:"));
        panelFiltros.add(txtDesde);
        panelFiltros.add(new JLabel("Hasta:"));
        panelFiltros.add(txtHasta);
        panelFiltros.add(btnGenerar);

        JButton btnExportarCSV = new JButton("Exportar CSV (Excel)");
        btnExportarCSV.setIcon(Iconos.gris(FontAwesomeSolid.FILE_CSV, Iconos.MD));
        btnExportarCSV.setIconTextGap(6);
        btnExportarCSV.setToolTipText("Exporta ventas del rango (una fila por venta)");
        btnExportarCSV.addActionListener(e -> exportarCSV());
        panelFiltros.add(btnExportarCSV);

        JButton btnExportarMermas = new JButton("Exportar mermas CSV");
        btnExportarMermas.setIcon(Iconos.gris(FontAwesomeSolid.FILE_CSV, Iconos.MD));
        btnExportarMermas.setIconTextGap(6);
        btnExportarMermas.setToolTipText("Exporta pérdidas por merma del rango");
        btnExportarMermas.addActionListener(e -> exportarMermasCSV());
        panelFiltros.add(btnExportarMermas);

        add(panelFiltros, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.addTab("Ganancias por producto",
                Iconos.verde(FontAwesomeSolid.HAND_HOLDING_USD, Iconos.MD),
                panelGanancias());
        tabs.addTab("Pérdidas por merma",
                Iconos.rojo(FontAwesomeSolid.TRASH_ALT, Iconos.MD),
                panelMermas());
        add(tabs, BorderLayout.CENTER);

        JPanel resumen = new JPanel(new GridLayout(1, 5, 8, 0));
        lblVenta = resumenLabel();
        lblCosto = resumenLabel();
        lblGanancia = resumenLabel();
        lblNVentas = resumenLabel();
        lblPerdida = resumenLabel();
        lblMermasN = lblNVentas;

        resumen.add(resumenCard("Venta total", lblVenta));
        resumen.add(resumenCard("Costo total", lblCosto));
        resumen.add(resumenCard("Ganancia neta", lblGanancia));
        resumen.add(resumenCard("Pérdida merma", lblPerdida));
        lblPerdida.setForeground(UiHelper.ROJO);
        resumen.add(resumenCard("N° ventas", lblNVentas));
        resumen.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        JPanel sur = new JPanel(new BorderLayout(0, 6));
        sur.add(panelRespaldo(), BorderLayout.NORTH);
        sur.add(resumen, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);

        generarReporte();
    }

    private JPanel panelRespaldo() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setBorder(BorderFactory.createTitledBorder(
                "Respaldo de la base de datos (archivo cifrado, portátil entre PCs)"));

        JButton btnExportarDb = new JButton("Exportar Base de Datos");
        btnExportarDb.setIcon(Iconos.azul(FontAwesomeSolid.DATABASE, Iconos.MD));
        btnExportarDb.setIconTextGap(6);
        btnExportarDb.setToolTipText(
                "Genera un respaldo cifrado (.db) para guardar en USB, Documentos, otro disco, etc.");
        btnExportarDb.addActionListener(e -> exportarBaseDeDatos());
        p.add(btnExportarDb);

        JButton btnImportarDb = new JButton("Importar Base de Datos");
        btnImportarDb.setIcon(Iconos.azul(FontAwesomeSolid.FOLDER_OPEN, Iconos.MD));
        btnImportarDb.setIconTextGap(6);
        btnImportarDb.setToolTipText(
                "Reemplaza la base actual por un respaldo cifrado previamente exportado");
        btnImportarDb.addActionListener(e -> importarBaseDeDatos());
        p.add(btnImportarDb);

        return p;
    }

    private char[] pedirContrasenaNueva() {
        JPasswordField campo1 = new JPasswordField();
        JPasswordField campo2 = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Crea una contraseña para cifrar este respaldo:"));
        panel.add(new JLabel("(Asegúrate de recordarla: no se guardará en ninguna parte del programa)"));
        panel.add(campo1);
        panel.add(new JLabel("Repite la contraseña:"));
        panel.add(campo2);

        int r = JOptionPane.showConfirmDialog(this, panel,
                "Nueva contraseña de respaldo", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.OK_OPTION) {
            return null;
        }

        char[] p1 = campo1.getPassword();
        char[] p2 = campo2.getPassword();

        if (p1.length == 0) {
            JOptionPane.showMessageDialog(this, "La contraseña no puede estar vacía.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (!Arrays.equals(p1, p2)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return p1;
    }

    private void exportarBaseDeDatos() {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("respaldoMarketsoft " + LocalDate.now() + ".db"));
        selector.setFileFilter(new FileNameExtensionFilter(
                "Base de datos MarketSoft (*.db)", "db"));

        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".db")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".db");
        }

        char[] contrasena = pedirContrasenaNueva();
        if (contrasena == null) {
            return;
        }

        try {
            new RespaldoController().exportar(destino, contrasena);
            JOptionPane.showMessageDialog(this,
                    "✓ Respaldo cifrado guardado en:\n" + destino.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo exportar el respaldo: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(contrasena, '0');
        }
    }

    private void importarBaseDeDatos() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter(
                "Base de datos MarketSoft (*.db)", "db"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File origen = selector.getSelectedFile();

        int confirmar = JOptionPane.showConfirmDialog(this,
                "Esto reemplazará la base de datos actual por la del respaldo seleccionado.\n"
                + "Se guardará una copia de seguridad de la base actual (marketsoft.db.bak) por si acaso.\n"
                + "Al terminar, el programa se cerrará para aplicar el cambio — deberás volver a abrirlo.\n\n"
                + "¿Continuar?",
                "Confirmar importación", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        JPasswordField campo = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Ingresa la contraseña con la que cifraste este respaldo:"));
        panel.add(new JLabel("(No se guardará en ninguna parte del programa)"));
        panel.add(campo);

        int r = JOptionPane.showConfirmDialog(this, panel,
                "Contraseña del respaldo", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }

        char[] contrasena = campo.getPassword();
        if (contrasena.length == 0) {
            JOptionPane.showMessageDialog(this, "Ingresa una contraseña.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            new RespaldoController().importar(origen, contrasena);
            JOptionPane.showMessageDialog(this,
                    "✓ Base de datos importada correctamente.\n"
                    + "El programa se cerrará ahora: vuelve a abrirlo para ver los datos.");
            System.exit(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo importar: verifica la contraseña y que el archivo sea un respaldo válido de MarketSoft.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(contrasena, '0');
        }
    }

    private JPanel panelGanancias() {
        JPanel p = new JPanel(new BorderLayout());
        modeloReporte = new DefaultTableModel(
                new String[]{"Producto", "Cantidad", "Costo Total",
                    "Venta Total", "Ganancia Neta"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tabla = new JTable(modeloReporte);
        UiHelper.estiloTabla(tabla);

        tabla.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (!s) {
                    try {
                        double g = Double.parseDouble(v.toString());
                        comp.setBackground(g < 0 ? UiHelper.FONDO_ROJO_SUAVE : Color.WHITE);
                        comp.setForeground(g < 0 ? UiHelper.ROJO : UiHelper.VERDE);
                        setFont(getFont().deriveFont(Font.BOLD));
                        setHorizontalAlignment(RIGHT);
                    } catch (Exception ignored) {
                    }
                }
                return comp;
            }
        });

        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return p;
    }

    private JPanel panelMermas() {
        JPanel p = new JPanel(new BorderLayout());
        modeloMermas = new DefaultTableModel(
                new String[]{"Fecha", "Producto", "Cant.(unid.)",
                    "Costo Unit.", "Pérdida S/.", "Motivo"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tablaMermas = new JTable(modeloMermas);
        UiHelper.estiloTabla(tablaMermas);

        tablaMermas.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (!s) {
                    comp.setForeground(UiHelper.ROJO);
                    setFont(getFont().deriveFont(Font.BOLD));
                    setHorizontalAlignment(RIGHT);
                }
                return comp;
            }
        });

        p.add(new JScrollPane(tablaMermas), BorderLayout.CENTER);

        JLabel hint = new JLabel(
                "Se genera al usar 'Retirar (merma)' en Inventario. Valorizada a costo unitario de compra.");
        hint.setForeground(Color.GRAY);
        hint.setIcon(Iconos.gris(FontAwesomeSolid.INFO_CIRCLE, Iconos.SM));
        hint.setIconTextGap(6);
        p.add(hint, BorderLayout.SOUTH);

        return p;
    }

    private JLabel resumenLabel() {
        JLabel l = new JLabel("S/. 0.00", SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        return l;
    }

    private JPanel resumenCard(String t, JLabel v) {
        JPanel c = UiHelper.tarjeta(t);
        if (t.contains("Ganancia")) {
            v.setForeground(UiHelper.VERDE);
        }
        c.add(v, BorderLayout.CENTER);
        return c;
    }

    private boolean fechasValidas(String desde, String hasta) {
        try {
            LocalDate d1 = LocalDate.parse(desde), d2 = LocalDate.parse(hasta);
            if (d1.isAfter(d2)) {
                JOptionPane.showMessageDialog(this,
                        "'Desde' no puede ser posterior a 'Hasta'.",
                        "Validación", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Fechas inválidas. Usa formato AAAA-MM-DD (Ej. 2026-09-01).",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    private void generarReporte() {
        String desde = txtDesde.getText().trim(), hasta = txtHasta.getText().trim();
        if (!fechasValidas(desde, hasta)) {
            return;
        }

        modeloReporte.setRowCount(0);
        List<FilaReporte> filas = reporteController.obtenerRentabilidad(desde, hasta);
        double vT = 0, cT = 0, gT = 0;
        for (FilaReporte f : filas) {
            modeloReporte.addRow(new Object[]{f.producto, f.cantidad,
                String.format("%.2f", f.costoTotal),
                String.format("%.2f", f.ventaTotal),
                String.format("%.2f", f.gananciaNeta)});
            vT += f.ventaTotal;
            cT += f.costoTotal;
            gT += f.gananciaNeta;
        }
        lblVenta.setText(String.format("S/. %.2f", vT));
        lblCosto.setText(String.format("S/. %.2f", cT));
        lblGanancia.setText(String.format("S/. %.2f", gT));
        lblGanancia.setForeground(gT < 0 ? UiHelper.ROJO : UiHelper.VERDE);

        List<FilaVenta> ventas = reporteController.obtenerVentasConCosto(desde, hasta);
        lblNVentas.setText(ventas.isEmpty() ? "0"
                : ventas.size() + " (" + UiHelper.moneda(vT / ventas.size()) + " c/u)");

        modeloMermas.setRowCount(0);
        List<Merma> mermas = mermaController.listarPorRango(desde, hasta);
        for (Merma m : mermas) {
            String fecha = FechaUtil.formatearLima(m.getFecha());
            modeloMermas.addRow(new Object[]{fecha, m.getNombreProducto(),
                m.getCantidad(), String.format("%.2f", m.getCostoUnitario()),
                String.format("%.2f", m.getPerdidaTotal()), m.getMotivo()});
        }
        double perdida = mermaController.totalPerdida(mermas);
        lblPerdida.setText(String.format("S/. %.2f (%d)", perdida, mermas.size()));

        tabs.setTitleAt(0, "Ganancias (" + filas.size() + ")");
        tabs.setTitleAt(1, "Pérdidas por merma (" + mermas.size() + ")");
    }

    private void exportarCSV() {
        String desde = txtDesde.getText().trim(), hasta = txtHasta.getText().trim();
        if (!fechasValidas(desde, hasta)) {
            return;
        }

        List<FilaVenta> ventas = reporteController.obtenerVentasConCosto(desde, hasta);
        if (ventas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay ventas en ese rango.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("historial_ventas_" + desde + "_a_" + hasta + ".csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        Locale localeExcel = new Locale("es", "PE");

        try (OutputStreamWriter w = new OutputStreamWriter(
                new FileOutputStream(archivo), StandardCharsets.UTF_8)) {
            w.write('\uFEFF');
            w.write("Fecha;Cliente;DNI;Metodo de Pago;Venta Total;Costo Total;Ganancia Neta\n");
            for (FilaVenta f : ventas) {
                String fecha = FechaUtil.formatearLima(f.fecha);
                w.write(String.format(localeExcel,
                        "%s;%s;%s;%s;%.2f;%.2f;%.2f%n",
                        fecha,
                        f.cliente != null ? f.cliente : "",
                        f.dni != null ? f.dni : "",
                        f.metodoPago, f.ventaTotal, f.costoTotal, f.gananciaNeta));
            }
            JOptionPane.showMessageDialog(this,
                    "✓ Exportado:\n" + archivo.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo exportar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarMermasCSV() {
        String desde = txtDesde.getText().trim(), hasta = txtHasta.getText().trim();
        if (!fechasValidas(desde, hasta)) {
            return;
        }

        List<Merma> mermas = mermaController.listarPorRango(desde, hasta);
        if (mermas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay mermas en ese rango.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("mermas_" + desde + "_a_" + hasta + ".csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try (OutputStreamWriter w = new OutputStreamWriter(
                new FileOutputStream(selector.getSelectedFile()),
                StandardCharsets.UTF_8)) {
            w.write('\uFEFF');
            w.write("Fecha;Producto;Cantidad;Costo Unitario;Perdida Total;Motivo\n");
            Locale es = new Locale("es", "PE");
            for (Merma m : mermas) {
                w.write(String.format(es, "%s;%s;%d;%.2f;%.2f;%s%n",
                        FechaUtil.formatearLima(m.getFecha()),
                        m.getNombreProducto(), m.getCantidad(),
                        m.getCostoUnitario(), m.getPerdidaTotal(),
                        m.getMotivo() != null ? m.getMotivo() : ""));
            }
            JOptionPane.showMessageDialog(this,
                    "✓ Mermas exportadas:\n" + selector.getSelectedFile().getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo exportar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
