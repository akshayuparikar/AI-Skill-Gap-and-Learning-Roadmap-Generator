package com.example.roadmap.catalog;

import java.util.List;

/** Learning metadata for one skill: effort estimate, topics to cover, and where to learn. */
public record SkillInfo(String name, int estimatedHours, List<String> topics, List<String> resources) {
}
