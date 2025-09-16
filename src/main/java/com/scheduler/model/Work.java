package com.scheduler.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Work entity representing work schedule records
 */
public class Work {
    private Long id;
    private Long userId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String company;
    private String description;

    // Default constructor
    public Work() {}

    // Constructor with required fields
    public Work(Long userId, LocalDate date, LocalTime startTime, LocalTime endTime, String company) {
        this.userId = userId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.company = company;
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

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Calculate hours worked
    public int getHoursWorked() {
        if (startTime != null && endTime != null) {
            return (int) java.time.Duration.between(startTime, endTime).toHours();
        }
        return 0;
    }

    @Override
    public String toString() {
        return "Work{" +
                "id=" + id +
                ", userId=" + userId +
                ", date=" + date +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", company='" + company + '\'' +
                ", hoursWorked=" + getHoursWorked() +
                '}';
    }
}