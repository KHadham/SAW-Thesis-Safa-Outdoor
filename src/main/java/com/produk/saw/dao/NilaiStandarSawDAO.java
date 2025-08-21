package com.produk.saw.dao;

import com.produk.saw.model.NilaiStandarSaw;
import com.produk.saw.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for NilaiStandarSaw entity
 */
public class NilaiStandarSawDAO {
    private static final Logger LOGGER = Logger.getLogger(NilaiStandarSawDAO.class.getName());
    
    /**
     * Get all nilai standar
     * @return List of all NilaiStandarSaw objects
     */
    public List<NilaiStandarSaw> getAllNilaiStandar() {
        List<NilaiStandarSaw> nilaiList = new ArrayList<>();
        String sql = "SELECT * FROM nilai_standar_saw ORDER BY nilai";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                nilaiList.add(mapResultSetToNilaiStandar(rs));
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting all nilai standar", ex);
        }
        
        return nilaiList;
    }
    
    /**
     * Get a nilai standar by its ID
     * @param idNilai ID of the nilai standar
     * @return NilaiStandarSaw object if found, null otherwise
     */
    public NilaiStandarSaw getNilaiStandarById(int idNilai) {
        String sql = "SELECT * FROM nilai_standar_saw WHERE id_nilai = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idNilai);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToNilaiStandar(rs);
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting nilai standar by ID", ex);
        }
        
        return null;
    }
    
    /**
     * Create a new nilai standar
     * @param nilaiStandar NilaiStandarSaw object to create
     * @return true if creation succeeded, false otherwise
     */
    public boolean createNilaiStandar(NilaiStandarSaw nilaiStandar) {
        String sql = "INSERT INTO nilai_standar_saw (keterangan, singkatan, nilai, created_by) " +
                     "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, nilaiStandar.getKeterangan());
            stmt.setString(2, nilaiStandar.getSingkatan());
            stmt.setInt(3, nilaiStandar.getNilai());
            stmt.setInt(4, nilaiStandar.getCreatedBy());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        nilaiStandar.setIdNilai(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error creating nilai standar", ex);
        }
        
        return false;
    }
    
    /**
     * Update an existing nilai standar
     * @param nilaiStandar NilaiStandarSaw object to update
     * @return true if update succeeded, false otherwise
     */
    public boolean updateNilaiStandar(NilaiStandarSaw nilaiStandar) {
        String sql = "UPDATE nilai_standar_saw SET keterangan = ?, singkatan = ?, nilai = ? " +
                     "WHERE id_nilai = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nilaiStandar.getKeterangan());
            stmt.setString(2, nilaiStandar.getSingkatan());
            stmt.setInt(3, nilaiStandar.getNilai());
            stmt.setInt(4, nilaiStandar.getIdNilai());
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error updating nilai standar", ex);
        }
        
        return false;
    }
    
    /**
     * Delete a nilai standar
     * @param idNilai ID of the nilai standar to delete
     * @return true if deletion succeeded, false otherwise
     */
    public boolean deleteNilaiStandar(int idNilai) {
        String sql = "DELETE FROM nilai_standar_saw WHERE id_nilai = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idNilai);
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error deleting nilai standar", ex);
        }
        
        return false;
    }
    
    /**
     * Map a ResultSet to a NilaiStandarSaw object
     * @param rs ResultSet containing nilai standar data
     * @return Mapped NilaiStandarSaw object
     * @throws SQLException if an error occurs while accessing the ResultSet
     */
    private NilaiStandarSaw mapResultSetToNilaiStandar(ResultSet rs) throws SQLException {
        NilaiStandarSaw nilaiStandar = new NilaiStandarSaw();
        nilaiStandar.setIdNilai(rs.getInt("id_nilai"));
        nilaiStandar.setKeterangan(rs.getString("keterangan"));
        nilaiStandar.setSingkatan(rs.getString("singkatan"));
        nilaiStandar.setNilai(rs.getInt("nilai"));
        nilaiStandar.setCreatedBy(rs.getInt("created_by"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            nilaiStandar.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            nilaiStandar.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return nilaiStandar;
    }
}
