package com.scheduler.model;

import java.time.LocalDateTime;

/**
 * Subject entity representing academic subjects in the timetable
 */
public class Subject {
    private Long id;
    private Long userId;
    private String name;
    private String code;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Subject() {}

    public Subject(Long userId, String name, String code) {
        this.userId = userId;
        this.name = name;
        this.code = code;
    }

    public Subject(Long id, Long userId, String name, String code, String category, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.code = code;
        this.category = category;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}