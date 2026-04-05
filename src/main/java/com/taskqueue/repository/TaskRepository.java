package com.taskqueue.repository;

import com.taskqueue.model.Task;
import com.taskqueue.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Task entity - handles all database operations.
 *
 * Spring Data JPA automatically implements these methods for us!
 * We just define the method signature, and Spring generates the SQL queries.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, String> {

    /**
     * Find all tasks with a given status.
     * Example: Find all PENDING tasks for the worker to process.
     */
    List<Task> findByStatus(TaskStatus status);

    /**
     * Find all tasks of a specific type.
     * Example: Find all "email_send" tasks.
     */
    List<Task> findByTaskType(String taskType);

    /**
     * Find tasks filtered by both status and type.
     */
    List<Task> findByStatusAndTaskType(TaskStatus status, String taskType);

    /**
     * Find the oldest PENDING task (FIFO - First In, First Out).
     * The worker uses this to pick the next task to process.
     */
    @Query("SELECT t FROM Task t WHERE t.status = 'PENDING' ORDER BY t.createdAt ASC LIMIT 1")
    Optional<Task> findNextPendingTask();

    /**
     * Count tasks by status (useful for dashboard/stats).
     */
    long countByStatus(TaskStatus status);
}
