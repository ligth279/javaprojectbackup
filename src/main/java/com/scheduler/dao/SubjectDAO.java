package com.scheduler.dao;

import com.scheduler.model.Subject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Subject entities
 */
public class SubjectDAO {
    
    private Connection connection;
    
    public SubjectDAO() {
        // Default constructor
    }
    
    public SubjectDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Create a new subject
     * @param subject the subject to create
     * @return the created subject with generated ID
     */
    public Subject create(Subject subject) {
        String sql = "INSERT INTO subjects (user_id, name, code, category) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, subject.getUserId());
            stmt.setString(2, subject.getName());
            stmt.setString(3, subject.getCode());
            stmt.setString(4, subject.getCategory());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating subject failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    subject.setId(generatedKeys.getLong(1));
                    subject.setCreatedAt(LocalDateTime.now());
                    subject.setUpdatedAt(LocalDateTime.now());
                } else {
                    throw new SQLException("Creating subject failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error creating subject", e);
        }
        
        return subject;
    }
    
    /**
     * Find subject by ID
     * @param id the subject ID
     * @return the subject if found
     */
    public Optional<Subject> findById(Long id) {
        String sql = "SELECT * FROM subjects WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToSubject(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding subject by ID", e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Find subject by name
     * @param name the subject name
     * @return the subject if found
     */
    public Optional<Subject> findByName(String name) {
        String sql = "SELECT * FROM subjects WHERE name = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToSubject(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding subject by name", e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Find subjects by user ID
     * @param userId the user ID
     * @return list of subjects for the user
     */
    public List<Subject> findByUserId(Long userId) {
        String sql = "SELECT * FROM subjects WHERE user_id = ? ORDER BY name";
        List<Subject> subjects = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subjects.add(mapResultSetToSubject(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding subjects by user ID", e);
        }
        
        return subjects;
    }
    
    /**
     * Find subjects by category
     * @param category the subject category
     * @return list of subjects in the category
     */
    public List<Subject> findByCategory(String category) {
        String sql = "SELECT * FROM subjects WHERE category = ? ORDER BY name";
        List<Subject> subjects = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, category);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subjects.add(mapResultSetToSubject(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding subjects by category", e);
        }
        
        return subjects;
    }
    
    /**
     * Get all subjects
     * @return list of all subjects
     */
    public List<Subject> findAll() {
        String sql = "SELECT * FROM subjects ORDER BY name";
        List<Subject> subjects = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                subjects.add(mapResultSetToSubject(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all subjects", e);
        }
        
        return subjects;
    }
    
    /**
     * Update an existing subject
     * @param subject the subject to update
     * @return the updated subject
     */
    public Subject update(Subject subject) {
        String sql = "UPDATE subjects SET user_id = ?, name = ?, code = ?, category = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, subject.getUserId());
            stmt.setString(2, subject.getName());
            stmt.setString(3, subject.getCode());
            stmt.setString(4, subject.getCategory());
            stmt.setLong(5, subject.getId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating subject failed, no rows affected.");
            }
            
            subject.setUpdatedAt(LocalDateTime.now());
        } catch (SQLException e) {
            throw new RuntimeException("Error updating subject", e);
        }
        
        return subject;
    }
    
    /**
     * Delete a subject by ID
     * @param id the subject ID to delete
     */
    public void delete(Long id) {
        String sql = "DELETE FROM subjects WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting subject", e);
        }
    }
    
    /**
     * Helper method to map ResultSet to Subject object
     */
    private Subject mapResultSetToSubject(ResultSet rs) throws SQLException {
        Subject subject = new Subject();
        subject.setId(rs.getLong("id"));
        subject.setUserId(rs.getLong("user_id"));
        subject.setName(rs.getString("name"));
        subject.setCode(rs.getString("code"));
        subject.setCategory(rs.getString("category"));
        
        // Handle timestamp conversion
        if (rs.getTimestamp("created_at") != null) {
            subject.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            subject.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        
        return subject;
    }
}