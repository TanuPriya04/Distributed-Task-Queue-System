package com.taskqueue.controller;

import com.taskqueue.dto.TaskRequest;
import com.taskqueue.dto.TaskResponse;
import com.taskqueue.model.TaskStatus;
import com.taskqueue.service.TaskService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller - handles all HTTP requests for tasks.
 *
 * API Endpoints:
 *   POST   /api/tasks          - Submit a new task
 *   GET    /api/tasks/{id}     - Get task status by ID
 *   GET    /api/tasks          - List all tasks (with optional filters)
 *   GET    /api/tasks/stats    - Get queue statistics
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private static final Logger log = LoggerFactory.getLogger(TaskController.class);
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // ==================== POST /api/tasks ====================

    /**
     * Submit a new task to the queue.
     *
     * Example request body:
     * {
     *   "taskType": "email_send",
     *   "payload": {
     *     "to": "user@example.com",
     *     "subject": "Hello",
     *     "body": "This is a test"
     *   }
     * }
     *
     * Returns the created task with ID and status = PENDING
     */
    @PostMapping
    public ResponseEntity<TaskResponse> submitTask(@Valid @RequestBody TaskRequest request) {
        log.info("Received task submission: type={}", request.getTaskType());
        TaskResponse response = taskService.submitTask(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED); // 201 Created
    }

    // ==================== GET /api/tasks/{id} ====================

    /**
     * Get task status and details by task ID.
     *
     * Example: GET /api/tasks/550e8400-e29b-41d4-a716-446655440000
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable String taskId) {
        TaskResponse response = taskService.getTaskById(taskId);
        return ResponseEntity.ok(response);
    }

    // ==================== GET /api/tasks ====================

    /**
     * List all tasks with optional filtering.
     *
     * Examples:
     *   GET /api/tasks                              - All tasks
     *   GET /api/tasks?status=PENDING               - Only pending tasks
     *   GET /api/tasks?taskType=email_send           - Only email tasks
     *   GET /api/tasks?status=COMPLETED&taskType=csv_process  - Combined filter
     */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String taskType) {
        List<TaskResponse> tasks = taskService.getAllTasks(status, taskType);
        return ResponseEntity.ok(tasks);
    }

    // ==================== GET /api/tasks/stats ====================

    /**
     * Get queue statistics.
     *
     * Returns:
     * {
     *   "pending": 5,
     *   "running": 1,
     *   "completed": 10,
     *   "failed": 2,
     *   "total": 18
     * }
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        return ResponseEntity.ok(taskService.getQueueStats());
    }
}
