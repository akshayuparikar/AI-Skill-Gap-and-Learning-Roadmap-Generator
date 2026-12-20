package com.example.roadmap.dto;

import com.example.roadmap.catalog.RoleRequirement;
import java.util.List;

public record RoleView(String name, List<RoleRequirement> requiredSkills) {
}
