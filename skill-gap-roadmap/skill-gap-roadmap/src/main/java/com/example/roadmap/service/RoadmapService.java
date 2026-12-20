package com.example.roadmap.service;

import com.example.roadmap.dto.Roadmap;
import com.example.roadmap.dto.RoadmapWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Chooses the AI planner when it is enabled, and falls back to the rule-based planner on any failure. */
@Service
public class RoadmapService {

    private static final Logger log = LoggerFactory.getLogger(RoadmapService.class);

    public record Result(Roadmap roadmap, String generatedBy) {
    }

    private final Optional<AiRoadmapGenerator> ai;
    private final RuleBasedRoadmapGenerator rules;

    public RoadmapService(Optional<AiRoadmapGenerator> ai, RuleBasedRoadmapGenerator rules) {
        this.ai = ai;
        this.rules = rules;
    }

    public Result create(RoadmapInput input) {
        if (ai.isPresent() && !input.missingSkills().isEmpty()) {
            try {
                return new Result(sanitize(ai.get().generate(input), input), "AI");
            } catch (Exception e) {
                log.warn("AI roadmap generation failed, using the rule-based planner: {}", e.getMessage());
            }
        }
        return new Result(rules.generate(input), "RULES");
    }

    /** Never trust model output blindly: cap the number of weeks and the hours per week. */
    private Roadmap sanitize(Roadmap raw, RoadmapInput input) {
        List<RoadmapWeek> weeks = new ArrayList<>();
        int number = 1;
        for (RoadmapWeek w : raw.weeks()) {
            if (number > input.durationWeeks()) {
                break;
            }
            weeks.add(new RoadmapWeek(number++,
                    w.focus() == null ? "Study" : w.focus(),
                    Math.min(Math.max(w.hours(), 1), input.weeklyHours()),
                    w.topics() == null ? List.of() : w.topics(),
                    w.resources() == null ? List.of() : w.resources(),
                    w.milestone() == null ? "" : w.milestone()));
        }
        return new Roadmap(raw.summary() == null ? "" : raw.summary(), weeks,
                raw.deferredSkills() == null ? List.of() : raw.deferredSkills());
    }
}
