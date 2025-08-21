package com.produk.saw.dao;

import com.produk.saw.model.Produk;
import com.produk.saw.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Produk entity
 */
public class ProdukDAO {
    private static final Logger LOGGER = Logger.getLogger(ProdukDAO.class.getName());
    
    /**
     * Get a product by its ID
     * @param idProduk ID of the product
     * @return Produk object if found, null otherwise
     */
    public Produk getProdukById(String idProduk) {
        String sql = "SELECT * FROM produk WHERE id_produk = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, idProduk);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToProduk(rs);
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting product by ID", ex);
        }
        
        return null;
    }
    
    /**
     * Get all products
     * @return List of all Produk objects
     */
    public List<Produk> getAllProduk() {
        List<Produk> produkList = new ArrayList<>();
        String sql = "SELECT * FROM produk ORDER BY id_produk";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                produkList.add(mapResultSetToProduk(rs));
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting all products", ex);
        }
        
        return produkList;
    }
    
    /**
     * Create a new product
     * @param produk Produk object to create
     * @return true if creation succeeded, false otherwise
     */
    public boolean createProduk(Produk produk) {
        String sql = "INSERT INTO produk (id_produk, nama_produk, kategori_produk, deskripsi, created_by) " +
                    "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, produk.getIdProduk());
            stmt.setString(2, produk.getNamaProduk());
            stmt.setString(3, produk.getKategoriProduk());
            stmt.setString(4, produk.getDeskripsi());
            stmt.setInt(5, produk.getCreatedBy());
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error creating product", ex);
        }
        
        return false;
    }
    
    /**
     * Update an existing product
     * @param produk Produk object to update
     * @return true if update succeeded, false otherwise
     */
    public boolean updateProduk(Produk produk) {
        String sql = "UPDATE produk SET nama_produk = ?, kategori_produk = ?, deskripsi = ? " +
                    "WHERE id_produk = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, produk.getNamaProduk());
            stmt.setString(2, produk.getKategoriProduk());
            stmt.setString(3, produk.getDeskripsi());
            stmt.setString(4, produk.getIdProduk());
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error updating product", ex);
        }
        
        return false;
    }
    
    /**
     * Delete a product
     * @param idProduk ID of the product to delete
     * @return true if deletion succeeded, false otherwise
     */
    public boolean deleteProduk(String idProduk) {
        String sql = "DELETE FROM produk WHERE id_produk = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, idProduk);
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error deleting product", ex);
        }
        
        return false;
    }
    
    /**
     * Map a ResultSet to a Produk object
     * @param rs ResultSet containing product data
     * @return Mapped Produk object
     * @throws SQLException if an error occurs while accessing the ResultSet
     */
    private Produk mapResultSetToProduk(ResultSet rs) throws SQLException {
        Produk produk = new Produk();
        produk.setIdProduk(rs.getString("id_produk"));
        produk.setNamaProduk(rs.getString("nama_produk"));
        produk.setKategoriProduk(rs.getString("kategori_produk"));
        produk.setDeskripsi(rs.getString("deskripsi"));
        produk.setCreatedBy(rs.getInt("created_by"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            produk.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            produk.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return produk;
    }
}
