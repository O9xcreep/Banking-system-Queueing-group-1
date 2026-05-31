package bankqueueapp;

/**
 * Bank Queue Management System
 * Main entry point
 * Group 1 - Banking Queue Simulation
 */
public class BankQueueApp {
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
