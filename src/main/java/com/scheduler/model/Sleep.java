package com.scheduler.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Sleep entity representing sleep schedule records
 */
public class Sleep {
    private Long id;
    private Long userId;
    private LocalDate date;
    private LocalTime bedTime;
    private LocalTime wakeUpTime;
    private Integer quality; // 1-5 rating
    private String notes;

    // Default constructor
    public Sleep() {}

    // Constructor with required fields
    public Sleep(Long userId, LocalDate date, LocalTime bedTime, LocalTime wakeUpTime) {
        this.userId = userId;
        this.date = date;
        this.bedTime = bedTime;
        this.wakeUpTime = wakeUpTime;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getBedTime() {
        return bedTime;
    }

    public void setBedTime(LocalTime bedTime) {
        this.bedTime = bedTime;
    }

    public LocalTime getWakeUpTime() {
        return wakeUpTime;
    }

    public void setWakeUpTime(LocalTime wakeUpTime) {
        this.wakeUpTime = wakeUpTime;
    }

    public Integer getQuality() {
        return quality;
    }

    public void setQuality(Integer quality) {
        this.quality = quality;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Calculate sleep duration in minutes
    public Integer getDurationMinutes() {
        if (bedTime != null && wakeUpTime != null) {
            if (wakeUpTime.isAfter(bedTime)) {
                // Same day
                return (int) java.time.Duration.between(bedTime, wakeUpTime).toMinutes();
            } else {
                // Next day
                return (int) java.time.Duration.between(bedTime, wakeUpTime.plusHours(24)).toMinutes();
            }
        }
        return 0;
    }

    @Override
    public String toString() {
        return "Sleep{" +
                "id=" + id +
                ", userId=" + userId +
                ", date=" + date +
                ", bedTime=" + bedTime +
                ", wakeUpTime=" + wakeUpTime +
                ", quality=" + quality +
                ", durationMinutes=" + getDurationMinutes() +
                '}';
    }
}