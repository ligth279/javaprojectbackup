package com.scheduler.util;

import com.scheduler.model.Event;
import com.scheduler.model.Work;
import com.scheduler.model.Sleep;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for converting and managing time slots in the scheduler
 */
public class SlotConverter {
    
    private static final LocalTime DEFAULT_DAY_START = LocalTime.of(6, 0);  // 6:00 AM
    private static final LocalTime DEFAULT_DAY_END = LocalTime.of(23, 0);   // 11:00 PM
    private static final int DEFAULT_SLOT_DURATION = 30; // 30 minutes
    
    /**
     * Convert time to slot index (30-minute slots starting from 6:00 AM)
     * @param time the time to convert
     * @return slot index
     */
    public int timeToSlot(LocalTime time) {
        int totalMinutes = time.getHour() * 60 + time.getMinute();
        int startMinutes = DEFAULT_DAY_START.getHour() * 60 + DEFAULT_DAY_START.getMinute();
        return (totalMinutes - startMinutes) / DEFAULT_SLOT_DURATION;
    }
    
    /**
     * Convert slot index to time
     * @param slotIndex the slot index
     * @return the corresponding time
     */
    public LocalTime slotToTime(int slotIndex) {
        int totalMinutes = (DEFAULT_DAY_START.getHour() * 60 + DEFAULT_DAY_START.getMinute()) 
                          + (slotIndex * DEFAULT_SLOT_DURATION);
        return LocalTime.of(totalMinutes / 60, totalMinutes % 60);
    }
    
    /**
     * Calculate duration in slots
     * @param startTime start time
     * @param endTime end time
     * @return number of slots
     */
    public int calculateDurationInSlots(LocalTime startTime, LocalTime endTime) {
        int startSlot = timeToSlot(startTime);
        int endSlot = timeToSlot(endTime);
        return endSlot - startSlot;
    }
    
    /**
     * Generate available time slots for a user on a specific date
     * @param userId the user ID
     * @param date the date
     * @param slotDurationMinutes duration of each slot in minutes
     * @return list of available time slot strings
     */
    public List<String> generateAvailableSlots(Long userId, LocalDate date, int slotDurationMinutes) {
        List<String> availableSlots = new ArrayList<>();
        
        // Generate all possible slots for the day
        LocalTime currentTime = DEFAULT_DAY_START;
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        while (currentTime.isBefore(DEFAULT_DAY_END)) {
            LocalTime slotEnd = currentTime.plusMinutes(slotDurationMinutes);
            
            // Check if this slot is available (not occupied by work, sleep, or events)
            if (isSlotAvailable(userId, date, currentTime, slotEnd)) {
                String slotString = currentTime.format(timeFormatter) + " - " + slotEnd.format(timeFormatter);
                availableSlots.add(slotString);
            }
            
            currentTime = currentTime.plusMinutes(slotDurationMinutes);
        }
        
        return availableSlots;
    }
    
    /**
     * Check if a time slot is available (not conflicting with existing schedules)
     * @param userId user ID
     * @param date date
     * @param startTime slot start time
     * @param endTime slot end time
     * @return true if available, false if occupied
     */
    private boolean isSlotAvailable(Long userId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        // TODO: This would need to check against actual database records
        // For now, return true as a placeholder
        // In a real implementation, this would query:
        // - Work schedules for the date
        // - Events for the date
        // - Sleep schedule (if it overlaps with the time)
        return true;
    }
    
    /**
     * Convert event to time slot representation
     * @param event the event
     * @return string representation of time slots
     */
    public String eventToSlotString(Event event) {
        if (event.getStartDateTime() == null || event.getEndDateTime() == null) {
            return "No time specified";
        }
        
        LocalTime startTime = event.getStartDateTime().toLocalTime();
        LocalTime endTime = event.getEndDateTime().toLocalTime();
        int startSlot = timeToSlot(startTime);
        int endSlot = timeToSlot(endTime);
        
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        return String.format("Slots %d-%d (%s - %s)", 
                           startSlot, endSlot, 
                           startTime.format(timeFormatter), 
                           endTime.format(timeFormatter));
    }
    
    /**
     * Convert work schedule to time slot representation
     * @param work the work schedule
     * @return string representation of time slots
     */
    public String workToSlotString(Work work) {
        if (work.getStartTime() == null || work.getEndTime() == null) {
            return "No time specified";
        }
        
        LocalTime startTime = work.getStartTime();
        LocalTime endTime = work.getEndTime();
        int startSlot = timeToSlot(startTime);
        int endSlot = timeToSlot(endTime);
        
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        return String.format("Slots %d-%d (%s - %s)", 
                           startSlot, endSlot, 
                           startTime.format(timeFormatter), 
                           endTime.format(timeFormatter));
    }
    
    /**
     * Find optimal time slot for a new event
     * @param userId user ID
     * @param date preferred date
     * @param durationMinutes required duration in minutes
     * @param preferredStartTime preferred start time (optional)
     * @return suggested time slot or null if no suitable slot found
     */
    public LocalTime findOptimalSlot(Long userId, LocalDate date, int durationMinutes, LocalTime preferredStartTime) {
        List<String> availableSlots = generateAvailableSlots(userId, date, durationMinutes);
        
        if (availableSlots.isEmpty()) {
            return null;
        }
        
        // If no preferred time, return the first available slot
        if (preferredStartTime == null) {
            String firstSlot = availableSlots.get(0);
            return parseTimeFromSlotString(firstSlot);
        }
        
        // Find the slot closest to preferred time
        LocalTime bestSlot = null;
        long minDifference = Long.MAX_VALUE;
        
        for (String slotString : availableSlots) {
            LocalTime slotTime = parseTimeFromSlotString(slotString);
            long difference = Math.abs(java.time.Duration.between(preferredStartTime, slotTime).toMinutes());
            
            if (difference < minDifference) {
                minDifference = difference;
                bestSlot = slotTime;
            }
        }
        
        return bestSlot;
    }
    
    /**
     * Parse time from slot string format "HH:mm - HH:mm"
     * @param slotString the slot string
     * @return the start time
     */
    private LocalTime parseTimeFromSlotString(String slotString) {
        String[] parts = slotString.split(" - ");
        if (parts.length > 0) {
            return LocalTime.parse(parts[0], DateTimeFormatter.ofPattern("HH:mm"));
        }
        return LocalTime.now();
    }
    
    /**
     * Format time slot for display
     * @param startTime start time
     * @param endTime end time
     * @return formatted string
     */
    public String formatTimeSlot(LocalTime startTime, LocalTime endTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return startTime.format(formatter) + " - " + endTime.format(formatter);
    }
    
    /**
     * Check if two time periods overlap
     * @param start1 start of first period
     * @param end1 end of first period
     * @param start2 start of second period
     * @param end2 end of second period
     * @return true if periods overlap
     */
    public boolean timePeriodsOverlap(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
    
    /**
     * Calculate total free time in a day
     * @param userId user ID
     * @param date date
     * @return total free time in minutes
     */
    public int calculateFreeTimeMinutes(Long userId, LocalDate date) {
        // TODO: Implement by checking all scheduled activities
        // This would calculate total day minutes minus scheduled time
        int totalDayMinutes = (int) java.time.Duration.between(DEFAULT_DAY_START, DEFAULT_DAY_END).toMinutes();
        // Placeholder: assume 8 hours are scheduled
        return totalDayMinutes - (8 * 60);
    }
}