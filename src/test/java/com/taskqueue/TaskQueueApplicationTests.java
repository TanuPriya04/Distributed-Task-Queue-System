package com.taskqueue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskqueue.dto.TaskRequest;
import com.taskqueue.model.Task;
import com.taskqueue.model.TaskStatus;
import com.taskqueue.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the Task Queue System.
 * These tests verify the API endpoints and task processing logic.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TaskQueueApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        // Clean database before each test
        taskRepository.deleteAll();
    }

    // ==================== TEST 1: Submit email_send task ====================
    @Test
    void testSubmitEmailTask() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTaskType("email_send");
        request.setPayload(Map.of(
                "to", "test@example.com",
                "subject", "Test Subject",
                "body", "Hello World"
        ));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.taskType").value("email_send"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        // Verify task is saved in database
        assertEquals(1, taskRepository.count());
    }

    // ==================== TEST 2: Submit csv_process task ====================
    @Test
    void testSubmitCsvTask() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTaskType("csv_process");
        request.setPayload(Map.of(
                "csv_data", "name,age\nAlice,25\nBob,30",
                "operation", "validate"
        ));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.taskType").value("csv_process"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    // ==================== TEST 3: Submit report_generation task ====================
    @Test
    void testSubmitReportTask() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTaskType("report_generation");
        request.setPayload(Map.of(
                "report_type", "sales",
                "format", "pdf",
                "title", "Monthly Sales Report"
        ));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.taskType").value("report_generation"));
    }

    // ==================== TEST 4: Invalid task type returns 400 ====================
    @Test
    void testInvalidTaskType() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTaskType("invalid_type");
        request.setPayload(Map.of("key", "value"));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ==================== TEST 5: Missing payload fields returns 400 ====================
    @Test
    void testMissingPayloadFields() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTaskType("email_send");
        request.setPayload(Map.of("to", "test@example.com"));
        // Missing "subject" and "body"

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ==================== TEST 6: Get task by ID ====================
    @Test
    void testGetTaskById() throws Exception {
        // First, submit a task
        TaskRequest request = new TaskRequest();
        request.setTaskType("email_send");
        request.setPayload(Map.of("to", "a@b.com", "subject", "Hi", "body", "Hello"));

        String response = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn().getResponse().getContentAsString();

        // Extract task ID from response
        String taskId = objectMapper.readTree(response).get("id").asText();

        // Get the task by ID
        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.taskType").value("email_send"));
    }

    // ==================== TEST 7: Task not found returns 404 ====================
    @Test
    void testTaskNotFound() throws Exception {
        mockMvc.perform(get("/api/tasks/non-existent-id"))
                .andExpect(status().isNotFound());
    }

    // ==================== TEST 8: List all tasks ====================
    @Test
    void testListAllTasks() throws Exception {
        // Submit two tasks
        submitEmailTask();
        submitEmailTask();

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // ==================== TEST 9: Filter tasks by status ====================
    @Test
    void testFilterByStatus() throws Exception {
        submitEmailTask();

        mockMvc.perform(get("/api/tasks?status=PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/tasks?status=COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ==================== TEST 10: Get queue stats ====================
    @Test
    void testGetQueueStats() throws Exception {
        submitEmailTask();
        submitEmailTask();

        mockMvc.perform(get("/api/tasks/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pending").value(2))
                .andExpect(jsonPath("$.total").value(2));
    }

    // Helper method to submit an email task
    private void submitEmailTask() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTaskType("email_send");
        request.setPayload(Map.of("to", "a@b.com", "subject", "Hi", "body", "Hello"));

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }
}
