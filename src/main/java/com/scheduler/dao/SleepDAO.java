package com.scheduler.dao;

import com.scheduler.model.Sleep;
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
 * Data Access Object for Sleep entities
 */
public class SleepDAO {
    
    private Connection connection;
    
    public SleepDAO() {
        // Default constructor
    }
    
    public SleepDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Create a new sleep record
     * @param sleep the sleep record to create
     * @return the created sleep record with generated ID
     */
    public Sleep create(Sleep sleep) {
        String sql = "INSERT INTO sleep (user_id, date, bed_time, wake_up_time, quality, notes) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, sleep.getUserId());
            stmt.setDate(2, Date.valueOf(sleep.getDate()));
            stmt.setTime(3, Time.valueOf(sleep.getBedTime()));
            stmt.setTime(4, Time.valueOf(sleep.getWakeUpTime()));
            stmt.setInt(5, sleep.getQuality());
            stmt.setString(6, sleep.getNotes());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating sleep record failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    sleep.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException("Creating sleep record failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error creating sleep record", e);
        }
        
        return sleep;
    }
    
    /**
     * Find sleep record by ID
     * @param id the sleep record ID
     * @return the sleep record if found
     */
    public Optional<Sleep> findById(Long id) {
        String sql = "SELECT * FROM sleep WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToSleep(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding sleep record by ID", e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Find sleep records by user ID
     * @param userId the user ID
     * @return list of sleep records for the user
     */
    public List<Sleep> findByUserId(Long userId) {
        String sql = "SELECT * FROM sleep WHERE user_id = ? ORDER BY date DESC";
        List<Sleep> sleepRecords = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sleepRecords.add(mapResultSetToSleep(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding sleep records by user ID", e);
        }
        
        return sleepRecords;
    }
    
    /**
     * Find sleep records by user ID and date range
     * @param userId the user ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of sleep records within the date range
     */
    public List<Sleep> findByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM sleep WHERE user_id = ? AND date BETWEEN ? AND ? ORDER BY date";
        List<Sleep> sleepRecords = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sleepRecords.add(mapResultSetToSleep(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding sleep records by user ID and date range", e);
        }
        
        return sleepRecords;
    }
    
    /**
     * Update an existing sleep record
     * @param sleep the sleep record to update
     * @return the updated sleep record
     */
    public Sleep update(Sleep sleep) {
        String sql = "UPDATE sleep SET user_id = ?, date = ?, bed_time = ?, wake_up_time = ?, quality = ?, notes = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, sleep.getUserId());
            stmt.setDate(2, Date.valueOf(sleep.getDate()));
            stmt.setTime(3, Time.valueOf(sleep.getBedTime()));
            stmt.setTime(4, Time.valueOf(sleep.getWakeUpTime()));
            stmt.setInt(5, sleep.getQuality());
            stmt.setString(6, sleep.getNotes());
            stmt.setLong(7, sleep.getId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating sleep record failed, no rows affected.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error updating sleep record", e);
        }
        
        return sleep;
    }
    
    /**
     * Delete a sleep record by ID
     * @param id the sleep record ID to delete
     */
    public void delete(Long id) {
        String sql = "DELETE FROM sleep WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting sleep record", e);
        }
    }
    
    /**
     * Helper method to map ResultSet to Sleep object
     */
    private Sleep mapResultSetToSleep(ResultSet rs) throws SQLException {
        Sleep sleep = new Sleep();
        sleep.setId(rs.getLong("id"));
        sleep.setUserId(rs.getLong("user_id"));
        
        // Handle date conversion
        if (rs.getDate("date") != null) {
            sleep.setDate(rs.getDate("date").toLocalDate());
        }
        
        // Handle time conversion
        if (rs.getTime("bed_time") != null) {
            sleep.setBedTime(rs.getTime("bed_time").toLocalTime());
        }
        if (rs.getTime("wake_up_time") != null) {
            sleep.setWakeUpTime(rs.getTime("wake_up_time").toLocalTime());
        }
        
        sleep.setQuality(rs.getInt("quality"));
        sleep.setNotes(rs.getString("notes"));
        
        return sleep;
    }
}