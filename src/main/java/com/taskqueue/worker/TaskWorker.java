package com.taskqueue.worker;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskqueue.model.Task;
import com.taskqueue.model.TaskStatus;
import com.taskqueue.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Background Worker - the heart of the task queue system.
 *
 * This worker runs continuously in the background (using @Scheduled).
 * Every 5 seconds, it checks the database for PENDING tasks
 * and processes the oldest one (FIFO order).
 *
 * Flow:
 * 1. Poll database for oldest PENDING task
 * 2. Set status to RUNNING
 * 3. Find the right processor for the task type
 * 4. Execute the processor
 * 5. Set status to COMPLETED (with result) or FAILED (with error)
 * 6. Record execution time
 */
@Component
public class TaskWorker {

    private static final Logger log = LoggerFactory.getLogger(TaskWorker.class);

    private final TaskRepository taskRepository;
    private final ObjectMapper objectMapper;

    // Map of task type -> processor (e.g., "email_send" -> EmailSendProcessor)
    private final Map<String, TaskProcessor> processorMap;

    /**
     * Constructor - Spring automatically injects all TaskProcessor beans.
     * We build a lookup map so we can quickly find the right processor.
     */
    public TaskWorker(TaskRepository taskRepository,
                      ObjectMapper objectMapper,
                      List<TaskProcessor> processors) {
        this.taskRepository = taskRepository;
        this.objectMapper = objectMapper;

        // Build the processor map: {"email_send": EmailSendProcessor, "csv_process": ...}
        this.processorMap = new HashMap<>();
        for (TaskProcessor processor : processors) {
            processorMap.put(processor.getTaskType(), processor);
            log.info("Registered processor for task type: {}", processor.getTaskType());
        }
    }

    /**
     * This method runs every 5 seconds (configured in application.properties).
     * It picks up the next PENDING task and processes it.
     */
    @Scheduled(fixedDelayString = "${task.worker.poll-interval:5000}")
    public void pollAndProcess() {
        // Find the oldest PENDING task
        Optional<Task> pendingTask = taskRepository.findNextPendingTask();

        if (pendingTask.isEmpty()) {
            // No tasks in queue - nothing to do
            return;
        }

        Task task = pendingTask.get();
        processTask(task);
    }

    /**
     * Process a single task.
     */
    private void processTask(Task task) {
        log.info("========================================");
        log.info("[Task:{}] PICKED UP - type: {}", task.getId(), task.getTaskType());

        // Step 1: Update status to RUNNING
        task.setStatus(TaskStatus.RUNNING);
        task.setStartedAt(LocalDateTime.now());
        taskRepository.save(task);

        long startTime = System.currentTimeMillis();

        try {
            // Step 2: Find the right processor for this task type
            TaskProcessor processor = processorMap.get(task.getTaskType());
            if (processor == null) {
                throw new IllegalArgumentException("No processor found for type: " + task.getTaskType());
            }

            // Step 3: Parse the payload JSON back into a Map
            Map<String, Object> payload = objectMapper.readValue(
                    task.getPayload(), new TypeReference<Map<String, Object>>() {});

            // Step 4: Execute the processor
            String result = processor.process(task.getId(), payload);

            // Step 5: Mark as COMPLETED with result
            long executionTime = System.currentTimeMillis() - startTime;
            task.setStatus(TaskStatus.COMPLETED);
            task.setResult(result);
            task.setCompletedAt(LocalDateTime.now());
            task.setExecutionTimeMs(executionTime);
            taskRepository.save(task);

            log.info("[Task:{}] COMPLETED in {}ms", task.getId(), executionTime);

        } catch (Exception e) {
            // Step 5 (error path): Mark as FAILED with error message
            long executionTime = System.currentTimeMillis() - startTime;
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            task.setCompletedAt(LocalDateTime.now());
            task.setExecutionTimeMs(executionTime);
            taskRepository.save(task);

            log.error("[Task:{}] FAILED after {}ms - Error: {}", task.getId(), executionTime, e.getMessage());
        }

        log.info("========================================");
    }
}
