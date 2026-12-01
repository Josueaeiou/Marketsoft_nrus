package marketsoft.view;

import marketsoft.model.Usuario;
import marketsoft.util.Iconos;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import javax.swing.*;
import java.awt.*;

public class MainView extends JFrame {

    private final Usuario usuarioActivo;
    private JTabbedPane tabs;
    private DashboardPanel dashboardPanel;
    private HistorialVentasPanel historialPanel;
    private VentaExpressPanel ventaPanel;
    private InventarioPanel inventarioPanel;
    private ReportesPanel reportesPanel;

    public MainView(Usuario usuarioActivo) {
        this.usuarioActivo = usuarioActivo;
        setTitle("MarketSoft NRUS - Bodega · " + usuarioActivo.getUsuario()
                + " (" + usuarioActivo.getRol() + ")");
        setSize(1180, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        JLabel lblTitulo = new JLabel("MarketSoft NRUS · Nuevo RUS Cat.1 (Tope S/. 8,000/mes)");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(new Color(0x1565C0));
        lblTitulo.setIcon(Iconos.azul(FontAwesomeSolid.STORE, Iconos.MD));
        lblTitulo.setIconTextGap(8);

        JLabel lblCajero = new JLabel("Usuario: " + usuarioActivo.getUsuario()
                + " (" + usuarioActivo.getRol() + ")");
        lblCajero.setHorizontalAlignment(SwingConstants.RIGHT);
        lblCajero.setIcon(Iconos.gris(FontAwesomeSolid.USER_CIRCLE, Iconos.SM));
        lblCajero.setIconTextGap(6);

        barra.add(lblTitulo, BorderLayout.WEST);
        barra.add(lblCajero, BorderLayout.EAST);
        add(barra, BorderLayout.NORTH);

        boolean esAdministrador = usuarioActivo.getRol().equalsIgnoreCase("Administrador");

        dashboardPanel = new DashboardPanel();
        ventaPanel = new VentaExpressPanel(usuarioActivo.getUsuario());
        historialPanel = new HistorialVentasPanel(esAdministrador);

        tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("Venta Express",
                Iconos.azul(FontAwesomeSolid.BOLT, Iconos.MD), ventaPanel);
        tabs.setToolTipTextAt(0, "Punto de venta rápido (F2 = cobrar). Se actualiza solo al entrar.");

        tabs.addTab("Dashboard",
                Iconos.azul(FontAwesomeSolid.TACHOMETER_ALT, Iconos.MD), dashboardPanel);
        tabs.setToolTipTextAt(1, "Ventas del día, tope NRUS y alertas");

        tabs.addTab("Historial",
                Iconos.azul(FontAwesomeSolid.RECEIPT, Iconos.MD), historialPanel);
        tabs.setToolTipTextAt(2, "Ventas registradas y anulaciones (admin)");

        if (esAdministrador) {
            inventarioPanel = new InventarioPanel();
            reportesPanel = new ReportesPanel();

            tabs.addTab("Inventario",
                    Iconos.azul(FontAwesomeSolid.BOXES, Iconos.MD), inventarioPanel);
            tabs.addTab("Reportes",
                    Iconos.azul(FontAwesomeSolid.CHART_BAR, Iconos.MD), reportesPanel);
        }

        tabs.setMnemonicAt(0, 'V');
        tabs.setMnemonicAt(1, 'D');
        tabs.setMnemonicAt(2, 'H');

        tabs.addChangeListener(e -> {
            Component sel = tabs.getSelectedComponent();
            if (sel == dashboardPanel) {
                dashboardPanel.recargar();
            } else if (sel == historialPanel) {
                historialPanel.recargar();
            } else if (sel == ventaPanel) {
                ventaPanel.recargar();
            } else if (sel == inventarioPanel && inventarioPanel != null) {
                inventarioPanel.recargar();
            }
        });

        add(tabs, BorderLayout.CENTER);
    }
}
