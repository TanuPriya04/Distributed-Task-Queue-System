package com.taskqueue.exception;

/**
 * Thrown when the task type is invalid or payload is missing required fields.
 */
public class InvalidTaskException extends RuntimeException {
    public InvalidTaskException(String message) {
        super(message);
    }
}
