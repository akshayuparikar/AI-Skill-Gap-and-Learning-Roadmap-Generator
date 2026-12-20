package com.example.roadmap.dto;

import java.util.List;

public record RoadmapWeek(int weekNumber, String focus, int hours, List<String> topics,
                          List<String> resources, String milestone) {
}
