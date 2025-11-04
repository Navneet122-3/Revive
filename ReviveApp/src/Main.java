import ui.MainWindow;
import model.Database;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting REVIVE App...");
        
        try {
            // Initialize database connection
            System.out.println("Initializing database...");
            Database.initialize();
            System.out.println("Database initialized successfully.");
        } catch (Exception e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
        
        // Start the Swing UI on the Event Dispatch Thread
        System.out.println("Launching GUI...");
        SwingUtilities.invokeLater(() -> {
            try {
                MainWindow window = new MainWindow();
                window.setVisible(true);
                window.toFront();
                window.repaint();
                System.out.println("GUI window opened successfully.");
            } catch (Exception e) {
                System.err.println("Failed to create GUI: " + e.getMessage());
                e.printStackTrace();
            }
        });
        
        // Add shutdown hook to close database connection
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            Database.close();
            System.out.println("Database connection closed.");
        }));
    }
}
