package diabetease;

import diabetease.ui.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Seteaza Look and Feel pentru sistemul de operare
        // Look and Feel sunt teme grafice predefinite pentru UI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Nu s-a putut seta Look and Feel: " + e.getMessage());
        }

        // Porneste aplicatia in thread-ul de event-dispatching, adica UI thread
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}