package com.produk.saw.ui;

import com.produk.saw.dao.UserDAO;
import com.produk.saw.model.User;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Login frame for user authentication
 */
public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnExit;
    private JLabel lblLogo;
    
    private final UserDAO userDAO;
    
    /**
     * Constructor
     */
    public LoginFrame() {
        userDAO = new UserDAO();
        
        initComponents();
        setupLayout();
        setupListeners();
        
        setTitle("Login - SPK Produk Terbaik");
        setSize(400, 500);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    /**
     * Initialize components
     */
    private void initComponents() {
        txtUsername = new JTextField(20);
        txtPassword = new JPasswordField(20);
        btnLogin = new JButton("Login");
        btnExit = new JButton("Exit");
        
        // Load logo image
        ImageIcon logoIcon = null;
        try {
            // Try to load from resources folder
            java.net.URL imgURL = getClass().getClassLoader().getResource("images/logo.png");
            if (imgURL != null) {
                logoIcon = new ImageIcon(imgURL);
            } else {
                // Try to load from file system as fallback
                logoIcon = new ImageIcon("src/main/java/resources/images/logo.png");
            }
            
            // Scale image if loaded successfully
            if (logoIcon.getIconWidth() > 0) {
                Image img = logoIcon.getImage();
                // Scale image to fit nicely (adjust size as needed)
                Image scaledImg = img.getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                logoIcon = new ImageIcon(scaledImg);
            } else {
                System.err.println("Warning: Logo image not found or invalid.");
            }
        } catch (Exception e) {
            System.err.println("Error loading logo image: " + e.getMessage());
        }
        
        lblLogo = new JLabel(logoIcon);
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Set Login button as default
        getRootPane().setDefaultButton(btnLogin);
    }
    
    /**
     * Setup layout
     */
    private void setupLayout() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Logo panel
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.add(lblLogo, BorderLayout.CENTER);
        
        // Create title panel with application name
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        
        JLabel lblTitle = new JLabel("Sistem Pendukung Keputusan");
        JLabel lblSubtitle = new JLabel("untuk menentukan produk terbaik dengan menggunakan metode SAW pada toko Safa Outdoor");
        
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        // Center alignment for both labels
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add to panel
        titlePanel.add(lblTitle);
        titlePanel.add(Box.createVerticalStrut(5));  // Add some spacing between labels
        titlePanel.add(lblSubtitle);
        
        // Combine logo and title
        JPanel headerPanel = new JPanel(new BorderLayout(0, 10));
        headerPanel.add(logoPanel, BorderLayout.CENTER);
        headerPanel.add(titlePanel, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Login form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Login"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1;
        formPanel.add(txtPassword, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnExit);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    /**
     * Setup event listeners
     */
    private void setupListeners() {
        // Login button action
        btnLogin.addActionListener(e -> login());
        
        // Exit button action
        btnExit.addActionListener(e -> System.exit(0));
        
        // Enter key in password field
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    login();
                }
            }
        });
    }
    
    /**
     * Handle login process
     */
    private void login() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "Username dan password tidak boleh kosong", 
                    "Login Error", 
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        User user = userDAO.authenticate(username, password);
        
        if (user != null) {
            // Login successful
            JOptionPane.showMessageDialog(this, 
                    "Login berhasil! Selamat datang, " + user.getNamaLengkap(), 
                    "Login Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            
            // Open main frame
            SwingUtilities.invokeLater(() -> {
                MainFrame mainFrame = new MainFrame(user);
                mainFrame.setVisible(true);
                dispose();
            });
        } else {
            // Login failed
            JOptionPane.showMessageDialog(this, 
                    "Username atau password salah", 
                    "Login Error", 
                    JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }
    
    /**
     * Main entry point for testing
     */
    public static void main(String[] args) {
        // Set FlatLaf look and feel
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }
        
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
