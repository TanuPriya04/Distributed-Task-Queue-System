package com.taskqueue.exception;

/**
 * Thrown when a task ID doesn't exist in the database.
 */
public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(String taskId) {
        super("Task not found with ID: " + taskId);
    }
}
