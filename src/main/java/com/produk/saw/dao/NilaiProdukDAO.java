package com.produk.saw.dao;

import com.produk.saw.model.NilaiProduk;
import com.produk.saw.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for NilaiProduk entity
 */
public class NilaiProdukDAO {
    private static final Logger LOGGER = Logger.getLogger(NilaiProdukDAO.class.getName());
    
    /**
     * Get all nilai produk
     * @return List of all NilaiProduk objects
     */
    public List<NilaiProduk> getAllNilaiProduk() {
        List<NilaiProduk> nilaiProdukList = new ArrayList<>();
        String sql = "SELECT * FROM nilai_produk ORDER BY id_produk, id_kriteria";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                nilaiProdukList.add(mapResultSetToNilaiProduk(rs));
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting all nilai produk", ex);
        }
        
        return nilaiProdukList;
    }
    
    /**
     * Get all nilai produk with complete information (joined with other tables)
     * @return List of all NilaiProduk objects with complete information
     */
    public List<NilaiProduk> getAllNilaiProdukComplete() {
        List<NilaiProduk> nilaiProdukList = new ArrayList<>();
        String sql = "SELECT np.*, pa.nama_produk, k.nama_kriteria, ns.nilai, ns.keterangan, ns.singkatan " +
                     "FROM nilai_produk np " +
                     "JOIN produk pa ON np.id_produk = pa.id_produk " +
                     "JOIN kriteria k ON np.id_kriteria = k.id_kriteria " +
                     "JOIN nilai_standar_saw ns ON np.id_nilai_standar = ns.id_nilai " +
                     "ORDER BY np.id_produk, np.id_kriteria";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                NilaiProduk np = mapResultSetToNilaiProduk(rs);
                np.setNamaProduk(rs.getString("nama_produk"));
                np.setNamaKriteria(rs.getString("nama_kriteria"));
                np.setNilai(rs.getInt("nilai"));
                np.setKeterangan(rs.getString("keterangan"));
                np.setSingkatan(rs.getString("singkatan"));
                nilaiProdukList.add(np);
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting all nilai produk complete", ex);
        }
        
        return nilaiProdukList;
    }
    
    /**
     * Get nilai produk by product ID and criteria ID
     * @param idProduk product ID
     * @param idKriteria criteria ID
     * @return NilaiProduk object if found, null otherwise
     */
    public NilaiProduk getNilaiProdukByProdukAndKriteria(String idProduk, String idKriteria) {
        String sql = "SELECT * FROM nilai_produk WHERE id_produk = ? AND id_kriteria = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, idProduk);
            stmt.setString(2, idKriteria);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToNilaiProduk(rs);
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting nilai produk by product and criteria", ex);
        }
        
        return null;
    }
    
    /**
     * Get nilai produk by product ID
     * @param idProduk product ID
     * @return List of NilaiProduk objects for the specified product
     */
    public List<NilaiProduk> getNilaiProdukByProduk(String idProduk) {
        List<NilaiProduk> nilaiProdukList = new ArrayList<>();
        String sql = "SELECT np.*, pa.nama_produk, k.nama_kriteria, ns.nilai, ns.keterangan, ns.singkatan " +
                     "FROM nilai_produk np " +
                     "JOIN produk pa ON np.id_produk = pa.id_produk " +
                     "JOIN kriteria k ON np.id_kriteria = k.id_kriteria " +
                     "JOIN nilai_standar_saw ns ON np.id_nilai_standar = ns.id_nilai " +
                     "WHERE np.id_produk = ? " +
                     "ORDER BY np.id_kriteria";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, idProduk);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                NilaiProduk np = mapResultSetToNilaiProduk(rs);
                np.setNamaProduk(rs.getString("nama_produk"));
                np.setNamaKriteria(rs.getString("nama_kriteria"));
                np.setNilai(rs.getInt("nilai"));
                np.setKeterangan(rs.getString("keterangan"));
                np.setSingkatan(rs.getString("singkatan"));
                nilaiProdukList.add(np);
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting nilai produk by product", ex);
        }
        
        return nilaiProdukList;
    }
    
    /**
     * Create a new nilai produk
     * @param nilaiProduk NilaiProduk object to create
     * @return true if creation succeeded, false otherwise
     */
    public boolean createNilaiProduk(NilaiProduk nilaiProduk) {
        String sql = "INSERT INTO nilai_produk (id_produk, id_kriteria, id_nilai_standar, created_by) " +
                     "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, nilaiProduk.getIdProduk());
            stmt.setString(2, nilaiProduk.getIdKriteria());
            stmt.setInt(3, nilaiProduk.getIdNilaiStandar());
            stmt.setInt(4, nilaiProduk.getCreatedBy());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        nilaiProduk.setIdNilaiProduk(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error creating nilai produk", ex);
        }
        
        return false;
    }
    
    /**
     * Update an existing nilai produk
     * @param nilaiProduk NilaiProduk object to update
     * @return true if update succeeded, false otherwise
     */
    public boolean updateNilaiProduk(NilaiProduk nilaiProduk) {
        String sql = "UPDATE nilai_produk SET id_nilai_standar = ? WHERE id_produk = ? AND id_kriteria = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, nilaiProduk.getIdNilaiStandar());
            stmt.setString(2, nilaiProduk.getIdProduk());
            stmt.setString(3, nilaiProduk.getIdKriteria());
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error updating nilai produk", ex);
        }
        
        return false;
    }
    
    /**
     * Delete a nilai produk
     * @param idProduk product ID
     * @param idKriteria criteria ID
     * @return true if deletion succeeded, false otherwise
     */
    public boolean deleteNilaiProduk(String idProduk, String idKriteria) {
        String sql = "DELETE FROM nilai_produk WHERE id_produk = ? AND id_kriteria = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, idProduk);
            stmt.setString(2, idKriteria);
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error deleting nilai produk", ex);
        }
        
        return false;
    }
    
    /**
     * Map a ResultSet to a NilaiProduk object
     * @param rs ResultSet containing nilai produk data
     * @return Mapped NilaiProduk object
     * @throws SQLException if an error occurs while accessing the ResultSet
     */
    private NilaiProduk mapResultSetToNilaiProduk(ResultSet rs) throws SQLException {
        NilaiProduk nilaiProduk = new NilaiProduk();
        nilaiProduk.setIdNilaiProduk(rs.getInt("id_nilai_produk"));
        nilaiProduk.setIdProduk(rs.getString("id_produk"));
        nilaiProduk.setIdKriteria(rs.getString("id_kriteria"));
        nilaiProduk.setIdNilaiStandar(rs.getInt("id_nilai_standar"));
        nilaiProduk.setCreatedBy(rs.getInt("created_by"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            nilaiProduk.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            nilaiProduk.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return nilaiProduk;
    }
}
