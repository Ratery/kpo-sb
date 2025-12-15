package com.example.gateway.api;

import java.time.Instant;

public record ReportResponse(Long id, Long workId, String studentName, boolean plagiarized,
                             String status, Instant createdAt) {
}
