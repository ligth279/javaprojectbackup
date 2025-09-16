package com.scheduler.dao;

import com.scheduler.model.Work;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Work entities
 */
public class WorkDAO {
    
    private Connection connection;
    
    public WorkDAO() {
        // Default constructor
    }
    
    public WorkDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Create a new work record
     * @param work the work record to create
     * @return the created work record with generated ID
     */
    public Work create(Work work) {
        String sql = "INSERT INTO work (user_id, date, start_time, end_time, company, description) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, work.getUserId());
            stmt.setDate(2, Date.valueOf(work.getDate()));
            stmt.setTime(3, Time.valueOf(work.getStartTime()));
            stmt.setTime(4, Time.valueOf(work.getEndTime()));
            stmt.setString(5, work.getCompany());
            stmt.setString(6, work.getDescription());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating work record failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    work.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException("Creating work record failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error creating work record", e);
        }
        
        return work;
    }
    
    /**
     * Find work record by ID
     * @param id the work record ID
     * @return the work record if found
     */
    public Optional<Work> findById(Long id) {
        String sql = "SELECT * FROM work WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToWork(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding work record by ID", e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Find work records by user ID
     * @param userId the user ID
     * @return list of work records for the user
     */
    public List<Work> findByUserId(Long userId) {
        String sql = "SELECT * FROM work WHERE user_id = ? ORDER BY date DESC, start_time DESC";
        List<Work> workRecords = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    workRecords.add(mapResultSetToWork(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding work records by user ID", e);
        }
        
        return workRecords;
    }
    
    /**
     * Find work records by user ID and date range
     * @param userId the user ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of work records within the date range
     */
    public List<Work> findByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM work WHERE user_id = ? AND date BETWEEN ? AND ? ORDER BY date, start_time";
        List<Work> workRecords = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    workRecords.add(mapResultSetToWork(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding work records by user ID and date range", e);
        }
        
        return workRecords;
    }
    
    /**
     * Find work records by company
     * @param company the company name
     * @return list of work records for the company
     */
    public List<Work> findByCompany(String company) {
        String sql = "SELECT * FROM work WHERE company = ? ORDER BY date DESC";
        List<Work> workRecords = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, company);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    workRecords.add(mapResultSetToWork(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding work records by company", e);
        }
        
        return workRecords;
    }
    
    /**
     * Update an existing work record
     * @param work the work record to update
     * @return the updated work record
     */
    public Work update(Work work) {
        String sql = "UPDATE work SET user_id = ?, date = ?, start_time = ?, end_time = ?, company = ?, description = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, work.getUserId());
            stmt.setDate(2, Date.valueOf(work.getDate()));
            stmt.setTime(3, Time.valueOf(work.getStartTime()));
            stmt.setTime(4, Time.valueOf(work.getEndTime()));
            stmt.setString(5, work.getCompany());
            stmt.setString(6, work.getDescription());
            stmt.setLong(7, work.getId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating work record failed, no rows affected.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error updating work record", e);
        }
        
        return work;
    }
    
    /**
     * Delete a work record by ID
     * @param id the work record ID to delete
     */
    public void delete(Long id) {
        String sql = "DELETE FROM work WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting work record", e);
        }
    }
    
    /**
     * Helper method to map ResultSet to Work object
     */
    private Work mapResultSetToWork(ResultSet rs) throws SQLException {
        Work work = new Work();
        work.setId(rs.getLong("id"));
        work.setUserId(rs.getLong("user_id"));
        
        // Handle date conversion
        if (rs.getDate("date") != null) {
            work.setDate(rs.getDate("date").toLocalDate());
        }
        
        // Handle time conversion
        if (rs.getTime("start_time") != null) {
            work.setStartTime(rs.getTime("start_time").toLocalTime());
        }
        if (rs.getTime("end_time") != null) {
            work.setEndTime(rs.getTime("end_time").toLocalTime());
        }
        
        work.setCompany(rs.getString("company"));
        work.setDescription(rs.getString("description"));
        
        return work;
    }
}