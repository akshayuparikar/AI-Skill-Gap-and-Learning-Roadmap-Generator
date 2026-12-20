package com.example.roadmap;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.roadmap.catalog.SkillCatalog;
import com.example.roadmap.dto.Roadmap;
import com.example.roadmap.dto.RoadmapWeek;
import com.example.roadmap.dto.SkillGap;
import com.example.roadmap.service.GapAnalysisService;
import com.example.roadmap.service.GapResult;
import com.example.roadmap.service.RoadmapInput;
import com.example.roadmap.service.RuleBasedRoadmapGenerator;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RuleBasedRoadmapGeneratorTest {

    private final SkillCatalog catalog = new SkillCatalog();
    private final GapAnalysisService gap = new GapAnalysisService(catalog);
    private final RuleBasedRoadmapGenerator generator = new RuleBasedRoadmapGenerator(catalog);

    private RoadmapInput input(Set<String> skills, int weeklyHours, int weeks) {
        GapResult r = gap.analyze("Java Backend Developer", skills);
        return new RoadmapInput("Asha", r.role(), List.copyOf(skills), r.missingSkills(), weeklyHours, weeks);
    }

    @Test
    void neverExceedsWeeklyHoursOrDuration() {
        Roadmap plan = generator.generate(input(Set.of("Java"), 10, 12));
        assertThat(plan.weeks().size()).isLessThanOrEqualTo(12);
        assertThat(plan.weeks()).allSatisfy(w -> assertThat(w.hours()).isLessThanOrEqualTo(10));
    }

    @Test
    void weeksAreNumberedConsecutivelyFromOne() {
        Roadmap plan = generator.generate(input(Set.of("Java"), 10, 12));
        for (int i = 0; i < plan.weeks().size(); i++) {
            assertThat(plan.weeks().get(i).weekNumber()).isEqualTo(i + 1);
        }
    }

    @Test
    void shortTimelineDefersLowPrioritySkills() {
        Roadmap plan = generator.generate(input(Set.of(), 5, 4));
        assertThat(plan.deferredSkills()).isNotEmpty();
        assertThat(plan.deferredSkills()).doesNotContain("Java").contains("Java (partially covered)");
        assertThat(plan.weeks()).hasSize(4);
    }

    @Test
    void generousTimelineEndsWithProjectAndInterviewWeeks() {
        Roadmap plan = generator.generate(input(Set.of("Java", "Spring Boot", "SQL", "REST APIs", "Git"), 40, 20));
        List<RoadmapWeek> weeks = plan.weeks();
        assertThat(weeks.get(weeks.size() - 2).focus()).isEqualTo("Portfolio project");
        assertThat(weeks.get(weeks.size() - 1).focus()).startsWith("Interview preparation");
    }

    @Test
    void candidateWhoKnowsEverythingGetsPortfolioPlan() {
        Set<String> all = Set.of("Java", "Spring Boot", "SQL", "REST APIs", "Data Structures & Algorithms",
                "Hibernate/JPA", "Git", "JUnit/Mockito", "Spring Security", "Docker", "Microservices",
                "Kafka/RabbitMQ", "AWS", "CI/CD");
        GapResult r = gap.analyze("Java Backend Developer", all);
        Roadmap plan = generator.generate(new RoadmapInput("Ravi", r.role(), List.copyOf(all), List.<SkillGap>of(), 10, 4));
        assertThat(r.readinessScore()).isEqualTo(100);
        assertThat(plan.summary()).contains("already cover");
        assertThat(plan.weeks()).hasSize(2);
    }

    @Test
    void firstWeekStartsWithTheMostImportantMissingSkill() {
        Roadmap plan = generator.generate(input(Set.of(), 10, 8));
        assertThat(plan.weeks().get(0).focus()).startsWith("Java");
    }
}
