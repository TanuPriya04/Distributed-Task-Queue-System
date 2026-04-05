package com.taskqueue.worker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Random;

/**
 * Processor for "report_generation" task type.
 *
 * Simulates generating a report (PDF/Excel).
 * In a real app, this would use a library like Apache POI or iText.
 */
@Component
public class ReportGenerationProcessor implements TaskProcessor {

    private static final Logger log = LoggerFactory.getLogger(ReportGenerationProcessor.class);
    private final Random random = new Random();

    @Override
    public String getTaskType() {
        return "report_generation";
    }

    @Override
    public String process(String taskId, Map<String, Object> payload) throws Exception {
        String reportType = payload.get("report_type").toString();
        String format = payload.getOrDefault("format", "pdf").toString();
        String title = payload.getOrDefault("title", "Generated Report").toString();

        log.info("[Task:{}] Generating {} report in {} format", taskId, reportType, format);
        log.info("[Task:{}] Report title: {}", taskId, title);

        // Simulate report generation work (3-6 seconds)
        int sleepTime = 3000 + random.nextInt(3000);
        log.info("[Task:{}] Generating report... ({}ms)", taskId, sleepTime);
        Thread.sleep(sleepTime);

        // Simulate report details
        int totalPages = 5 + random.nextInt(20);
        int totalRecords = 100 + random.nextInt(900);
        String generatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // Simulated file path where the report would be saved
        String filePath = "/reports/" + taskId + "." + format;

        String result = String.format(
                "{\"status\": \"generated\", \"report_type\": \"%s\", \"format\": \"%s\", " +
                "\"title\": \"%s\", \"pages\": %d, \"records\": %d, " +
                "\"file_path\": \"%s\", \"generated_at\": \"%s\"}",
                reportType, format, title, totalPages, totalRecords, filePath, generatedAt);

        log.info("[Task:{}] Report generated: {} pages, {} records", taskId, totalPages, totalRecords);
        return result;
    }
}
