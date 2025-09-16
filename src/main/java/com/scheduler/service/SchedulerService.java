package com.scheduler.service;

import com.scheduler.dao.*;
import com.scheduler.model.*;
import com.scheduler.util.SlotConverter;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class containing business logic for the timetable scheduler
 */
public class SchedulerService {
    
    private final UserDAO userDAO;
    private final SleepDAO sleepDAO;
    private final WorkDAO workDAO;
    private final EventDAO eventDAO;
    private final SubjectDAO subjectDAO;
    private final SlotConverter slotConverter;
    
    public SchedulerService() {
        this.userDAO = new UserDAO();
        this.sleepDAO = new SleepDAO();
        this.workDAO = new WorkDAO();
        this.eventDAO = new EventDAO();
        this.subjectDAO = new SubjectDAO();
        this.slotConverter = new SlotConverter();
    }
    
    public SchedulerService(Connection conn) {
        this.userDAO = new UserDAO(conn);
        this.sleepDAO = new SleepDAO(conn);
        this.workDAO = new WorkDAO(conn);
        this.eventDAO = new EventDAO(conn);
        this.subjectDAO = new SubjectDAO(conn);
        this.slotConverter = new SlotConverter();
    }
    
    // User management methods
    public User createUser(String username, String email, String password) {
        User user = new User(username, email, password);
        return userDAO.create(user);
    }
    
    public Optional<User> getUserById(Long userId) {
        return userDAO.findById(userId);
    }
    
    public Optional<User> getUserByUsername(String username) {
        return userDAO.findByUsername(username);
    }
    
    // Sleep schedule methods
    public Sleep createSleepRecord(Long userId, LocalDate date, LocalTime bedTime, LocalTime wakeUpTime) {
        Sleep sleep = new Sleep(userId, date, bedTime, wakeUpTime);
        return sleepDAO.create(sleep);
    }
    
    public List<Sleep> getUserSleepHistory(Long userId, LocalDate startDate, LocalDate endDate) {
        return sleepDAO.findByUserIdAndDateRange(userId, startDate, endDate);
    }
    
    public double calculateAverageSleepDuration(Long userId, LocalDate startDate, LocalDate endDate) {
        List<Sleep> sleepRecords = getUserSleepHistory(userId, startDate, endDate);
        return sleepRecords.stream()
                .mapToInt(Sleep::getDurationMinutes)
                .average()
                .orElse(0.0);
    }
    
    // Work schedule methods
    public Work createWorkRecord(Long userId, LocalDate date, LocalTime startTime, LocalTime endTime, String company) {
        Work work = new Work(userId, date, startTime, endTime, company);
        return workDAO.create(work);
    }
    
    public List<Work> getUserWorkHistory(Long userId, LocalDate startDate, LocalDate endDate) {
        return workDAO.findByUserIdAndDateRange(userId, startDate, endDate);
    }
    
    public int calculateTotalWorkHours(Long userId, LocalDate startDate, LocalDate endDate) {
        List<Work> workRecords = getUserWorkHistory(userId, startDate, endDate);
        return workRecords.stream()
                .mapToInt(Work::getHoursWorked)
                .sum();
    }
    
    // Event management methods
    public Event createEvent(Long userId, String title, LocalDateTime startDateTime, LocalDateTime endDateTime) {
        Event event = new Event(userId, title, startDateTime, endDateTime);
        return eventDAO.create(event);
    }
    
    public List<Event> getUserEvents(Long userId, LocalDate startDate, LocalDate endDate) {
        return eventDAO.findByUserIdAndDateRange(userId, startDate, endDate);
    }
    
    public List<Event> getUpcomingEvents(Long userId, int daysAhead) {
        LocalDateTime fromDateTime = LocalDateTime.now();
        return eventDAO.findUpcomingEvents(userId, fromDateTime)
                .stream()
                .filter(event -> event.getStartDateTime().isBefore(fromDateTime.plusDays(daysAhead)))
                .collect(Collectors.toList());
    }
    
    public List<Event> getEventsByPriority(String priority) {
        return eventDAO.findByPriority(priority);
    }
    
    // Subject management methods
    public Subject createSubject(Long userId, String name, String code) {
        Subject subject = new Subject(userId, name, code);
        return subjectDAO.create(subject);
    }
    
    public List<Subject> getUserSubjects(Long userId) {
        return subjectDAO.findByUserId(userId);
    }
    
    public List<Subject> getSubjectsByCategory(String category) {
        return subjectDAO.findByCategory(category);
    }
    
    // Schedule analysis methods
    public boolean checkTimeConflicts(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        LocalDate date = startTime.toLocalDate();
        List<Event> dayEvents = getUserEvents(userId, date, date);
        
        return dayEvents.stream()
                .anyMatch(event -> 
                    (startTime.isBefore(event.getEndDateTime()) && endTime.isAfter(event.getStartDateTime()))
                );
    }
    
    public List<String> getAvailableTimeSlots(Long userId, LocalDate date, int slotDurationMinutes) {
        return slotConverter.generateAvailableSlots(userId, date, slotDurationMinutes);
    }
    
    public void optimizeSchedule(Long userId, LocalDate startDate, LocalDate endDate) {
        // TODO: Implement schedule optimization algorithm
        // This could include:
        // - Rearranging events based on priority
        // - Suggesting optimal study times based on sleep patterns
        // - Balancing work and personal time
        // - Identifying time conflicts and suggesting resolutions
    }
    
    // Statistics and reporting methods
    public String generateScheduleReport(Long userId, LocalDate startDate, LocalDate endDate) {
        StringBuilder report = new StringBuilder();
        report.append("Schedule Report for User ID: ").append(userId).append("\n");
        report.append("Period: ").append(startDate).append(" to ").append(endDate).append("\n\n");
        
        // Sleep statistics
        double avgSleep = calculateAverageSleepDuration(userId, startDate, endDate);
        report.append("Average Sleep Duration: ").append(String.format("%.1f hours", avgSleep / 60)).append("\n");
        
        // Work statistics
        int totalWorkHours = calculateTotalWorkHours(userId, startDate, endDate);
        report.append("Total Work Hours: ").append(totalWorkHours).append(" hours\n");
        
        // Event statistics
        List<Event> events = getUserEvents(userId, startDate, endDate);
        report.append("Total Events: ").append(events.size()).append("\n");
        
        return report.toString();
    }
    
    // Utility methods
    public boolean updateEventStatus(Long eventId, String status) {
        Optional<Event> eventOpt = eventDAO.findById(eventId);
        if (eventOpt.isPresent()) {
            Event event = eventOpt.get();
            event.setStatus(status);
            eventDAO.update(event);
            return true;
        }
        return false;
    }
    
    public boolean deleteEvent(Long eventId) {
        try {
            eventDAO.delete(eventId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    public Map<String, String[]> generateTimetable(int userId) throws SQLException {
        // TODO: Implement timetable generation logic
        // This should combine sleep, work, events, and subjects into a daily schedule
        return new java.util.HashMap<>();
    }
    
    public void printTimetable(Map<String, String[]> timetable) {
        System.out.println("=== Daily Timetable ===");
        for (Map.Entry<String, String[]> entry : timetable.entrySet()) {
            System.out.println(entry.getKey() + ": " + java.util.Arrays.toString(entry.getValue()));
        }
    }
}