package com.taskqueue.repository;

import com.taskqueue.model.CsvRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for CsvRecord - stores parsed CSV data.
 */
@Repository
public interface CsvRecordRepository extends JpaRepository<CsvRecord, Long> {

    /** Find all records imported by a specific task */
    List<CsvRecord> findByTaskId(String taskId);
}
