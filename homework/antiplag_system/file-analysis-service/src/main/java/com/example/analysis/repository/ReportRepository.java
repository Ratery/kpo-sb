package com.example.analysis.repository;

import com.example.analysis.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByWorkId(Long workId);
    Optional<Report> findFirstByWorkIdAndChecksumAndStudentNameNotOrderByCreatedAtAsc(Long workId, String checksum, String studentName);
}
