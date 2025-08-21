package com.produk.saw.dao;

import com.produk.saw.model.User;
import com.produk.saw.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for User entity
 */
public class UserDAO {
    private static final Logger LOGGER = Logger.getLogger(UserDAO.class.getName());
    
    /**
     * Authenticate a user with username and password
     * @param username username to authenticate
     * @param password password to verify
     * @return User object if authentication succeeds, null otherwise
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedPassword = rs.getString("password_hash");
                
                // Direct plain text password comparison instead of BCrypt
                if (password.equals(storedPassword)) {
                    User user = mapResultSetToUser(rs);
                    
                    // Update last login time
                    updateLastLogin(user.getIdUser());
                    
                    return user;
                }
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error authenticating user", ex);
        }
        
        return null;
    }
    
    /**
     * Update the last login time for a user
     * @param userId ID of the user
     */
    private void updateLastLogin(int userId) {
        String sql = "UPDATE users SET last_login = NOW() WHERE id_user = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error updating last login time", ex);
        }
    }
    
    /**
     * Get a user by their ID
     * @param userId ID of the user
     * @return User object if found, null otherwise
     */
    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE id_user = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting user by ID", ex);
        }
        
        return null;
    }
    
    /**
     * Get all users
     * @return List of all User objects
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY nama_lengkap";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error getting all users", ex);
        }
        
        return users;
    }
    
    /**
     * Create a new user
     * @param user User object to create
     * @param plainPassword Plain text password
     * @return true if creation succeeded, false otherwise
     */
    public boolean createUser(User user, String plainPassword) {
        String sql = "INSERT INTO users (username, password_hash, nama_lengkap, email, role) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            // Store password directly without hashing
            String passwordHash = plainPassword;
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, passwordHash);
            stmt.setString(3, user.getNamaLengkap());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getRole());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setIdUser(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error creating user", ex);
        }
        
        return false;
    }
    
    /**
     * Update an existing user
     * @param user User object to update
     * @return true if update succeeded, false otherwise
     */
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET nama_lengkap = ?, email = ?, role = ? WHERE id_user = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getNamaLengkap());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getRole());
            stmt.setInt(4, user.getIdUser());
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error updating user", ex);
        }
        
        return false;
    }
    
    /**
     * Change a user's password
     * @param userId ID of the user
     * @param newPassword New password to set
     * @return true if change succeeded, false otherwise
     */
    public boolean changePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password_hash = ? WHERE id_user = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Store password directly without hashing
            stmt.setString(1, newPassword);
            stmt.setInt(2, userId);
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error changing password", ex);
        }
        
        return false;
    }
    
    /**
     * Delete a user
     * @param userId ID of the user to delete
     * @return true if deletion succeeded, false otherwise
     */
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE id_user = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error deleting user", ex);
        }
        
        return false;
    }
    
    /**
     * Map a ResultSet to a User object
     * @param rs ResultSet containing user data
     * @return Mapped User object
     * @throws SQLException if an error occurs while accessing the ResultSet
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setIdUser(rs.getInt("id_user"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setNamaLengkap(rs.getString("nama_lengkap"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        
        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) {
            user.setLastLogin(lastLogin.toLocalDateTime());
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            user.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return user;
    }
}
