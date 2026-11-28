// File: app/AppLauncher.java
package app;

import ui.swing.LoginFrame;

import javax.swing.*;

/**
 * AppLauncher — Entry point for the Swing GUI application.
 *
 * Run this class to start the GUI version of VSMS.
 * (MainApp.java starts the console version.)
 */
public class AppLauncher {

    public static void main(String[] args) {
        // Use system look-and-feel so it looks native on Windows/Mac/Linux
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Falls back to default Swing look-and-feel — no problem
        }

        // Always start Swing on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}