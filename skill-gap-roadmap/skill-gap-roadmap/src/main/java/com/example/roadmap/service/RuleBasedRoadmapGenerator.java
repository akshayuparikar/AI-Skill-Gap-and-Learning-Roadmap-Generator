package com.example.roadmap.service;

import com.example.roadmap.catalog.SkillCatalog;
import com.example.roadmap.catalog.SkillInfo;
import com.example.roadmap.dto.Roadmap;
import com.example.roadmap.dto.RoadmapWeek;
import com.example.roadmap.dto.SkillGap;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Offline planner. Packs missing skills, most important first, into the candidate's weekly hours.
 * It is the fallback when the AI is disabled or fails, so the app always returns a usable plan.
 */
@Component
public class RuleBasedRoadmapGenerator implements RoadmapGenerator {

    private final SkillCatalog catalog;

    public RuleBasedRoadmapGenerator(SkillCatalog catalog) {
        this.catalog = catalog;
    }

    private record Task(String skill, int hours, double fromFrac, double toFrac) {
    }

    @Override
    public Roadmap generate(RoadmapInput input) {
        int weeklyHours = input.weeklyHours();
        int duration = input.durationWeeks();

        List<List<Task>> weeks = new ArrayList<>();
        for (int i = 0; i < duration; i++) {
            weeks.add(new ArrayList<>());
        }
        List<String> deferred = new ArrayList<>();
        int scheduledSkills = 0;

        int week = 0;
        int remaining = weeklyHours;

        for (SkillGap gap : input.missingSkills()) {
            int total = Math.max(1, catalog.infoFor(gap.skill()).estimatedHours());
            int left = total;
            int done = 0;
            while (left > 0 && week < duration) {
                int chunk = Math.min(left, remaining);
                weeks.get(week).add(new Task(gap.skill(), chunk, (double) done / total, (double) (done + chunk) / total));
                left -= chunk;
                done += chunk;
                remaining -= chunk;
                if (remaining == 0) {
                    week++;
                    remaining = weeklyHours;
                }
            }
            if (left == 0) {
                scheduledSkills++;
            } else if (left == total) {
                deferred.add(gap.skill());
            } else {
                deferred.add(gap.skill() + " (partially covered)");
            }
        }

        List<RoadmapWeek> result = new ArrayList<>();
        int number = 1;
        for (List<Task> tasks : weeks) {
            if (!tasks.isEmpty()) {
                result.add(toWeek(number, tasks));
            }
            number++;
        }

        // Use leftover weeks (at most two) for a portfolio project and interview preparation.
        int nextFree = result.size() + 1;
        List<String> topSkills = input.missingSkills().stream().limit(3).map(SkillGap::skill).toList();
        if (nextFree <= duration) {
            String stack = topSkills.isEmpty() ? String.join(", ", input.knownSkills().stream().limit(3).toList())
                    : String.join(", ", topSkills);
            result.add(new RoadmapWeek(nextFree, "Portfolio project", weeklyHours,
                    List.of("Plan a small end-to-end project using " + stack,
                            "Write a README with screenshots and setup steps",
                            "Deploy it and push the code to GitHub"),
                    List.of("GitHub Pages / Render / Railway free tiers"),
                    "A live, documented project you can show recruiters"));
            nextFree++;
        }
        if (nextFree <= duration) {
            result.add(new RoadmapWeek(nextFree, "Interview preparation and applications", weeklyHours,
                    List.of("Mock interviews on your strongest skills",
                            "Revise DSA and core concepts",
                            "Update resume and LinkedIn, then apply to 10 roles"),
                    List.of("Pramp (free mock interviews)", "Glassdoor interview questions"),
                    "Resume updated and first applications sent"));
        }

        String summary;
        if (input.missingSkills().isEmpty()) {
            summary = "You already cover every skill we track for " + input.targetRole()
                    + ". Spend the time on a strong portfolio project and interview practice.";
        } else {
            summary = "Plan for " + input.targetRole() + ": " + scheduledSkills + " of "
                    + input.missingSkills().size() + " missing skills fit into " + duration + " weeks at "
                    + weeklyHours + " hours per week.";
        }
        return new Roadmap(summary, result, deferred);
    }

    private RoadmapWeek toWeek(int number, List<Task> tasks) {
        Set<String> focus = new LinkedHashSet<>();
        List<String> topics = new ArrayList<>();
        Set<String> resources = new LinkedHashSet<>();
        List<String> milestones = new ArrayList<>();
        int hours = 0;

        for (Task t : tasks) {
            SkillInfo info = catalog.infoFor(t.skill());
            focus.add(t.skill());
            hours += t.hours();

            List<String> all = info.topics();
            int n = all.size();
            int from = (int) Math.floor(t.fromFrac() * n);
            int to = (int) Math.ceil(t.toFrac() * n);
            if (to <= from) {
                to = Math.min(n, from + 1);
            }
            for (String topic : all.subList(Math.min(from, n - 1), Math.min(to, n))) {
                topics.add(t.skill() + ": " + topic);
            }
            info.resources().stream().limit(2).forEach(resources::add);

            milestones.add(t.toFrac() >= 0.999
                    ? "Finish " + t.skill() + " and complete a small hands-on exercise"
                    : "Make solid progress on " + t.skill());
        }
        return new RoadmapWeek(number, String.join(" + ", focus), hours, topics,
                new ArrayList<>(resources), String.join("; ", milestones));
    }
}
