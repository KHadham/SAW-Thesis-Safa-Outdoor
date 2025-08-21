package com.produk.saw.dao;

import com.produk.saw.model.HasilSaw;
import com.produk.saw.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for HasilSaw entity
 */
public class HasilSawDAO {
    private static final Logger LOGGER = Logger.getLogger(HasilSawDAO.class.getName());
    
    /**
     * Get all hasil SAW
     * @return List of all HasilSaw objects
     */
    public List<HasilSaw> getAllHasilSaw() {
        List<HasilSaw> hasilList = new ArrayList<>();
        String sql = "SELECT hs.*, pa.nama_produk FROM hasil_saw hs " +
                     "JOIN produk pa ON hs.id_produk = pa.id_produk " +
                     "ORDER BY hs.created_at DESC, hs.peringkat";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                HasilSaw hasil = mapResultSetToHasilSaw(rs);
                hasil.setNamaProduk(rs.getString("nama_produk"));
                hasilList.add(hasil);
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting all hasil SAW", ex);
        }
        
        return hasilList;
    }
    
    /**
     * Get the latest hasil SAW calculation results
     * @return List of HasilSaw objects from the latest calculation
     */
    public List<HasilSaw> getLatestHasilSaw() {
        List<HasilSaw> hasilList = new ArrayList<>();
        String sql = "SELECT hs.*, pa.nama_produk FROM hasil_saw hs " +
                     "JOIN produk pa ON hs.id_produk = pa.id_produk " +
                     "WHERE hs.created_at = (SELECT MAX(created_at) FROM hasil_saw) " +
                     "ORDER BY hs.peringkat";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                HasilSaw hasil = mapResultSetToHasilSaw(rs);
                hasil.setNamaProduk(rs.getString("nama_produk"));
                hasilList.add(hasil);
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting latest hasil SAW", ex);
        }
        
        return hasilList;
    }
    
    /**
     * Save hasil SAW calculation results
     * @param hasilList List of HasilSaw objects to save
     * @return true if saving succeeded, false otherwise
     */
    public boolean saveHasilSaw(List<HasilSaw> hasilList) {
        if (hasilList == null || hasilList.isEmpty()) {
            return false;
        }
        
        String sql = "INSERT INTO hasil_saw (id_produk, nilai_akhir, peringkat, calculated_by) " +
                     "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Start a transaction
            conn.setAutoCommit(false);
            
            try {
                for (HasilSaw hasil : hasilList) {
                    stmt.setString(1, hasil.getIdProduk());
                    stmt.setDouble(2, hasil.getNilaiAkhir());
                    stmt.setInt(3, hasil.getPeringkat());
                    stmt.setInt(4, hasil.getCalculatedBy());
                    
                    stmt.addBatch();
                }
                
                int[] affectedRows = stmt.executeBatch();
                
                // Commit if all inserts were successful
                conn.commit();
                
                return true;
                
            } catch (SQLException ex) {
                // Rollback in case of error
                conn.rollback();
                LOGGER.log(Level.SEVERE, "Error saving hasil SAW, transaction rolled back", ex);
                return false;
            } finally {
                // Restore auto-commit
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error saving hasil SAW", ex);
        }
        
        return false;
    }
    
    /**
     * Delete hasil SAW by creation time
     * @param createdAt creation time of the hasil SAW to delete
     * @return true if deletion succeeded, false otherwise
     */
    public boolean deleteHasilSawByCreatedAt(Timestamp createdAt) {
        String sql = "DELETE FROM hasil_saw WHERE created_at = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, createdAt);
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error deleting hasil SAW by created at", ex);
        }
        
        return false;
    }
    
    /**
     * Map a ResultSet to a HasilSaw object
     * @param rs ResultSet containing hasil SAW data
     * @return Mapped HasilSaw object
     * @throws SQLException if an error occurs while accessing the ResultSet
     */
    private HasilSaw mapResultSetToHasilSaw(ResultSet rs) throws SQLException {
        HasilSaw hasil = new HasilSaw();
        hasil.setIdHasil(rs.getInt("id_hasil"));
        hasil.setIdProduk(rs.getString("id_produk"));
        hasil.setNilaiAkhir(rs.getDouble("nilai_akhir"));
        hasil.setPeringkat(rs.getInt("peringkat"));
        hasil.setCalculatedBy(rs.getInt("calculated_by"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            hasil.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        return hasil;
    }
}
