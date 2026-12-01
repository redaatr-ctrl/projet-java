package com.gestioncommerce;

import dta.frame.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Swing utilisera son apparence par défaut si le thème système n'est pas disponible.
            }
            new LoginFrame().setVisible(true);
        });
    }
}
