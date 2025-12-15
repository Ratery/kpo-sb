package com.example.analysis.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnalysisRequest(
        @NotNull Long workId,
        @NotBlank String studentName,
        @NotBlank String filename,
        @NotBlank String contentBase64
) { }
