package com.example.roadmap.dto;

import java.time.Instant;
import java.util.List;

public record AnalysisResponse(Long id, String candidateName, String targetRole, int readinessScore,
                               List<String> matchedSkills, List<SkillGap> missingSkills,
                               Roadmap roadmap, String generatedBy, Instant createdAt) {
}
