package banking;

import java.awt.GridLayout;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import banking.service.BankManager;
import banking.storage.DatabaseConfig;
import banking.storage.FileBankStorage;
import banking.storage.PostgresBankStorage;
import banking.ui.BankGUI;

/**
 * Application entry point for the Group 3 Banking Management System GUI
 * backed by PostgreSQL.
 */
public class Main {
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                BankManager bankManager = initializeManagerWithPrompt();
                if (bankManager != null) {
                    BankGUI gui = new BankGUI(bankManager);
                    gui.setVisible(true);
                }
            }
        });
    }

    private static BankManager initializeManagerWithPrompt() {
        DatabaseConfig config = new DatabaseConfig();

        while (true) {
            BankManager pgManager = new BankManager(new PostgresBankStorage(config));
            try {
                pgManager.initialize();
                return pgManager;
            } catch (Exception ex) {
                String[] options = {
                        "Configure PostgreSQL",
                        "Retry Connection",
                        "Use Local File Fallback",
                        "Exit"
                };
                String message = "Could not connect to PostgreSQL database.\n\n"
                        + "URL: " + config.getUrl() + "\n"
                        + "Reason: " + ex.getMessage() + "\n\n"
                        + "Make sure PostgreSQL is running, database 'banking_db' exists,\n"
                        + "and the PostgreSQL JDBC driver (.jar) is in lib/.";

                int choice = JOptionPane.showOptionDialog(
                        null,
                        message,
                        "PostgreSQL Connection Required",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        options,
                        options[0]);

                if (choice == 0) {
                    if (!promptAndSaveConfig(config)) {
                        return null;
                    }
                } else if (choice == 1) {
                    config.load();
                } else if (choice == 2) {
                    BankManager fileManager = new BankManager(new FileBankStorage("data"));
                    try {
                        fileManager.initialize();
                        return fileManager;
                    } catch (Exception fileEx) {
                        JOptionPane.showMessageDialog(
                                null,
                                "Local file fallback also failed: " + fileEx.getMessage(),
                                "Startup Error",
                                JOptionPane.ERROR_MESSAGE);
                        return null;
                    }
                } else {
                    return null;
                }
            }
        }
    }

    private static boolean promptAndSaveConfig(DatabaseConfig config) {
        JTextField urlField = new JTextField(config.getUrl(), 28);
        JTextField userField = new JTextField(config.getUsername(), 28);
        JPasswordField passField = new JPasswordField(config.getPassword(), 28);

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("PostgreSQL JDBC URL:"));
        panel.add(urlField);
        panel.add(new JLabel("Username:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);

        int res = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Configure PostgreSQL Connection",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return true;
        }

        config.setUrl(urlField.getText());
        config.setUsername(userField.getText());
        config.setPassword(new String(passField.getPassword()));
        try {
            config.save();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Warning: Failed to write db.properties: " + e.getMessage(),
                    "Config Warning",
                    JOptionPane.WARNING_MESSAGE);
        }
        return true;
    }
}
