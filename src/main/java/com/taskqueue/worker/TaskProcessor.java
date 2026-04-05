package com.taskqueue.worker;

import java.util.Map;

/**
 * Interface that all task processors must implement.
 *
 * This follows the Strategy Pattern - each task type has its own processor class
 * that implements this interface. This makes it easy to add new task types later.
 */
public interface TaskProcessor {

    /**
     * Process the task and return the result as a string.
     *
     * @param taskId  - the unique task ID (for logging)
     * @param payload - the task data as a Map
     * @return result string (will be stored in the task's "result" field)
     */
    String process(String taskId, Map<String, Object> payload) throws Exception;

    /**
     * Which task type this processor handles.
     * @return task type string like "email_send"
     */
    String getTaskType();
}
