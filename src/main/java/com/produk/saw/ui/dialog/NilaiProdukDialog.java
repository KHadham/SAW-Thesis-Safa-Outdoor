package com.produk.saw.ui.dialog;

import com.produk.saw.dao.KriteriaDAO;
import com.produk.saw.dao.NilaiProdukDAO;
import com.produk.saw.dao.NilaiStandarSawDAO;
import com.produk.saw.dao.ProdukDAO;
import com.produk.saw.model.Kriteria;
import com.produk.saw.model.NilaiProduk;
import com.produk.saw.model.NilaiStandarSaw;
import com.produk.saw.model.Produk;
import com.produk.saw.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Objects;

/**
 * Dialog for managing product values
 */
public class NilaiProdukDialog extends JDialog {
    private final NilaiProdukDAO nilaiProdukDAO;
    private final ProdukDAO produkDAO;
    private final KriteriaDAO kriteriaDAO;
    private final NilaiStandarSawDAO nilaiStandarDAO;
    private final User currentUser;
    
    private JComboBox<Produk> cmbProduk;
    private JTable tableNilai;
    private DefaultTableModel tableModel;
    
    private boolean dataSaved = false;
    
    /**
     * Constructor
     * @param owner parent frame
     * @param currentUser current user
     */
    public NilaiProdukDialog(Frame owner, User currentUser) {
        super(owner, "Pengaturan Nilai Produk", true);
        this.nilaiProdukDAO = new NilaiProdukDAO();
        this.produkDAO = new ProdukDAO();
        this.kriteriaDAO = new KriteriaDAO();
        this.nilaiStandarDAO = new NilaiStandarSawDAO();
        this.currentUser = currentUser;
        
        initComponents();
        setupLayout();
        
        setSize(700, 500);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
    
    /**
     * Initialize components
     */
    private void initComponents() {
        // Create product combo box
        List<Produk> produkList = produkDAO.getAllProduk();
        cmbProduk = new JComboBox<>(produkList.toArray(new Produk[0]));
        
        // Create table model
        tableModel = new DefaultTableModel(
                new Object[][] {},
                new String[] {"ID Kriteria", "Nama Kriteria", "Nilai"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2; // Only nilai column is editable
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2) {
                    return JComboBox.class;
                }
                return String.class;
            }
        };
        
        tableNilai = new JTable(tableModel);
    }
    
    /**
     * Setup layout
     */
    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Product selection panel
        JPanel produkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        produkPanel.add(new JLabel("Pilih Produk:"));
        produkPanel.add(cmbProduk);
        
        JButton btnLoad = new JButton("Load Nilai");
        btnLoad.addActionListener(e -> loadNilaiForProduk());
        produkPanel.add(btnLoad);
        
        mainPanel.add(produkPanel, BorderLayout.NORTH);
        
        // Table panel
        JScrollPane scrollPane = new JScrollPane(tableNilai);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Set up the combo box renderer for the nilai column
        tableNilai.getColumnModel().getColumn(2).setCellEditor(createNilaiComboBoxEditor());
        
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
    }
    
    /**
     * Create combo box cell editor for nilai column
     * @return DefaultCellEditor for nilai values
     */
    private DefaultCellEditor createNilaiComboBoxEditor() {
        List<NilaiStandarSaw> nilaiList = nilaiStandarDAO.getAllNilaiStandar();
        JComboBox<NilaiStandarSaw> comboBox = new JComboBox<>(nilaiList.toArray(new NilaiStandarSaw[0]));
        
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                if (value instanceof NilaiStandarSaw) {
                    NilaiStandarSaw nilai = (NilaiStandarSaw) value;
                    value = nilai.getKeterangan() + " (" + nilai.getSingkatan() + ") - " + nilai.getNilai();
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        
        return new DefaultCellEditor(comboBox);
    }
    
    /**
     * Load nilai for the selected product
     */
    private void loadNilaiForProduk() {
        // Clear table
        tableModel.setRowCount(0);
        
        // Get selected product
        Produk selectedProduk = (Produk) cmbProduk.getSelectedItem();
        if (selectedProduk == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih produk", "Validasi Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get all criteria
        List<Kriteria> kriteriaList = kriteriaDAO.getAllKriteria();
        
        // Get all nilai standard values
        List<NilaiStandarSaw> nilaiStandarList = nilaiStandarDAO.getAllNilaiStandar();
        
        // Get existing nilai produk for this product
        List<NilaiProduk> nilaiProdukList = nilaiProdukDAO.getNilaiProdukByProduk(selectedProduk.getIdProduk());
        
        // For each criteria, add row to table
        for (Kriteria kriteria : kriteriaList) {
            // Find existing nilai for this kriteria
            NilaiStandarSaw selectedNilai = null;
            for (NilaiProduk np : nilaiProdukList) {
                if (np.getIdKriteria().equals(kriteria.getIdKriteria())) {
                    // Find the corresponding NilaiStandarSaw object
                    for (NilaiStandarSaw ns : nilaiStandarList) {
                        if (ns.getIdNilai() == np.getIdNilaiStandar()) {
                            selectedNilai = ns;
                            break;
                        }
                    }
                    break;
                }
            }
            
            // Add row to table
            tableModel.addRow(new Object[] {
                    kriteria.getIdKriteria(),
                    kriteria.getNamaKriteria(),
                    selectedNilai
            });
        }
    }
    
    /**
     * Save data to database
     */
    private void saveData() {
        Produk selectedProduk = (Produk) cmbProduk.getSelectedItem();
        if (selectedProduk == null) {
            JOptionPane.showMessageDialog(this, "Tidak ada produk yang dipilih", "Validasi Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        boolean allSuccess = true;
        
        // For each row in the table
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            String idKriteria = (String) tableModel.getValueAt(row, 0);
            NilaiStandarSaw nilaiStandar = (NilaiStandarSaw) tableModel.getValueAt(row, 2);
            
            if (nilaiStandar == null) {
                JOptionPane.showMessageDialog(this, 
                        "Silakan pilih nilai untuk semua kriteria", 
                        "Validasi Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check if nilai produk exists for this product and criteria
            NilaiProduk nilaiProduk = nilaiProdukDAO.getNilaiProdukByProdukAndKriteria(
                    selectedProduk.getIdProduk(), idKriteria);
            
            boolean success;
            if (nilaiProduk == null) {
                // Create new nilai produk
                nilaiProduk = new NilaiProduk();
                nilaiProduk.setIdProduk(selectedProduk.getIdProduk());
                nilaiProduk.setIdKriteria(idKriteria);
                nilaiProduk.setIdNilaiStandar(nilaiStandar.getIdNilai());
                nilaiProduk.setCreatedBy(currentUser.getIdUser());
                
                success = nilaiProdukDAO.createNilaiProduk(nilaiProduk);
            } else {
                // Update existing nilai produk
                nilaiProduk.setIdNilaiStandar(nilaiStandar.getIdNilai());
                
                success = nilaiProdukDAO.updateNilaiProduk(nilaiProduk);
            }
            
            if (!success) {
                allSuccess = false;
            }
        }
        
        if (allSuccess) {
            dataSaved = true;
            JOptionPane.showMessageDialog(this, "Data nilai produk berhasil disimpan", "Simpan Data", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Sebagian data nilai produk gagal disimpan", "Simpan Data", JOptionPane.WARNING_MESSAGE);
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
