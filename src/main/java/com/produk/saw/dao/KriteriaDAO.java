package com.produk.saw.dao;

import com.produk.saw.model.Kriteria;
import com.produk.saw.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Kriteria entity
 */
public class KriteriaDAO {
    private static final Logger LOGGER = Logger.getLogger(KriteriaDAO.class.getName());
    
    /**
     * Get all kriteria
     * @return List of all Kriteria objects
     */
    public List<Kriteria> getAllKriteria() {
        List<Kriteria> kriteriaList = new ArrayList<>();
        String sql = "SELECT * FROM kriteria ORDER BY id_kriteria";
        
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                kriteriaList.add(mapResultSetToKriteria(rs));
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting all kriteria", ex);
        } finally {
            // Close connection when done
            if (conn != null) {
                DatabaseUtil.closeConnection(conn);
            }
        }
        
        return kriteriaList;
    }
    
    /**
     * Get a kriteria by its ID
     * @param idKriteria ID of the kriteria
     * @return Kriteria object if found, null otherwise
     */
    public Kriteria getKriteriaById(String idKriteria) {
        String sql = "SELECT * FROM kriteria WHERE id_kriteria = ?";
        
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setString(1, idKriteria);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToKriteria(rs);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting kriteria by ID", ex);
        } finally {
            // Close connection when done
            if (conn != null) {
                DatabaseUtil.closeConnection(conn);
            }
        }
        
        return null;
    }
    
    /**
     * Create a new kriteria
     * @param kriteria Kriteria object to create
     * @return true if creation succeeded, false otherwise
     */
    public boolean createKriteria(Kriteria kriteria) {
        String sql = "INSERT INTO kriteria (id_kriteria, nama_kriteria, atribut, bobot, created_by) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setString(1, kriteria.getIdKriteria());
            stmt.setString(2, kriteria.getNamaKriteria());
            stmt.setString(3, kriteria.getAtribut());
            stmt.setDouble(4, kriteria.getBobot());
            stmt.setInt(5, kriteria.getCreatedBy());
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error creating kriteria", ex);
        } finally {
            // Close connection when done
            if (conn != null) {
                DatabaseUtil.closeConnection(conn);
            }
        }
        
        return false;
    }
    
    /**
     * Update an existing kriteria
     * @param kriteria Kriteria object to update
     * @return true if update succeeded, false otherwise
     */
    public boolean updateKriteria(Kriteria kriteria) {
        String sql = "UPDATE kriteria SET nama_kriteria = ?, atribut = ?, bobot = ? " +
                     "WHERE id_kriteria = ?";
        
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setString(1, kriteria.getNamaKriteria());
            stmt.setString(2, kriteria.getAtribut());
            stmt.setDouble(3, kriteria.getBobot());
            stmt.setString(4, kriteria.getIdKriteria());
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error updating kriteria", ex);
        } finally {
            // Close connection when done
            if (conn != null) {
                DatabaseUtil.closeConnection(conn);
            }
        }
        
        return false;
    }
    
    /**
     * Delete a kriteria
     * @param idKriteria ID of the kriteria to delete
     * @return true if deletion succeeded, false otherwise
     */
    public boolean deleteKriteria(String idKriteria) {
        String sql = "DELETE FROM kriteria WHERE id_kriteria = ?";
        
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setString(1, idKriteria);
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error deleting kriteria", ex);
        } finally {
            // Close connection when done
            if (conn != null) {
                DatabaseUtil.closeConnection(conn);
            }
        }
        
        return false;
    }
    
    /**
     * Map a ResultSet to a Kriteria object
     * @param rs ResultSet containing kriteria data
     * @return Mapped Kriteria object
     * @throws SQLException if an error occurs while accessing the ResultSet
     */
    private Kriteria mapResultSetToKriteria(ResultSet rs) throws SQLException {
        Kriteria kriteria = new Kriteria();
        kriteria.setIdKriteria(rs.getString("id_kriteria"));
        kriteria.setNamaKriteria(rs.getString("nama_kriteria"));
        kriteria.setAtribut(rs.getString("atribut"));
        kriteria.setBobot(rs.getDouble("bobot"));
        kriteria.setCreatedBy(rs.getInt("created_by"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            kriteria.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            kriteria.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return kriteria;
    }
}
