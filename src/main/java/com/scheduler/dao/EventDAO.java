package com.scheduler.dao;

import com.scheduler.model.Event;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Event entities
 */
public class EventDAO {
    
    private Connection connection;
    
    public EventDAO() {
        // Default constructor
    }
    
    public EventDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Create a new event
     * @param event the event to create
     * @return the created event with generated ID
     */
    public Event create(Event event) {
        String sql = "INSERT INTO events (user_id, title, start_date_time, end_date_time, description, status, priority, location) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, event.getUserId());
            stmt.setString(2, event.getTitle());
            stmt.setTimestamp(3, Timestamp.valueOf(event.getStartDateTime()));
            stmt.setTimestamp(4, Timestamp.valueOf(event.getEndDateTime()));
            stmt.setString(5, event.getDescription());
            stmt.setString(6, event.getStatus());
            stmt.setString(7, event.getPriority());
            stmt.setString(8, event.getLocation());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating event failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    event.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException("Creating event failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error creating event", e);
        }
        
        return event;
    }
    
    /**
     * Find event by ID
     * @param id the event ID
     * @return the event if found
     */
    public Optional<Event> findById(Long id) {
        String sql = "SELECT * FROM events WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToEvent(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding event by ID", e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Find events by user ID
     * @param userId the user ID
     * @return list of events for the user
     */
    public List<Event> findByUserId(Long userId) {
        String sql = "SELECT * FROM events WHERE user_id = ? ORDER BY start_date_time";
        List<Event> events = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(mapResultSetToEvent(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding events by user ID", e);
        }
        
        return events;
    }
    
    /**
     * Find events by user ID and date range
     * @param userId the user ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of events within the date range
     */
    public List<Event> findByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM events WHERE user_id = ? AND DATE(start_date_time) BETWEEN ? AND ? ORDER BY start_date_time";
        List<Event> events = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.setString(2, startDate.toString());
            stmt.setString(3, endDate.toString());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(mapResultSetToEvent(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding events by user ID and date range", e);
        }
        
        return events;
    }
    
    /**
     * Find events by priority level
     * @param priority the priority level
     * @return list of events with the specified priority
     */
    public List<Event> findByPriority(String priority) {
        String sql = "SELECT * FROM events WHERE priority = ? ORDER BY start_date_time";
        List<Event> events = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, priority);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(mapResultSetToEvent(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding events by priority", e);
        }
        
        return events;
    }
    
    /**
     * Find upcoming events for a user
     * @param userId the user ID
     * @param fromDateTime the starting date and time
     * @return list of upcoming events
     */
    public List<Event> findUpcomingEvents(Long userId, LocalDateTime fromDateTime) {
        String sql = "SELECT * FROM events WHERE user_id = ? AND start_date_time >= ? ORDER BY start_date_time";
        List<Event> events = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.setTimestamp(2, Timestamp.valueOf(fromDateTime));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(mapResultSetToEvent(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding upcoming events", e);
        }
        
        return events;
    }
    
    /**
     * Update an existing event
     * @param event the event to update
     * @return the updated event
     */
    public Event update(Event event) {
        String sql = "UPDATE events SET user_id = ?, title = ?, start_date_time = ?, end_date_time = ?, description = ?, status = ?, priority = ?, location = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, event.getUserId());
            stmt.setString(2, event.getTitle());
            stmt.setTimestamp(3, Timestamp.valueOf(event.getStartDateTime()));
            stmt.setTimestamp(4, Timestamp.valueOf(event.getEndDateTime()));
            stmt.setString(5, event.getDescription());
            stmt.setString(6, event.getStatus());
            stmt.setString(7, event.getPriority());
            stmt.setString(8, event.getLocation());
            stmt.setLong(9, event.getId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating event failed, no rows affected.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error updating event", e);
        }
        
        return event;
    }
    
    /**
     * Delete an event by ID
     * @param id the event ID to delete
     */
    public void delete(Long id) {
        String sql = "DELETE FROM events WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting event", e);
        }
    }
    
    /**
     * Helper method to map ResultSet to Event object
     */
    private Event mapResultSetToEvent(ResultSet rs) throws SQLException {
        Event event = new Event();
        event.setId(rs.getLong("id"));
        event.setUserId(rs.getLong("user_id"));
        event.setTitle(rs.getString("title"));
        
        // Handle timestamp conversion
        if (rs.getTimestamp("start_date_time") != null) {
            event.setStartDateTime(rs.getTimestamp("start_date_time").toLocalDateTime());
        }
        if (rs.getTimestamp("end_date_time") != null) {
            event.setEndDateTime(rs.getTimestamp("end_date_time").toLocalDateTime());
        }
        
        event.setDescription(rs.getString("description"));
        event.setStatus(rs.getString("status"));
        event.setPriority(rs.getString("priority"));
        event.setLocation(rs.getString("location"));
        
        return event;
    }
}