package com.taskqueue.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskqueue.dto.TaskRequest;
import com.taskqueue.dto.TaskResponse;
import com.taskqueue.exception.InvalidTaskException;
import com.taskqueue.exception.TaskNotFoundException;
import com.taskqueue.model.Task;
import com.taskqueue.model.TaskStatus;
import com.taskqueue.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service layer - contains the business logic for task operations.
 *
 * This is the "brain" of our application. The Controller talks to this,
 * and this talks to the Repository (database).
 */
@Service
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    // List of valid task types
    private static final List<String> VALID_TASK_TYPES = Arrays.asList(
            "email_send", "csv_process", "report_generation"
    );

    private final TaskRepository taskRepository;
    private final ObjectMapper objectMapper; // For converting objects to JSON strings

    // Constructor injection (Spring automatically provides these)
    public TaskService(TaskRepository taskRepository, ObjectMapper objectMapper) {
        this.taskRepository = taskRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Submit a new task to the queue.
     *
     * Steps:
     * 1. Validate the task type
     * 2. Validate the payload
     * 3. Create a Task entity with PENDING status
     * 4. Save to database
     * 5. Return the task ID immediately (non-blocking!)
     */
    public TaskResponse submitTask(TaskRequest request) {
        // Step 1: Check if task type is valid
        String taskType = request.getTaskType().toLowerCase().trim();
        if (!VALID_TASK_TYPES.contains(taskType)) {
            throw new InvalidTaskException(
                    "Invalid task type: '" + taskType + "'. Valid types are: " + VALID_TASK_TYPES);
        }

        // Step 2: Validate payload based on task type
        validatePayload(taskType, request.getPayload());

        // Step 3: Create the task entity
        Task task = new Task();
        task.setTaskType(taskType);
        task.setStatus(TaskStatus.PENDING);

        // Convert the payload Map to a JSON string for storage
        try {
            String payloadJson = objectMapper.writeValueAsString(request.getPayload());
            task.setPayload(payloadJson);
        } catch (Exception e) {
            throw new InvalidTaskException("Invalid payload format: " + e.getMessage());
        }

        // Step 4: Save to database (ID is auto-generated as UUID)
        Task savedTask = taskRepository.save(task);
        log.info("[Task:{}] New task submitted - type: {}, status: PENDING", savedTask.getId(), taskType);

        // Step 5: Return response immediately (the worker will process it later)
        return TaskResponse.fromEntity(savedTask);
    }

    /**
     * Get a task by its ID.
     */
    public TaskResponse getTaskById(String taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        return TaskResponse.fromEntity(task);
    }

    /**
     * List all tasks, optionally filtered by status and/or type.
     */
    public List<TaskResponse> getAllTasks(TaskStatus status, String taskType) {
        List<Task> tasks;

        if (status != null && taskType != null) {
            // Filter by both status and type
            tasks = taskRepository.findByStatusAndTaskType(status, taskType);
        } else if (status != null) {
            // Filter by status only
            tasks = taskRepository.findByStatus(status);
        } else if (taskType != null) {
            // Filter by type only
            tasks = taskRepository.findByTaskType(taskType);
        } else {
            // No filter - return all
            tasks = taskRepository.findAll();
        }

        // Convert each Task entity to a TaskResponse DTO
        return tasks.stream()
                .map(TaskResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get task queue statistics - how many tasks in each status.
     */
    public Map<String, Long> getQueueStats() {
        return Map.of(
                "pending", taskRepository.countByStatus(TaskStatus.PENDING),
                "running", taskRepository.countByStatus(TaskStatus.RUNNING),
                "completed", taskRepository.countByStatus(TaskStatus.COMPLETED),
                "failed", taskRepository.countByStatus(TaskStatus.FAILED),
                "total", taskRepository.count()
        );
    }

    /**
     * Validate the payload based on the task type.
     * Each task type requires different fields.
     */
    private void validatePayload(String taskType, Map<String, Object> payload) {
        if (payload == null || payload.isEmpty()) {
            throw new InvalidTaskException("Payload cannot be empty");
        }

        switch (taskType) {
            case "email_send":
                // email_send requires: to, subject, body
                requireField(payload, "to", "email_send");
                requireField(payload, "subject", "email_send");
                requireField(payload, "body", "email_send");
                break;

            case "csv_process":
                // csv_process requires: file_url (or csv_data for inline), operation
                if (!payload.containsKey("file_url") && !payload.containsKey("csv_data")) {
                    throw new InvalidTaskException(
                            "csv_process requires 'file_url' or 'csv_data' in payload");
                }
                requireField(payload, "operation", "csv_process");
                break;

            case "report_generation":
                // report_generation requires: report_type
                requireField(payload, "report_type", "report_generation");
                break;
        }
    }

    /**
     * Helper: Check if a required field exists in the payload.
     */
    private void requireField(Map<String, Object> payload, String field, String taskType) {
        if (!payload.containsKey(field) || payload.get(field) == null
                || payload.get(field).toString().isBlank()) {
            throw new InvalidTaskException(
                    "Field '" + field + "' is required for task type '" + taskType + "'");
        }
    }
}
