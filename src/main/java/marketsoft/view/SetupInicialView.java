package marketsoft.view;

import marketsoft.controller.UsuarioController;
import marketsoft.util.Iconos;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.util.Arrays;

/**
 * Ventana de primer uso: crea las cuentas de Administrador y Cajero. Layout
 * horizontal con dos tarjetas + aceptación de términos/donación. El botón
 * "Crear cuentas" solo se habilita cuando ambas casillas están marcadas.
 */
public class SetupInicialView extends JFrame {

    private static final String URL_DONACION = "https://marketsoftnrus.netlify.app/#apoyo-pago";

    private JTextField txtUsuarioAdmin;
    private JPasswordField txtPwdAdmin, txtPwdAdminConfirm;

    private JTextField txtUsuarioCajero;
    private JPasswordField txtPwdCajero, txtPwdCajeroConfirm;

    private JCheckBox chkTerminos;
    private JCheckBox chkDonar;
    private JButton btnCrear;

    private final UsuarioController usuarioController = new UsuarioController();

    public SetupInicialView() {
        setTitle("MarketSoft NRUS — Configuración inicial");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(980, 700);
        setMinimumSize(new Dimension(900, 660));
        setLocationRelativeTo(null);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                confirmarSalida();
            }
        });

        initComponents();
    }

    private void confirmarSalida() {
        int r = JOptionPane.showConfirmDialog(this,
                "Aún no has creado las cuentas de acceso.\n"
                + "Sin ellas no podrás iniciar sesión.\n\n"
                + "¿Seguro que deseas salir?",
                "Salir", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private void initComponents() {
        JPanel contenedor = new JPanel(new BorderLayout(10, 12));
        contenedor.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        contenedor.add(construirHeader(), BorderLayout.NORTH);
        contenedor.add(construirCentro(), BorderLayout.CENTER);
        contenedor.add(construirPie(), BorderLayout.SOUTH);

        add(contenedor);
        getRootPane().setDefaultButton(btnCrear);
        actualizarEstadoBoton();
    }

    private JPanel construirHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        JLabel titulo = new JLabel("Configuración inicial", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(new Color(0x1565C0));
        titulo.setIcon(Iconos.azul(FontAwesomeSolid.COGS, Iconos.LG));
        titulo.setIconTextGap(10);

        JLabel subtitulo = new JLabel(
                "<html><div style='text-align:center; color:gray;'>"
                + "Crea las 2 cuentas con las que operarás.<br>"
                + "Las contraseñas se guardan <b>hasheadas</b>: nadie puede leerlas."
                + "</div></html>", SwingConstants.CENTER);
        subtitulo.setFont(subtitulo.getFont().deriveFont(12f));

        header.add(titulo, BorderLayout.NORTH);
        header.add(subtitulo, BorderLayout.CENTER);
        return header;
    }

    private JPanel construirCentro() {
        JPanel centro = new JPanel(new GridLayout(1, 2, 14, 0));
        centro.add(seccionAdmin());
        centro.add(seccionCajero());
        return centro;
    }

    private JPanel seccionAdmin() {
        JPanel p = UiHelper.tarjeta("Administrador");
        p.setLayout(new GridBagLayout());

        JLabel desc = new JLabel("<html><i>Acceso total: inventario, reportes, anulaciones.</i></html>");
        desc.setForeground(Color.GRAY);
        desc.setFont(desc.getFont().deriveFont(11f));

        txtUsuarioAdmin = new JTextField(18);
        txtUsuarioAdmin.putClientProperty("JTextField.placeholderText",
                "mín. 3 caracteres, sin espacios");

        txtPwdAdmin = new JPasswordField(18);
        txtPwdAdmin.putClientProperty("JTextField.placeholderText",
                "mín. 8 caracteres");

        txtPwdAdminConfirm = new JPasswordField(18);
        txtPwdAdminConfirm.putClientProperty("JTextField.placeholderText",
                "repite la contraseña");

        JCheckBox chkVer = new JCheckBox("Mostrar contraseña");
        chkVer.addActionListener(e -> {
            char ec = chkVer.isSelected() ? (char) 0 : '•';
            txtPwdAdmin.setEchoChar(ec);
            txtPwdAdminConfirm.setEchoChar(ec);
        });

        agregarCampos(p, desc, txtUsuarioAdmin, txtPwdAdmin, txtPwdAdminConfirm, chkVer);
        return p;
    }

    private JPanel seccionCajero() {
        JPanel p = UiHelper.tarjeta("Cajero");
        p.setLayout(new GridBagLayout());

        JLabel desc = new JLabel("<html><i>Solo ventas e historial de lectura.</i></html>");
        desc.setForeground(Color.GRAY);
        desc.setFont(desc.getFont().deriveFont(11f));

        txtUsuarioCajero = new JTextField(18);
        txtUsuarioCajero.putClientProperty("JTextField.placeholderText",
                "mín. 3 caracteres, sin espacios");

        txtPwdCajero = new JPasswordField(18);
        txtPwdCajero.putClientProperty("JTextField.placeholderText",
                "mín. 8 caracteres");

        txtPwdCajeroConfirm = new JPasswordField(18);
        txtPwdCajeroConfirm.putClientProperty("JTextField.placeholderText",
                "repite la contraseña");

        JCheckBox chkVer = new JCheckBox("Mostrar contraseña");
        chkVer.addActionListener(e -> {
            char ec = chkVer.isSelected() ? (char) 0 : '•';
            txtPwdCajero.setEchoChar(ec);
            txtPwdCajeroConfirm.setEchoChar(ec);
        });

        agregarCampos(p, desc, txtUsuarioCajero, txtPwdCajero, txtPwdCajeroConfirm, chkVer);
        return p;
    }

    private void agregarCampos(JPanel p, JLabel desc, JTextField usuario,
            JPasswordField pwd, JPasswordField confirm,
            JCheckBox chkVer) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 4, 3, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        g.weightx = 1;
        p.add(desc, g);

        g.gridwidth = 1;

        g.gridx = 0;
        g.gridy = 1;
        g.weightx = 0;
        p.add(new JLabel("Usuario:"), g);
        g.gridx = 1;
        g.weightx = 1;
        p.add(usuario, g);

        g.gridx = 0;
        g.gridy = 2;
        g.weightx = 0;
        p.add(new JLabel("Contraseña:"), g);
        g.gridx = 1;
        g.weightx = 1;
        p.add(pwd, g);

        g.gridx = 0;
        g.gridy = 3;
        g.weightx = 0;
        p.add(new JLabel("Repetir:"), g);
        g.gridx = 1;
        g.weightx = 1;
        p.add(confirm, g);

        g.gridx = 1;
        g.gridy = 4;
        p.add(chkVer, g);
    }

    private JPanel construirPie() {
        JPanel pie = new JPanel(new BorderLayout(8, 10));

        JPanel casillas = new JPanel();
        casillas.setLayout(new BoxLayout(casillas, BoxLayout.Y_AXIS));

        chkTerminos = new JCheckBox(
                "Acepto los términos y condiciones de uso de MarketSoft NRUS.");
        chkTerminos.setToolTipText("Requisito obligatorio para continuar.");

        chkDonar = new JCheckBox(
                "Vsita nuestro sitio oficial y apoyanos con el monto que desees.");
        chkDonar.setToolTipText(
                "Al marcarla se abrirá el navegador con nuestra pagina web.");

        chkTerminos.addItemListener(e -> actualizarEstadoBoton());

        chkDonar.addActionListener(e -> {
            if (chkDonar.isSelected()) {
                abrirNavegador(URL_DONACION);
            }
            actualizarEstadoBoton();
        });

        casillas.add(chkTerminos);
        casillas.add(Box.createRigidArea(new Dimension(0, 4)));
        casillas.add(chkDonar);
        pie.add(casillas, BorderLayout.NORTH);

        btnCrear = new JButton("Crear cuentas y continuar");
        btnCrear.setBackground(new Color(0x1565C0));
        btnCrear.setForeground(Color.WHITE);
        btnCrear.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCrear.setPreferredSize(new Dimension(0, 46));
        btnCrear.setIcon(Iconos.blanco(FontAwesomeSolid.CHECK_CIRCLE, Iconos.MD));
        btnCrear.setIconTextGap(8);
        btnCrear.setEnabled(false);
        btnCrear.addActionListener(e -> crearCuentas());
        pie.add(btnCrear, BorderLayout.SOUTH);

        return pie;
    }

    private void actualizarEstadoBoton() {
        if (btnCrear == null) {
            return;
        }
        btnCrear.setEnabled(chkTerminos.isSelected() && chkDonar.isSelected());
    }

    private void abrirNavegador(String url) {
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudo abrir el navegador automáticamente.\n"
                        + "Visita manualmente:\n" + url,
                        "Abrir navegador", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo abrir el navegador.\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void crearCuentas() {
        if (!chkTerminos.isSelected() || !chkDonar.isSelected()) {
            JOptionPane.showMessageDialog(this,
                    "Debes aceptar los términos y condiciones y confirmar la donación\n"
                    + "para poder crear las cuentas.",
                    "Requisitos pendientes", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String uAdmin = txtUsuarioAdmin.getText().trim();
        String uCajero = txtUsuarioCajero.getText().trim();

        char[] pAdmin = txtPwdAdmin.getPassword();
        char[] cAdmin = txtPwdAdminConfirm.getPassword();
        char[] pCajero = txtPwdCajero.getPassword();
        char[] cCajero = txtPwdCajeroConfirm.getPassword();

        try {
            String error = validar(uAdmin, pAdmin, cAdmin, uCajero, pCajero, cCajero);
            if (error != null) {
                JOptionPane.showMessageDialog(this, error,
                        "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            boolean ok = usuarioController.crearUsuariosIniciales(uAdmin, pAdmin, uCajero, pCajero);
            setCursor(Cursor.getDefaultCursor());

            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "✓ Cuentas creadas correctamente.\n\n"
                        + "Inicia sesión con:\n"
                        + "   • Admin:  " + uAdmin + "\n"
                        + "   • Cajero: " + uCajero,
                        "Listo", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new LoginView().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudieron crear las cuentas.\n"
                        + "Revisa la consola para más detalles.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } finally {
            Arrays.fill(pAdmin, '\0');
            Arrays.fill(cAdmin, '\0');
            Arrays.fill(pCajero, '\0');
            Arrays.fill(cCajero, '\0');
        }
    }

    private String validar(String uAdmin, char[] pAdmin, char[] cAdmin,
            String uCajero, char[] pCajero, char[] cCajero) {
        if (uAdmin.length() < 3) {
            return "El usuario administrador debe tener al menos 3 caracteres.";
        }
        if (uCajero.length() < 3) {
            return "El usuario cajero debe tener al menos 3 caracteres.";
        }
        if (uAdmin.contains(" ")) {
            return "El usuario administrador no puede contener espacios.";
        }
        if (uCajero.contains(" ")) {
            return "El usuario cajero no puede contener espacios.";
        }
        if (uAdmin.equalsIgnoreCase(uCajero)) {
            return "Los usuarios de admin y cajero deben ser distintos.";
        }

        if (pAdmin.length < 8) {
            return "La contraseña del admin debe tener al menos 8 caracteres.";
        }
        if (pCajero.length < 8) {
            return "La contraseña del cajero debe tener al menos 8 caracteres.";
        }

        if (!Arrays.equals(pAdmin, cAdmin)) {
            return "Las contraseñas del admin no coinciden.";
        }
        if (!Arrays.equals(pCajero, cCajero)) {
            return "Las contraseñas del cajero no coinciden.";
        }

        if (esIgualAUsuario(pAdmin, uAdmin)) {
            return "La contraseña del admin no puede ser igual al usuario.";
        }
        if (esIgualAUsuario(pCajero, uCajero)) {
            return "La contraseña del cajero no puede ser igual al usuario.";
        }

        if (Arrays.equals(pAdmin, pCajero)) {
            return "Las contraseñas de admin y cajero deben ser distintas.";
        }

        return null;
    }

    private boolean esIgualAUsuario(char[] pwd, String usuario) {
        if (pwd.length != usuario.length()) {
            return false;
        }
        for (int i = 0; i < pwd.length; i++) {
            if (Character.toLowerCase(pwd[i]) != Character.toLowerCase(usuario.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
