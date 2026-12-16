package app;

import java.sql.Connection;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import controller.MainController;
import model.DBConnection;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
                // fall back to the default look and feel
            }

            try (Connection c = DBConnection.getConnection()) {
                c.isValid(2); // connection test only
                new MainController().start();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Cannot connect to the database.\nIs MySQL running and bill_split_db created?\n\n" + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
