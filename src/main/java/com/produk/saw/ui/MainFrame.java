package com.produk.saw.ui;

import com.produk.saw.algorithm.SAWCalculator;
import com.produk.saw.dao.HasilSawDAO;
import com.produk.saw.dao.KriteriaDAO;
import com.produk.saw.dao.NilaiProdukDAO;
import com.produk.saw.dao.ProdukDAO;
import com.produk.saw.model.HasilSaw;
import com.produk.saw.model.Kriteria;
import com.produk.saw.model.NilaiProduk;
import com.produk.saw.model.Produk;
import com.produk.saw.model.User;
import com.produk.saw.ui.dialog.KriteriaDialog;
import com.produk.saw.ui.dialog.NilaiProdukDialog;
import com.produk.saw.ui.dialog.ProdukDialog;
import com.produk.saw.util.PDFReportGenerator;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.Desktop;
import java.awt.Image;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Main application frame
 */
public class MainFrame extends JFrame {
    private final User currentUser;
    private final ProdukDAO produkDAO;
    private final KriteriaDAO kriteriaDAO;
    private final NilaiProdukDAO nilaiProdukDAO;
    private final HasilSawDAO hasilSawDAO;
    
    private JTabbedPane tabbedPane;
    private JTable tableProduk;
    private JTable tableHasil;
    private DefaultTableModel hasilTableModel;
    private ChartPanel chartPanel;
    
    /**
     * Constructor
     * @param user current logged in user
     */
    public MainFrame(User user) {
        this.currentUser = user;
        this.produkDAO = new ProdukDAO();
        this.kriteriaDAO = new KriteriaDAO();
        this.nilaiProdukDAO = new NilaiProdukDAO();
        this.hasilSawDAO = new HasilSawDAO();
        
        initComponents();
        setupLayout();
        loadLatestResults();
        
        setTitle("SPK Pemilihan Produk Terbaik - Simple Additive Weighting");
        setSize(1000, 700);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    /**
     * Initialize components
     */
    private void initComponents() {
        tabbedPane = new JTabbedPane();
        
        // Create table models
        hasilTableModel = new DefaultTableModel(
                new Object[][] {},
                new String[] {"Peringkat", "ID Produk", "Nama Produk", "Nilai Akhir"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableHasil = new JTable(hasilTableModel);
        
        // Create chart panel (initially empty)
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        JFreeChart chart = ChartFactory.createBarChart(
                "Hasil Perhitungan SAW", 
                "Produk", 
                "Nilai Akhir", 
                dataset,
                PlotOrientation.VERTICAL, 
                true, 
                true, 
                false);
        
        chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 500));
    }
    
    /**
     * Setup layout
     */
    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Header panel with user info and logout button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblWelcome = new JLabel("Selamat datang, " + currentUser.getNamaLengkap() + " (" + currentUser.getRole() + ")");
        headerPanel.add(lblWelcome, BorderLayout.WEST);
        
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());
        headerPanel.add(btnLogout, BorderLayout.EAST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Create tabs
        createDashboardTab();
        createProdukTab();
        createKriteriaTab();
        createNilaiProdukTab();
        createHitungSAWTab();
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
    }
    
    /**
     * Create dashboard tab
     */
    private void createDashboardTab() {
        JPanel dashboardPanel = new JPanel(new BorderLayout());
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Header panel with logo and title
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        
        // Add logo
        JLabel lblLogo = new JLabel();
        try {
            // Try to load from resources folder
            java.net.URL imgURL = getClass().getClassLoader().getResource("images/logo.png");
            if (imgURL != null) {
                ImageIcon logoIcon = new ImageIcon(imgURL);
                lblLogo.setIcon(logoIcon);
            } else {
                // Try to load from file system as fallback
                ImageIcon logoIcon = new ImageIcon("src/main/java/resources/images/logo.png");
                if (logoIcon.getIconWidth() > 0) {
                    // Scale image to fit nicely
                    Image img = logoIcon.getImage();
                    Image scaledImg = img.getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                    lblLogo.setIcon(new ImageIcon(scaledImg));
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading logo image: " + e.getMessage());
        }
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(lblLogo);
        
        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        
        JLabel lblTitle = new JLabel("SISTEM PENDUKUNG KEPUTUSAN PEMILIHAN PRODUK TERBAIK");
       // JLabel lblSubtitle = new JLabel("PEMILIHAN PRODUK TERBAIK");
        JLabel lblMethod = new JLabel("MENGGUNAKAN METODE SIMPLE ADDITIVE WEIGHTING (SAW) PADA Safa Outdoor");
        
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        //lblSubtitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblMethod.setFont(new Font("SansSerif", Font.ITALIC, 14));
        
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
       // lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblMethod.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        titlePanel.add(lblTitle);
        titlePanel.add(Box.createVerticalStrut(5));
        // titlePanel.add(lblSubtitle);
        //titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(lblMethod);
        titlePanel.add(Box.createVerticalStrut(20));
        
        headerPanel.add(titlePanel);
        
        dashboardPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Dashboard content
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        
        // Results table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Hasil Perankingan Terbaru"));
        
        JScrollPane scrollPane = new JScrollPane(tableHasil);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // Results chart
        JPanel graphPanel = new JPanel(new BorderLayout());
        graphPanel.setBorder(BorderFactory.createTitledBorder("Grafik Hasil Perankingan"));
        
        graphPanel.add(chartPanel, BorderLayout.CENTER);
        
        contentPanel.add(tablePanel);
        contentPanel.add(graphPanel);
        
        dashboardPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton btnPrint = new JButton("Cetak Laporan");
        btnPrint.addActionListener(e -> printReport());
        buttonPanel.add(btnPrint);
        
        JButton btnRefresh = new JButton("Refresh Data");
        btnRefresh.addActionListener(e -> loadLatestResults());
        buttonPanel.add(btnRefresh);
        
        JButton btnHitung = new JButton("Hitung SAW Baru");
        btnHitung.addActionListener(e -> tabbedPane.setSelectedIndex(4)); // Switch to Hitung SAW tab
        buttonPanel.add(btnHitung);
        
        dashboardPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        tabbedPane.addTab("Dashboard", dashboardPanel);
    }
    
    /**
     * Create produk tab
     */
    private void createProdukTab() {
        JPanel produkPanel = new JPanel(new BorderLayout());
        produkPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblTitle = new JLabel("Daftar Produk");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        produkPanel.add(lblTitle, BorderLayout.NORTH);
        
        // Create table model for produk
        DefaultTableModel produkTableModel = new DefaultTableModel(
                new Object[][] {},
                new String[] {"ID", "Nama Produk", "Kategori", "Deskripsi"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // Load data into table
        produkDAO.getAllProduk().forEach(produk -> {
            produkTableModel.addRow(new Object[] {
                    produk.getIdProduk(),
                    produk.getNamaProduk(),
                    produk.getKategoriProduk(),
                    produk.getDeskripsi()
            });
        });
        
        tableProduk = new JTable(produkTableModel);
        JScrollPane scrollPane = new JScrollPane(tableProduk);
        produkPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton btnPrintProduk = new JButton("Cetak Detail Produk");
        btnPrintProduk.addActionListener(e -> {
            int selectedRow = tableProduk.getSelectedRow();
            if (selectedRow >= 0) {
                String id = (String) tableProduk.getValueAt(selectedRow, 0);
                printProductReport(produkDAO.getProdukById(id));
            } else {
                JOptionPane.showMessageDialog(this, 
                        "Silakan pilih produk yang akan dicetak detailnya", 
                        "Cetak Detail Produk", 
                        JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonPanel.add(btnPrintProduk);
        
        if ("admin".equals(currentUser.getRole())) {
            JButton btnTambah = new JButton("Tambah Produk");
            btnTambah.addActionListener(e -> showProdukDialog(null));
            buttonPanel.add(btnTambah);
            
            JButton btnEdit = new JButton("Edit Produk");
            btnEdit.addActionListener(e -> {
                int selectedRow = tableProduk.getSelectedRow();
                if (selectedRow >= 0) {
                    String id = (String) tableProduk.getValueAt(selectedRow, 0);
                    showProdukDialog(produkDAO.getProdukById(id));
                } else {
                    JOptionPane.showMessageDialog(this, 
                            "Silakan pilih produk yang akan diedit", 
                            "Edit Produk", 
                            JOptionPane.WARNING_MESSAGE);
                }
            });
            buttonPanel.add(btnEdit);
            
            JButton btnHapus = new JButton("Hapus Produk");
            btnHapus.addActionListener(e -> {
                int selectedRow = tableProduk.getSelectedRow();
                if (selectedRow >= 0) {
                    String id = (String) tableProduk.getValueAt(selectedRow, 0);
                    if (JOptionPane.showConfirmDialog(this, 
                            "Apakah Anda yakin ingin menghapus produk ini?", 
                            "Hapus Produk", 
                            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                        if (produkDAO.deleteProduk(id)) {
                            produkTableModel.removeRow(selectedRow);
                            JOptionPane.showMessageDialog(this, 
                                    "Produk berhasil dihapus", 
                                    "Hapus Produk", 
                                    JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(this, 
                                    "Gagal menghapus produk", 
                                    "Hapus Produk", 
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(this, 
                            "Silakan pilih produk yang akan dihapus", 
                            "Hapus Produk", 
                            JOptionPane.WARNING_MESSAGE);
                }
            });
            buttonPanel.add(btnHapus);
        }
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshProdukTable(produkTableModel));
        buttonPanel.add(btnRefresh);
        
        produkPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        tabbedPane.addTab("Produk", produkPanel);
    }
    
    /**
     * Create kriteria tab
     */
    private void createKriteriaTab() {
        JPanel kriteriaPanel = new JPanel(new BorderLayout());
        kriteriaPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblTitle = new JLabel("Daftar Kriteria");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        kriteriaPanel.add(lblTitle, BorderLayout.NORTH);
        
        // Create table model for kriteria
        DefaultTableModel kriteriaTableModel = new DefaultTableModel(
                new Object[][] {},
                new String[] {"ID", "Nama Kriteria", "Atribut", "Bobot (%)"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // Load data into table
        kriteriaDAO.getAllKriteria().forEach(kriteria -> {
            kriteriaTableModel.addRow(new Object[] {
                    kriteria.getIdKriteria(),
                    kriteria.getNamaKriteria(),
                    kriteria.getAtribut(),
                    kriteria.getBobot()
            });
        });
        
        JTable tableKriteria = new JTable(kriteriaTableModel);
        JScrollPane scrollPane = new JScrollPane(tableKriteria);
        kriteriaPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton btnPrintKriteria = new JButton("Cetak Laporan Kriteria");
        btnPrintKriteria.addActionListener(e -> printKriteriaReport());
        buttonPanel.add(btnPrintKriteria);
        
        if ("admin".equals(currentUser.getRole())) {
            JButton btnTambah = new JButton("Tambah Kriteria");
            btnTambah.addActionListener(e -> showKriteriaDialog(null));
            buttonPanel.add(btnTambah);
            
            JButton btnEdit = new JButton("Edit Kriteria");
            btnEdit.addActionListener(e -> {
                int selectedRow = tableKriteria.getSelectedRow();
                if (selectedRow >= 0) {
                    String id = (String) tableKriteria.getValueAt(selectedRow, 0);
                    showKriteriaDialog(kriteriaDAO.getKriteriaById(id));
                } else {
                    JOptionPane.showMessageDialog(this, 
                            "Silakan pilih kriteria yang akan diedit", 
                            "Edit Kriteria", 
                            JOptionPane.WARNING_MESSAGE);
                }
            });
            buttonPanel.add(btnEdit);
            
            JButton btnHapus = new JButton("Hapus Kriteria");
            btnHapus.addActionListener(e -> {
                int selectedRow = tableKriteria.getSelectedRow();
                if (selectedRow >= 0) {
                    String id = (String) tableKriteria.getValueAt(selectedRow, 0);
                    if (JOptionPane.showConfirmDialog(this, 
                            "Apakah Anda yakin ingin menghapus kriteria ini?", 
                            "Hapus Kriteria", 
                            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                        if (kriteriaDAO.deleteKriteria(id)) {
                            kriteriaTableModel.removeRow(selectedRow);
                            JOptionPane.showMessageDialog(this, 
                                    "Kriteria berhasil dihapus", 
                                    "Hapus Kriteria", 
                                    JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(this, 
                                    "Gagal menghapus kriteria", 
                                    "Hapus Kriteria", 
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(this, 
                            "Silakan pilih kriteria yang akan dihapus", 
                            "Hapus Kriteria", 
                            JOptionPane.WARNING_MESSAGE);
                }
            });
            buttonPanel.add(btnHapus);
        }
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshKriteriaTable(kriteriaTableModel));
        buttonPanel.add(btnRefresh);
        
        kriteriaPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        tabbedPane.addTab("Kriteria", kriteriaPanel);
    }
    
    /**
     * Create nilai produk tab
     */
    private void createNilaiProdukTab() {
        JPanel nilaiPanel = new JPanel(new BorderLayout());
        nilaiPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblTitle = new JLabel("Nilai Produk per Kriteria");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        nilaiPanel.add(lblTitle, BorderLayout.NORTH);
        
        // Create table model for nilai produk
        DefaultTableModel nilaiTableModel = new DefaultTableModel(
                new Object[][] {},
                new String[] {"ID Produk", "Nama Produk", "ID Kriteria", "Nama Kriteria", "Nilai", "Keterangan"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // Load data into table
        nilaiProdukDAO.getAllNilaiProdukComplete().forEach(nilai -> {
            nilaiTableModel.addRow(new Object[] {
                    nilai.getIdProduk(),
                    nilai.getNamaProduk(),
                    nilai.getIdKriteria(),
                    nilai.getNamaKriteria(),
                    nilai.getNilai(),
                    nilai.getKeterangan() + " (" + nilai.getSingkatan() + ")"
            });
        });
        
        JTable tableNilai = new JTable(nilaiTableModel);
        JScrollPane scrollPane = new JScrollPane(tableNilai);
        nilaiPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton btnPrintNilai = new JButton("Cetak Laporan Nilai");
        btnPrintNilai.addActionListener(e -> printNilaiProdukReport());
        buttonPanel.add(btnPrintNilai);
        
        if ("admin".equals(currentUser.getRole())) {
            JButton btnTambah = new JButton("Tambah/Edit Nilai");
            btnTambah.addActionListener(e -> showNilaiProdukDialog());
            buttonPanel.add(btnTambah);
        }
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshNilaiProdukTable(nilaiTableModel));
        buttonPanel.add(btnRefresh);
        
        nilaiPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        tabbedPane.addTab("Nilai Produk", nilaiPanel);
    }
    
    /**
     * Create hitung SAW tab
     */
    private void createHitungSAWTab() {
        JPanel hitungPanel = new JPanel(new BorderLayout());
        hitungPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblTitle = new JLabel("Perhitungan Simple Additive Weighting (SAW)");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        hitungPanel.add(lblTitle, BorderLayout.NORTH);
        
        // Main panel with informative text
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblInfo = new JLabel("Tekan tombol \"Hitung SAW\" untuk melakukan perhitungan dan perankingan produk.");
        lblInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(lblInfo);
        
        mainPanel.add(Box.createVerticalStrut(10));
        
        JLabel lblWarning = new JLabel("Catatan: Pastikan semua produk telah memiliki nilai untuk semua kriteria.");
        lblWarning.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(lblWarning);
        
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Results table
        DefaultTableModel sawTableModel = new DefaultTableModel(
                new Object[][] {},
                new String[] {"Peringkat", "ID Produk", "Nama Produk", "Nilai Akhir"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable tableSAW = new JTable(sawTableModel);
        JScrollPane scrollPane = new JScrollPane(tableSAW);
        scrollPane.setPreferredSize(new Dimension(600, 300));
        mainPanel.add(scrollPane);
        
        hitungPanel.add(mainPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton btnHitung = new JButton("Hitung SAW");
        btnHitung.addActionListener(e -> {
            // Calculate SAW
            SAWCalculator calculator = new SAWCalculator();
            List<HasilSaw> hasilList = calculator.calculateSAW(currentUser.getIdUser());
            
            if (hasilList.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                        "Tidak dapat melakukan perhitungan. Pastikan semua produk memiliki nilai untuk semua kriteria.", 
                        "Perhitungan SAW", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Clear table
            sawTableModel.setRowCount(0);
            
            // Fill table with results
            for (HasilSaw hasil : hasilList) {
                sawTableModel.addRow(new Object[] {
                        hasil.getPeringkat(),
                        hasil.getIdProduk(),
                        hasil.getNamaProduk(),
                        String.format("%.4f", hasil.getNilaiAkhir())
                });
            }
            
            // Save results
            if (hasilSawDAO.saveHasilSaw(hasilList)) {
                JOptionPane.showMessageDialog(this, 
                        "Perhitungan SAW berhasil dan hasil telah disimpan.", 
                        "Perhitungan SAW", 
                        JOptionPane.INFORMATION_MESSAGE);
                
                // Refresh dashboard
                loadLatestResults();
            } else {
                JOptionPane.showMessageDialog(this, 
                        "Perhitungan SAW berhasil tetapi gagal menyimpan hasil.", 
                        "Perhitungan SAW", 
                        JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonPanel.add(btnHitung);
        
        hitungPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        tabbedPane.addTab("Hitung SAW", hitungPanel);
    }
    
    /**
     * Show produk dialog for adding or editing a produk
     * @param produk Produk object to edit, null for adding new produk
     */
    private void showProdukDialog(Object produkObj) {
        Produk produk = (Produk) produkObj;
        ProdukDialog dialog = new ProdukDialog(this, produk, currentUser);
        dialog.setVisible(true);
        
        if (dialog.isDataSaved()) {
            // Refresh the produk table
            DefaultTableModel model = (DefaultTableModel) tableProduk.getModel();
            refreshProdukTable(model);
        }
    }
    
    /**
     * Show kriteria dialog for adding or editing a kriteria
     * @param kriteria Kriteria object to edit, null for adding new kriteria
     */
    private void showKriteriaDialog(Object kriteriaObj) {
        Kriteria kriteria = (Kriteria) kriteriaObj;
        KriteriaDialog dialog = new KriteriaDialog(this, kriteria, currentUser);
        dialog.setVisible(true);
        
        if (dialog.isDataSaved()) {
            // Refresh the kriteria table
            // Get the component at tab index 2 (Kriteria tab)
            Component kriteriaTab = tabbedPane.getComponentAt(2);
            // Find the table inside the tab
            JScrollPane scrollPane = (JScrollPane) ((JPanel)kriteriaTab).getComponent(1);
            JTable tableKriteria = (JTable) scrollPane.getViewport().getView();
            DefaultTableModel model = (DefaultTableModel) tableKriteria.getModel();
            refreshKriteriaTable(model);
        }
    }
    
    /**
     * Show nilai produk dialog for managing nilai produk
     */
    private void showNilaiProdukDialog() {
        NilaiProdukDialog dialog = new NilaiProdukDialog(this, currentUser);
        dialog.setVisible(true);
        
        if (dialog.isDataSaved()) {
            // Refresh the nilai produk table
            // Get the component at tab index 3 (Nilai Produk tab)
            Component nilaiTab = tabbedPane.getComponentAt(3);
            // Find the table inside the tab
            JScrollPane scrollPane = (JScrollPane) ((JPanel)nilaiTab).getComponent(1);
            JTable tableNilai = (JTable) scrollPane.getViewport().getView();
            DefaultTableModel model = (DefaultTableModel) tableNilai.getModel();
            refreshNilaiProdukTable(model);
        }
    }
    
    /**
     * Refresh produk table
     * @param model Table model to refresh
     */
    private void refreshProdukTable(DefaultTableModel model) {
        model.setRowCount(0);
        
        produkDAO.getAllProduk().forEach(produk -> {
            model.addRow(new Object[] {
                    produk.getIdProduk(),
                    produk.getNamaProduk(),
                    produk.getKategoriProduk(),
                    produk.getDeskripsi()
            });
        });
    }
    
    /**
     * Refresh kriteria table
     * @param model Table model to refresh
     */
    private void refreshKriteriaTable(DefaultTableModel model) {
        model.setRowCount(0);
        
        kriteriaDAO.getAllKriteria().forEach(kriteria -> {
            model.addRow(new Object[] {
                    kriteria.getIdKriteria(),
                    kriteria.getNamaKriteria(),
                    kriteria.getAtribut(),
                    kriteria.getBobot()
            });
        });
    }
    
    /**
     * Refresh nilai produk table
     * @param model Table model to refresh
     */
    private void refreshNilaiProdukTable(DefaultTableModel model) {
        model.setRowCount(0);
        
        nilaiProdukDAO.getAllNilaiProdukComplete().forEach(nilai -> {
            model.addRow(new Object[] {
                    nilai.getIdProduk(),
                    nilai.getNamaProduk(),
                    nilai.getIdKriteria(),
                    nilai.getNamaKriteria(),
                    nilai.getNilai(),
                    nilai.getKeterangan() + " (" + nilai.getSingkatan() + ")"
            });
        });
    }
    
    /**
     * Load latest SAW calculation results
     */
    private void loadLatestResults() {
        // Clear table
        hasilTableModel.setRowCount(0);
        
        // Get latest results
        List<HasilSaw> hasilList = hasilSawDAO.getLatestHasilSaw();
        
        // Fill table with results
        for (HasilSaw hasil : hasilList) {
            hasilTableModel.addRow(new Object[] {
                    hasil.getPeringkat(),
                    hasil.getIdProduk(),
                    hasil.getNamaProduk(),
                    String.format("%.4f", hasil.getNilaiAkhir())
            });
        }
        
        // Update chart
        updateChart(hasilList);
    }
    
    /**
     * Update chart with SAW calculation results
     * @param hasilList List of HasilSaw objects
     */
    private void updateChart(List<HasilSaw> hasilList) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        for (HasilSaw hasil : hasilList) {
            dataset.addValue(hasil.getNilaiAkhir(), "Nilai Akhir", hasil.getIdProduk() + " - " + hasil.getNamaProduk());
        }
        
        JFreeChart chart = ChartFactory.createBarChart(
                "Hasil Perhitungan SAW", 
                "Produk", 
                "Nilai Akhir", 
                dataset,
                PlotOrientation.VERTICAL, 
                true, 
                true, 
                false);
        
        chartPanel.setChart(chart);
    }    
    
    /**
     * Logout and return to login screen
     */
    private void logout() {
        if (JOptionPane.showConfirmDialog(this, 
                "Apakah Anda yakin ingin logout?", 
                "Logout", 
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }
    
    /**
     * Print SAW calculation results as PDF report
     */
    private void printReport() {
        // Get latest results
        List<HasilSaw> hasilList = hasilSawDAO.getLatestHasilSaw();
        
        if (hasilList.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "Tidak ada hasil perhitungan untuk dicetak. Silakan lakukan perhitungan SAW terlebih dahulu.", 
                    "Cetak Laporan", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get leader name
        String leaderName = JOptionPane.showInputDialog(this, 
                "Masukkan nama pimpinan untuk laporan:", 
                "Nama Pimpinan", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (leaderName == null || leaderName.trim().isEmpty()) {
            leaderName = "Drs. Nama Pimpinan";  // Default value if not provided
        }
        
        // Show file chooser dialog
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan PDF");
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        fileChooser.setSelectedFile(new File("Laporan_SAW_Produk" + 
                new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".pdf"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Ensure file has .pdf extension
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            // Generate report
            PDFReportGenerator reportGenerator = new PDFReportGenerator();
            boolean success = reportGenerator.generateSAWReport(hasilList, filePath, currentUser, leaderName);
            
            if (success) {
                int response = JOptionPane.showConfirmDialog(this,
                        "Laporan berhasil disimpan. Apakah Anda ingin membuka laporan sekarang?",
                        "Laporan Berhasil",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE);
                
                if (response == JOptionPane.YES_OPTION) {
                    try {
                        File pdfFile = new File(filePath);
                        if (pdfFile.exists()) {
                            if (Desktop.isDesktopSupported()) {
                                Desktop.getDesktop().open(pdfFile);
                            } else {
                                JOptionPane.showMessageDialog(this,
                                        "Tidak dapat membuka file PDF secara otomatis. File tersimpan di: " + filePath,
                                        "Informasi",
                                        JOptionPane.INFORMATION_MESSAGE);
                            }
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this,
                                "Error saat mencoba membuka file PDF: " + ex.getMessage(),
                                "Buka Laporan",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan laporan. Silakan coba lagi.",
                        "Cetak Laporan",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Print detailed report for a single product
     * @param produk Produk object
     */
    private void printProductReport(Produk produk) {
        if (produk == null) {
            JOptionPane.showMessageDialog(this, 
                    "Tidak ada produk yang dipilih untuk dicetak.", 
                    "Cetak Laporan Produk", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get leader name
        String leaderName = JOptionPane.showInputDialog(this, 
                "Masukkan nama pimpinan untuk laporan:", 
                "Nama Pimpinan", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (leaderName == null || leaderName.trim().isEmpty()) {
            leaderName = "Drs. Nama Pimpinan";  // Default value if not provided
        }
        
        // Get nilai produk for this product
        List<NilaiProduk> nilaiList = nilaiProdukDAO.getNilaiProdukByProduk(produk.getIdProduk());
        List<Kriteria> kriteriaList = kriteriaDAO.getAllKriteria();
        
        // Show file chooser dialog
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan Detail Produk PDF");
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        fileChooser.setSelectedFile(new File("Laporan_Detail_Produk_" + produk.getIdProduk() + "_" + 
                new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".pdf"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Ensure file has .pdf extension
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            // Generate report
            PDFReportGenerator reportGenerator = new PDFReportGenerator();
            boolean success = reportGenerator.generateProductDetailReport(produk, nilaiList, kriteriaList, filePath, currentUser, leaderName);
            
            if (success) {
                int response = JOptionPane.showConfirmDialog(this,
                        "Laporan produk berhasil disimpan. Apakah Anda ingin membuka laporan sekarang?",
                        "Laporan Berhasil",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE);
                
                if (response == JOptionPane.YES_OPTION) {
                    try {
                        File pdfFile = new File(filePath);
                        if (pdfFile.exists()) {
                            if (Desktop.isDesktopSupported()) {
                                Desktop.getDesktop().open(pdfFile);
                            } else {
                                JOptionPane.showMessageDialog(this,
                                        "Tidak dapat membuka file PDF secara otomatis. File tersimpan di: " + filePath,
                                        "Informasi",
                                        JOptionPane.INFORMATION_MESSAGE);
                            }
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this,
                                "Error saat mencoba membuka file PDF: " + ex.getMessage(),
                                "Buka Laporan",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan laporan detail produk. Silakan coba lagi.",
                        "Cetak Laporan Produk",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Print criteria report as PDF
     */
    private void printKriteriaReport() {
        // Get all criteria
        List<Kriteria> kriteriaList = kriteriaDAO.getAllKriteria();
        
        if (kriteriaList.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "Tidak ada kriteria untuk dicetak.", 
                    "Cetak Laporan Kriteria", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get leader name
        String leaderName = JOptionPane.showInputDialog(this, 
                "Masukkan nama pimpinan untuk laporan:", 
                "Nama Pimpinan", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (leaderName == null || leaderName.trim().isEmpty()) {
            leaderName = "Drs. Nama Pimpinan";  // Default value if not provided
        }
        
        // Show file chooser dialog
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan Kriteria PDF");
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        fileChooser.setSelectedFile(new File("Laporan_Kriteria_" + 
                new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".pdf"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Ensure file has .pdf extension
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            // Generate report
            PDFReportGenerator reportGenerator = new PDFReportGenerator();
            boolean success = reportGenerator.generateKriteriaReport(kriteriaList, filePath, currentUser, leaderName);
            
            if (success) {
                int response = JOptionPane.showConfirmDialog(this,
                        "Laporan kriteria berhasil disimpan. Apakah Anda ingin membuka laporan sekarang?",
                        "Laporan Berhasil",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE);
                
                if (response == JOptionPane.YES_OPTION) {
                    try {
                        File pdfFile = new File(filePath);
                        if (pdfFile.exists()) {
                            if (Desktop.isDesktopSupported()) {
                                Desktop.getDesktop().open(pdfFile);
                            } else {
                                JOptionPane.showMessageDialog(this,
                                        "Tidak dapat membuka file PDF secara otomatis. File tersimpan di: " + filePath,
                                        "Informasi",
                                        JOptionPane.INFORMATION_MESSAGE);
                            }
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this,
                                "Error saat mencoba membuka file PDF: " + ex.getMessage(),
                                "Buka Laporan",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan laporan kriteria. Silakan coba lagi.",
                        "Cetak Laporan",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Print nilai produk report as PDF
     */
    private void printNilaiProdukReport() {
        // Get all nilai produk
        List<NilaiProduk> nilaiList = nilaiProdukDAO.getAllNilaiProdukComplete();
        
        if (nilaiList.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "Tidak ada nilai produk untuk dicetak.", 
                    "Cetak Laporan Nilai Produk", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get leader name
        String leaderName = JOptionPane.showInputDialog(this, 
                "Masukkan nama pimpinan untuk laporan:", 
                "Nama Pimpinan", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (leaderName == null || leaderName.trim().isEmpty()) {
            leaderName = "Drs. Nama Pimpinan";  // Default value if not provided
        }
        
        // Show file chooser dialog
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan Nilai Produk PDF");
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        fileChooser.setSelectedFile(new File("Laporan_Nilai_Produk_" + 
                new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".pdf"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Ensure file has .pdf extension
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            // Generate report
            PDFReportGenerator reportGenerator = new PDFReportGenerator();
            boolean success = reportGenerator.generateNilaiProdukReport(nilaiList, filePath, currentUser, leaderName);
            
            if (success) {
                int response = JOptionPane.showConfirmDialog(this,
                        "Laporan nilai produk berhasil disimpan. Apakah Anda ingin membuka laporan sekarang?",
                        "Laporan Berhasil",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE);
                
                if (response == JOptionPane.YES_OPTION) {
                    try {
                        File pdfFile = new File(filePath);
                        if (pdfFile.exists()) {
                            if (Desktop.isDesktopSupported()) {
                                Desktop.getDesktop().open(pdfFile);
                            } else {
                                JOptionPane.showMessageDialog(this,
                                        "Tidak dapat membuka file PDF secara otomatis. File tersimpan di: " + filePath,
                                        "Informasi",
                                        JOptionPane.INFORMATION_MESSAGE);
                            }
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this,
                                "Error saat mencoba membuka file PDF: " + ex.getMessage(),
                                "Buka Laporan",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan laporan nilai produk. Silakan coba lagi.",
                        "Cetak Laporan",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}