package com.example.roadmap.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record AnalysisRequest(
        @NotBlank @Size(max = 80) String candidateName,
        @NotBlank String targetRole,
        @NotEmpty @Size(max = 60) List<@NotBlank String> skills,
        @Min(1) @Max(60) int weeklyHours,
        @Min(1) @Max(52) int durationWeeks) {
}
