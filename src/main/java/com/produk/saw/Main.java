package com.produk.saw;

import com.produk.saw.ui.LoginFrame;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Main class for SPK Produk application
 */
public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    
    /**
     * Main method to start the application
     * @param args command line arguments
     */
    public static void main(String[] args) {
        // Set look and feel to FlatLaf
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (UnsupportedLookAndFeelException ex) {
            LOGGER.log(Level.WARNING, "Failed to initialize FlatLaf look and feel", ex);
        }
        
        // Start the application on the EDT
        SwingUtilities.invokeLater(() -> {
            try {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Error starting application", ex);
                JOptionPane.showMessageDialog(null, 
                        "Error starting application: " + ex.getMessage(), 
                        "Application Error", 
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
