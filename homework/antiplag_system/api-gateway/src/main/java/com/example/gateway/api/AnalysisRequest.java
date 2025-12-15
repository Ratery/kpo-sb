package com.example.gateway.api;

public record AnalysisRequest(Long workId, String studentName, String filename, String contentBase64) {
}
