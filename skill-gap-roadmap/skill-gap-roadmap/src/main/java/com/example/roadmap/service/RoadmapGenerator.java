package com.example.roadmap.service;

import com.example.roadmap.dto.Roadmap;

public interface RoadmapGenerator {
    Roadmap generate(RoadmapInput input);
}
