package com.produk.saw.ui.dialog;

import com.produk.saw.dao.KriteriaDAO;
import com.produk.saw.model.Kriteria;
import com.produk.saw.model.User;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for adding/editing criteria data
 */
public class KriteriaDialog extends JDialog {
    private final KriteriaDAO kriteriaDAO;
    private final User currentUser;
    private final Kriteria kriteria;
    
    private JTextField txtIdKriteria;
    private JTextField txtNamaKriteria;
    private JComboBox<String> cmbAtribut;
    private JTextField txtBobot;
    
    private boolean isEditMode;
    private boolean dataSaved = false;
    
    /**
     * Constructor
     * @param owner parent frame
     * @param kriteria criteria to edit (null for adding new criteria)
     * @param currentUser current user
     */
    public KriteriaDialog(Frame owner, Kriteria kriteria, User currentUser) {
        super(owner, true);
        this.kriteriaDAO = new KriteriaDAO();
        this.kriteria = kriteria;
        this.currentUser = currentUser;
        this.isEditMode = (kriteria != null);
        
        initComponents();
        setupLayout();
        loadKriteriaData();
        
        setTitle(isEditMode ? "Edit Kriteria" : "Tambah Kriteria");
        setSize(400, 300);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
    
    /**
     * Initialize components
     */
    private void initComponents() {
        txtIdKriteria = new JTextField(10);
        txtNamaKriteria = new JTextField(30);
        cmbAtribut = new JComboBox<>(new String[]{"Benefit", "Cost"});
        txtBobot = new JTextField(10);
        
        if (isEditMode) {
            txtIdKriteria.setEditable(false); // ID cannot be changed in edit mode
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
        
        // ID Kriteria
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("ID Kriteria:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(txtIdKriteria, gbc);
        
        // Nama Kriteria
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0.0;
        formPanel.add(new JLabel("Nama Kriteria:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(txtNamaKriteria, gbc);
        
        // Atribut
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0.0;
        formPanel.add(new JLabel("Atribut:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(cmbAtribut, gbc);
        
        // Bobot
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0.0;
        formPanel.add(new JLabel("Bobot (%):"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(txtBobot, gbc);
        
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
     * Load criteria data into form fields (for editing)
     */
    private void loadKriteriaData() {
        if (isEditMode && kriteria != null) {
            txtIdKriteria.setText(kriteria.getIdKriteria());
            txtNamaKriteria.setText(kriteria.getNamaKriteria());
            cmbAtribut.setSelectedItem(kriteria.getAtribut());
            txtBobot.setText(String.valueOf(kriteria.getBobot()));
        }
    }
    
    /**
     * Save data to database
     */
    private void saveData() {
        // Validate input
        String idKriteria = txtIdKriteria.getText().trim();
        String namaKriteria = txtNamaKriteria.getText().trim();
        String atribut = (String) cmbAtribut.getSelectedItem();
        String bobotText = txtBobot.getText().trim();
        
        if (idKriteria.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Kriteria tidak boleh kosong", "Validasi Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (namaKriteria.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama Kriteria tidak boleh kosong", "Validasi Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double bobot;
        try {
            bobot = Double.parseDouble(bobotText);
            if (bobot <= 0 || bobot > 100) {
                JOptionPane.showMessageDialog(this, "Bobot harus berupa angka antara 0-100", "Validasi Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Bobot harus berupa angka", "Validasi Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Create or update kriteria
        Kriteria savedKriteria;
        if (isEditMode) {
            // Update existing kriteria
            savedKriteria = kriteria;
        } else {
            // Check if ID already exists
            savedKriteria = kriteriaDAO.getKriteriaById(idKriteria);
            if (savedKriteria != null) {
                JOptionPane.showMessageDialog(this, "ID Kriteria sudah digunakan", "Validasi Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Create new kriteria
            savedKriteria = new Kriteria();
            savedKriteria.setIdKriteria(idKriteria);
            savedKriteria.setCreatedBy(currentUser.getIdUser());
        }
        
        // Set/update data
        savedKriteria.setNamaKriteria(namaKriteria);
        savedKriteria.setAtribut(atribut);
        savedKriteria.setBobot(bobot);
        
        boolean success;
        if (isEditMode) {
            success = kriteriaDAO.updateKriteria(savedKriteria);
        } else {
            success = kriteriaDAO.createKriteria(savedKriteria);
        }
        
        if (success) {
            dataSaved = true;
            JOptionPane.showMessageDialog(this, "Data kriteria berhasil disimpan", "Simpan Data", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data kriteria", "Simpan Data", JOptionPane.ERROR_MESSAGE);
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
