package com.example.roadmap.dto;

import com.example.roadmap.catalog.Importance;

public record SkillGap(String skill, Importance importance, int estimatedHours) {
}
