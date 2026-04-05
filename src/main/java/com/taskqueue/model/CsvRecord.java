package com.taskqueue.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity to store CSV records after processing.
 * When csv_process task runs, parsed rows are saved here.
 */
@Entity
@Table(name = "csv_records")
public class CsvRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Which task processed this record */
    private String taskId;

    /** Row number from the CSV file */
    private Integer rowNumber;

    /** The CSV row data stored as JSON string */
    @Column(columnDefinition = "TEXT")
    private String data;

    private LocalDateTime importedAt;

    @PrePersist
    public void prePersist() {
        this.importedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }

    public Integer getRowNumber() { return rowNumber; }
    public void setRowNumber(Integer rowNumber) { this.rowNumber = rowNumber; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    public LocalDateTime getImportedAt() { return importedAt; }
    public void setImportedAt(LocalDateTime importedAt) { this.importedAt = importedAt; }
}
