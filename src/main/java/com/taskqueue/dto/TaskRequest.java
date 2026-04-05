package com.taskqueue.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

/**
 * DTO (Data Transfer Object) for creating a new task.
 * This is what the user sends in the POST request body.
 *
 * Example JSON:
 * {
 *   "taskType": "email_send",
 *   "payload": {
 *     "to": "user@example.com",
 *     "subject": "Hello",
 *     "body": "This is a test email"
 *   }
 * }
 */
public class TaskRequest {

    @NotBlank(message = "taskType is required (email_send, csv_process, or report_generation)")
    private String taskType;

    /** Payload is a flexible map - different task types need different data */
    private Map<String, Object> payload;

    // Getters and Setters
    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
    }
}
