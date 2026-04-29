import ui.LoginUI;
import util.DBConnection;

import javax.swing.*;
import java.sql.Connection;

/**
 * ╔══════════════════════════════════════════════════════╗
 *  BookHub — Desktop Book Management System
 *  Tech: Core Java · JDBC · MySQL · Java Swing
 * ╚══════════════════════════════════════════════════════╝
 *
 * HOW TO RUN
 * ──────────
 * 1. Run database_setup.sql in MySQL to create the DB and seed data.
 * 2. Update util/DBConnection.java with your MySQL credentials.
 * 3. Add mysql-connector-j-x.x.x.jar to your classpath.
 * 4. Compile:
 *      javac -cp .;mysql-connector-j.jar **\/*.java   (Windows)
 *      javac -cp .:mysql-connector-j.jar $(find . -name "*.java")  (Linux/Mac)
 * 5. Run:
 *      java -cp .;mysql-connector-j.jar Main   (Windows)
 *      java -cp .:mysql-connector-j.jar Main   (Linux/Mac)
 *
 * Default Admin Login:
 *   Email:    admin@bookhub.com
 *   Password: admin123
 */
public class Main {

    public static void main(String[] args) {
        // Test DB connection before launching UI
        try {
            Connection conn = DBConnection.getConnection();
            if (conn != null) {
                System.out.println("✔ Database connected successfully.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Cannot connect to database!\n\n" + e.getMessage() +
                "\n\nPlease check util/DBConnection.java credentials.",
                "Database Error", JOptionPane.ERROR_MESSAGE);
            System.err.println("DB Error: " + e.getMessage());
            System.exit(1);
        }

        // Launch Swing UI on the Event Dispatch Thread (best practice)
        SwingUtilities.invokeLater(() -> {
            try {
                // Use system look-and-feel as base
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginUI();
        });
    }
}
