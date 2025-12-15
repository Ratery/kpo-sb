package com.example.analysis.api;

import com.example.analysis.model.Report;

import java.time.Instant;

public record ReportResponse(Long id, Long workId, String studentName, boolean plagiarized,
                             String status, Instant createdAt) {
    public static ReportResponse from(Report report) {
        return new ReportResponse(report.getId(), report.getWorkId(), report.getStudentName(),
                report.isPlagiarized(), report.getStatus(), report.getCreatedAt());
    }
}
