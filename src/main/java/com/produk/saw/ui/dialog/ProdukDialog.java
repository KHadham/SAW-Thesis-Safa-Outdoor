package com.produk.saw.ui.dialog;

import com.produk.saw.dao.ProdukDAO;
import com.produk.saw.model.Produk;
import com.produk.saw.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Dialog for adding/editing product data
 */
public class ProdukDialog extends JDialog {
    private final ProdukDAO produkDAO;
    private final User currentUser;
    private final Produk produk;
    
    private JTextField txtIdProduk;
    private JTextField txtNamaProduk;
    private JComboBox<String> cmbKategori;
    private JTextArea txtDeskripsi;
    
    private boolean isEditMode;
    private boolean dataSaved = false;
    
    /**
     * Constructor
     * @param owner parent frame
     * @param produk product to edit (null for adding new product)
     * @param currentUser current user
     */
    public ProdukDialog(Frame owner, Produk produk, User currentUser) {
        super(owner, true);
        this.produkDAO = new ProdukDAO();
        this.produk = produk;
        this.currentUser = currentUser;
        this.isEditMode = (produk != null);
        
        initComponents();
        setupLayout();
        setupListeners();
        loadProdukData();
        
        setTitle(isEditMode ? "Edit Produk Asuransi" : "Tambah Produk Asuransi");
        setSize(500, 400);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
    
    /**
     * Initialize components
     */
    private void initComponents() {
        txtIdProduk = new JTextField(10);
        txtNamaProduk = new JTextField(30);
        cmbKategori = new JComboBox<>(new String[]{"Individu", "Kumpulan"});
        txtDeskripsi = new JTextArea(5, 30);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        
        if (isEditMode) {
            txtIdProduk.setEditable(false); // ID cannot be changed in edit mode
        }
    }
    
    /**
     * Setup layout
     */
    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // ID Produk
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("ID Produk:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(txtIdProduk, gbc);
        
        // Nama Produk
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0.0;
        formPanel.add(new JLabel("Nama Produk:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(txtNamaProduk, gbc);
        
        // Kategori Produk
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0.0;
        formPanel.add(new JLabel("Kategori:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(cmbKategori, gbc);
        
        // Deskripsi
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0.0;
        formPanel.add(new JLabel("Deskripsi:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        JScrollPane scrollPane = new JScrollPane(txtDeskripsi);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        formPanel.add(scrollPane, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = new JButton("Simpan");
        JButton btnCancel = new JButton("Batal");
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
        
        // Set action listeners
        btnSave.addActionListener(e -> saveData());
        btnCancel.addActionListener(e -> dispose());
        
        // Set default button
        getRootPane().setDefaultButton(btnSave);
    }
    
    /**
     * Setup event listeners
     */
    private void setupListeners() {
        // Add additional listeners if needed
    }
    
    /**
     * Load product data into form fields (for editing)
     */
    private void loadProdukData() {
        if (isEditMode && produk != null) {
            txtIdProduk.setText(produk.getIdProduk());
            txtNamaProduk.setText(produk.getNamaProduk());
            cmbKategori.setSelectedItem(produk.getKategoriProduk());
            txtDeskripsi.setText(produk.getDeskripsi());
        }
    }
    
    /**
     * Save data to database
     */
    private void saveData() {
        // Validate input
        String idProduk = txtIdProduk.getText().trim();
        String namaProduk = txtNamaProduk.getText().trim();
        String kategoriProduk = (String) cmbKategori.getSelectedItem();
        String deskripsi = txtDeskripsi.getText().trim();
        
        if (idProduk.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Produk tidak boleh kosong", "Validasi Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (namaProduk.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama Produk tidak boleh kosong", "Validasi Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Create or update product
        Produk savedProduk;
        if (isEditMode) {
            // Update existing product
            savedProduk = produk;
        } else {
            // Check if ID already exists
            savedProduk = produkDAO.getProdukById(idProduk);
            if (savedProduk != null) {
                JOptionPane.showMessageDialog(this, "ID Produk sudah digunakan", "Validasi Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Create new product
            savedProduk = new Produk();
            savedProduk.setIdProduk(idProduk);
            savedProduk.setCreatedBy(currentUser.getIdUser());
        }
        
        // Set/update data
        savedProduk.setNamaProduk(namaProduk);
        savedProduk.setKategoriProduk(kategoriProduk);
        savedProduk.setDeskripsi(deskripsi);
        
        boolean success;
        if (isEditMode) {
            success = produkDAO.updateProduk(savedProduk);
        } else {
            success = produkDAO.createProduk(savedProduk);
        }
        
        if (success) {
            dataSaved = true;
            JOptionPane.showMessageDialog(this, "Data produk berhasil disimpan", "Simpan Data", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data produk", "Simpan Data", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Check if data was saved
     * @return true if data was saved successfully
     */
    public boolean isDataSaved() {
        return dataSaved;
    }
}
