package com.taskqueue.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Task Entity - This is our database table.
 *
 * Each row in the "tasks" table represents one task.
 * JPA (Hibernate) will automatically create this table for us.
 */
@Entity
@Table(name = "tasks", indexes = {
    // Index on status column for faster queries when worker polls for PENDING tasks
    @Index(name = "idx_task_status", columnList = "status"),
    @Index(name = "idx_task_type", columnList = "taskType"),
    @Index(name = "idx_task_created", columnList = "createdAt")
})
public class Task {

    /**
     * Unique ID for each task (UUID format like: 550e8400-e29b-41d4-a716-446655440000)
     */
    @Id
    @Column(length = 36)
    private String id;

    /**
     * Type of task: "email_send", "csv_process", or "report_generation"
     */
    @Column(nullable = false)
    private String taskType;

    /**
     * Task status: PENDING -> RUNNING -> COMPLETED or FAILED
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    /**
     * JSON payload containing task-specific data
     * For email_send: {"to": "user@example.com", "subject": "Hello", "body": "Hi there"}
     * Stored as a large text field to hold JSON data
     */
    @Column(columnDefinition = "TEXT")
    private String payload;

    /**
     * Result of the task after completion (stored as JSON text)
     */
    @Column(columnDefinition = "TEXT")
    private String result;

    /**
     * Error message if task failed
     */
    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * When the task was created
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * When the worker started processing this task
     */
    private LocalDateTime startedAt;

    /**
     * When the task finished (completed or failed)
     */
    private LocalDateTime completedAt;

    /**
     * How long the task took to execute (in milliseconds)
     */
    private Long executionTimeMs;

    /**
     * Auto-set the ID and createdAt before saving to database
     */
    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = TaskStatus.PENDING;
        }
    }

    // ==================== GETTERS AND SETTERS ====================

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(Long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
}
