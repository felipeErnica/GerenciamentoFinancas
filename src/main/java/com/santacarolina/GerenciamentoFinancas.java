package com.santacarolina;

import java.awt.Font;
import java.util.Locale;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import com.formdev.flatlaf.util.SystemInfo;
import com.santacarolina.areas.user.login.LoginForm;
import com.santacarolina.updater.UpdateCoordinator;
import com.santacarolina.util.SingleInstanceLock;

public class GerenciamentoFinancas {

    public static void main(String[] args) {
        Locale.setDefault(Locale.of("pt", "BR"));
        SwingUtilities.invokeLater(() -> new GerenciamentoFinancas().runApp());
    }

    private void runApp() {
        setStyle();
        if (!SingleInstanceLock.tryAcquire()) {
            JOptionPane.showMessageDialog(
                    null,
                    "A aplicação já está aberta!",
                    "Gerenciamento de Finanças",
                    JOptionPane.INFORMATION_MESSAGE
            );
            System.exit(0);
            return;
        }
        UpdateCoordinator.checkOnStartupAsync();
        LoginForm.open();
    }

    public static void setStyle() {
        FlatRobotoFont.install();
        FlatLaf.registerCustomDefaultsSource("themes");
        FlatLightLaf.setup();

        JFrame.setDefaultLookAndFeelDecorated(true);
        JDialog.setDefaultLookAndFeelDecorated(true);

        UIManager.put("defaultFont", new Font(FlatRobotoFont.FAMILY_LIGHT, Font.PLAIN, 13));
    }

}
