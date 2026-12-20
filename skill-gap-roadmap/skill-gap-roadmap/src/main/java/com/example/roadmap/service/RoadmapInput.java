package com.example.roadmap.service;

import com.example.roadmap.dto.SkillGap;
import java.util.List;

public record RoadmapInput(String candidateName, String targetRole, List<String> knownSkills,
                           List<SkillGap> missingSkills, int weeklyHours, int durationWeeks) {
}
