package marketsoft_nrus;

import com.formdev.flatlaf.FlatLightLaf;
import marketsoft.config.ConexionSQLite;
import marketsoft.controller.UsuarioController;
import marketsoft.view.LoginView;
import marketsoft.view.SetupInicialView;
import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args) {
        FlatLightLaf.setup();

        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.rowHeight", 26);
        UIManager.put("TabbedPane.tabHeight", 32);

        Font base = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("defaultFont", base);

        SwingUtilities.invokeLater(() -> {
            
            ConexionSQLite.getConexion();

            boolean primerUso = new UsuarioController().esPrimerUso();

            if (primerUso) {
                new SetupInicialView().setVisible(true);
            } else {
                new LoginView().setVisible(true);
            }
        });
    }
}
