package com.example.roadmap.service;

import com.example.roadmap.dto.SkillGap;
import java.util.List;

public record GapResult(String role, List<String> matchedSkills, List<SkillGap> missingSkills, int readinessScore) {
}
