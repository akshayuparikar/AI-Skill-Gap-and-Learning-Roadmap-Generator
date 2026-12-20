package com.example.roadmap.service;

import com.example.roadmap.dto.Roadmap;
import java.util.stream.Collectors;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Asks an LLM (through Spring AI) for a personalised week-by-week plan and maps the answer
 * straight into the {@link Roadmap} record using structured output.
 * Enabled with app.ai.enabled=true.
 */
@Component
@ConditionalOnProperty(name = "app.ai.enabled", havingValue = "true")
public class AiRoadmapGenerator implements RoadmapGenerator {

    private static final String SYSTEM = """
            You are a career coach for freshers entering the IT industry in India.
            You create realistic, week-by-week learning roadmaps. Prefer free, well-known resources.
            Every week must include concrete topics, 1-3 resources, and a measurable milestone.
            Never schedule more hours in a week than the learner has available.
            """;

    private final ChatClient chatClient;

    public AiRoadmapGenerator(ChatClient.Builder builder) {
        this.chatClient = builder.defaultSystem(SYSTEM).build();
    }

    @Override
    public Roadmap generate(RoadmapInput in) {
        String missing = in.missingSkills().stream()
                .map(g -> g.skill() + " (" + g.importance() + ", about " + g.estimatedHours() + "h)")
                .collect(Collectors.joining(", "));
        String known = in.knownSkills().isEmpty() ? "none yet" : String.join(", ", in.knownSkills());
        String deferredRule = "List skills that do not fit in deferredSkills.";

        String prompt = """
                Learner: %s
                Target role: %s
                Skills already known: %s
                Skills to learn (priority order): %s
                Available time: %d hours per week for %d weeks.

                Create the roadmap. Rules:
                - Use at most %d weeks, numbered from 1.
                - Cover CORE skills first, then IMPORTANT, then NICE_TO_HAVE.
                - Put the last week or two towards a portfolio project and interview preparation if time allows.
                - hours per week must not exceed %d.
                - %s
                - summary: two sentences, encouraging but honest.
                """.formatted(in.candidateName(), in.targetRole(), known, missing,
                in.weeklyHours(), in.durationWeeks(), in.durationWeeks(), in.weeklyHours(), deferredRule);

        Roadmap roadmap = chatClient.prompt().user(prompt).call().entity(Roadmap.class);
        if (roadmap == null || roadmap.weeks() == null || roadmap.weeks().isEmpty()) {
            throw new IllegalStateException("The AI returned an empty roadmap");
        }
        return roadmap;
    }
}
