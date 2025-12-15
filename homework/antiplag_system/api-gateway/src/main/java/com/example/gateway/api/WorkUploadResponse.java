package com.example.gateway.api;

import java.time.Instant;

public record WorkUploadResponse(Long id, Long workId, String studentName, String originalFilename, String storedPath,
                                 Instant createdAt) {
}
