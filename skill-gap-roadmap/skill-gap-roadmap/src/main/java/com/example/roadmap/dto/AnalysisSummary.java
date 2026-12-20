package com.example.roadmap.dto;

import java.time.Instant;

public record AnalysisSummary(Long id, String candidateName, String targetRole, int readinessScore,
                              String generatedBy, Instant createdAt) {
}
