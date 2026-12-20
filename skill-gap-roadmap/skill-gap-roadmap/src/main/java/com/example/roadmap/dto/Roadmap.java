package com.example.roadmap.dto;

import java.util.List;

/** The learning plan. This record is also the structured-output schema handed to the LLM. */
public record Roadmap(String summary, List<RoadmapWeek> weeks, List<String> deferredSkills) {
}
