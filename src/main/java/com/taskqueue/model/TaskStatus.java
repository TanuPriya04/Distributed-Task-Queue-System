package com.taskqueue.model;

/**
 * Enum representing the possible states of a task.
 *
 * Flow: PENDING -> RUNNING -> COMPLETED (success)
 *                          -> FAILED (error)
 */
public enum TaskStatus {
    PENDING,     // Task is waiting in the queue
    RUNNING,     // Worker has picked it up and is processing
    COMPLETED,   // Task finished successfully
    FAILED       // Task encountered an error
}
