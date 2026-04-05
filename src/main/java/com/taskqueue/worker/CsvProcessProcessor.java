package com.taskqueue.worker;

import com.taskqueue.model.CsvRecord;
import com.taskqueue.repository.CsvRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.StringReader;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Processor for "csv_process" task type.
 *
 * Supports two modes:
 * 1. "csv_data" in payload - inline CSV string (for testing)
 * 2. "file_url" in payload - path to a CSV file (simulated)
 *
 * Operations supported: "validate", "import", "count"
 */
@Component
public class CsvProcessProcessor implements TaskProcessor {

    private static final Logger log = LoggerFactory.getLogger(CsvProcessProcessor.class);
    private final CsvRecordRepository csvRecordRepository;

    public CsvProcessProcessor(CsvRecordRepository csvRecordRepository) {
        this.csvRecordRepository = csvRecordRepository;
    }

    @Override
    public String getTaskType() {
        return "csv_process";
    }

    @Override
    public String process(String taskId, Map<String, Object> payload) throws Exception {
        String operation = payload.get("operation").toString().toLowerCase();

        // Get CSV data - either inline or from file_url (simulated)
        String csvData;
        if (payload.containsKey("csv_data")) {
            csvData = payload.get("csv_data").toString();
        } else {
            // Simulate reading from file_url with sample data
            String fileUrl = payload.get("file_url").toString();
            log.info("[Task:{}] Simulating file download from: {}", taskId, fileUrl);
            Thread.sleep(1000); // Simulate download time
            csvData = "name,email,age\nJohn,john@email.com,25\nJane,jane@email.com,30\nBob,bob@email.com,22";
        }

        log.info("[Task:{}] Processing CSV with operation: {}", taskId, operation);

        // Parse CSV into rows
        List<String[]> rows = parseCsv(csvData);
        String[] headers = rows.isEmpty() ? new String[]{} : rows.get(0);
        List<String[]> dataRows = rows.size() > 1 ? rows.subList(1, rows.size()) : new ArrayList<>();

        log.info("[Task:{}] Parsed {} data rows (headers: {})", taskId, dataRows.size(),
                String.join(", ", headers));

        // Execute the requested operation
        switch (operation) {
            case "validate":
                return validateCsv(taskId, headers, dataRows);

            case "import":
                return importCsv(taskId, headers, dataRows);

            case "count":
                return String.format("{\"status\": \"success\", \"total_rows\": %d, \"columns\": %d}",
                        dataRows.size(), headers.length);

            default:
                throw new IllegalArgumentException("Unknown operation: " + operation +
                        ". Valid: validate, import, count");
        }
    }

    /**
     * Parse CSV string into a list of rows (each row is a String array).
     */
    private List<String[]> parseCsv(String csvData) throws Exception {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new StringReader(csvData))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    rows.add(line.split(","));
                }
            }
        }
        return rows;
    }

    /**
     * Validate CSV data - check for empty fields, correct column count, etc.
     */
    private String validateCsv(String taskId, String[] headers, List<String[]> dataRows) {
        int validRows = 0;
        int invalidRows = 0;
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < dataRows.size(); i++) {
            String[] row = dataRows.get(i);
            if (row.length != headers.length) {
                invalidRows++;
                errors.add("Row " + (i + 1) + ": expected " + headers.length +
                        " columns, got " + row.length);
            } else {
                validRows++;
            }
        }

        log.info("[Task:{}] Validation complete - valid: {}, invalid: {}",
                taskId, validRows, invalidRows);

        return String.format(
                "{\"status\": \"validated\", \"valid_rows\": %d, \"invalid_rows\": %d, \"total_rows\": %d}",
                validRows, invalidRows, dataRows.size());
    }

    /**
     * Import CSV data into the database (csv_records table).
     */
    private String importCsv(String taskId, String[] headers, List<String[]> dataRows) {
        int imported = 0;

        for (int i = 0; i < dataRows.size(); i++) {
            String[] row = dataRows.get(i);

            // Convert row to a simple JSON string
            StringBuilder json = new StringBuilder("{");
            for (int j = 0; j < headers.length && j < row.length; j++) {
                if (j > 0) json.append(", ");
                json.append("\"").append(headers[j].trim()).append("\": \"")
                        .append(row[j].trim()).append("\"");
            }
            json.append("}");

            // Save to database
            CsvRecord record = new CsvRecord();
            record.setTaskId(taskId);
            record.setRowNumber(i + 1);
            record.setData(json.toString());
            csvRecordRepository.save(record);
            imported++;
        }

        log.info("[Task:{}] Imported {} rows into database", taskId, imported);

        return String.format(
                "{\"status\": \"imported\", \"rows_imported\": %d, \"total_rows\": %d}",
                imported, dataRows.size());
    }
}
