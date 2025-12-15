package com.example.storage.api;

import com.example.storage.model.Work;

import java.time.Instant;

public record WorkResponse(Long id, Long workId, String studentName, String originalFilename, String storedPath,
                           Instant createdAt) {
    public static WorkResponse from(Work work) {
        return new WorkResponse(work.getId(), work.getWorkId(), work.getStudentName(),
                work.getOriginalFilename(), work.getStoredPath(), work.getCreatedAt());
    }
}
