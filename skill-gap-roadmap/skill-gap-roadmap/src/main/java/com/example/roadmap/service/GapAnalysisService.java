package com.example.roadmap.service;

import com.example.roadmap.catalog.RoleRequirement;
import com.example.roadmap.catalog.SkillCatalog;
import com.example.roadmap.dto.SkillGap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

/** Deterministic part of the system: compares candidate skills with the role and scores readiness. */
@Service
public class GapAnalysisService {

    private final SkillCatalog catalog;

    public GapAnalysisService(SkillCatalog catalog) {
        this.catalog = catalog;
    }

    /** @param candidateSkills already-normalized skill names */
    public GapResult analyze(String role, Set<String> candidateSkills) {
        String canonicalRole = catalog.canonicalRole(role).orElseThrow(() -> new UnknownRoleException(role));
        List<RoleRequirement> requirements = catalog.requirementsFor(canonicalRole)
                .orElseThrow(() -> new UnknownRoleException(role));

        List<String> matched = new ArrayList<>();
        List<SkillGap> missing = new ArrayList<>();
        int earned = 0;
        int possible = 0;

        for (RoleRequirement req : requirements) {
            possible += req.importance().weight();
            if (candidateSkills.contains(req.skill())) {
                matched.add(req.skill());
                earned += req.importance().weight();
            } else {
                missing.add(new SkillGap(req.skill(), req.importance(), catalog.infoFor(req.skill()).estimatedHours()));
            }
        }

        // Most important gaps first; stable sort keeps the catalog's logical learning order within a tier.
        missing.sort(Comparator.comparingInt((SkillGap g) -> g.importance().weight()).reversed());

        int score = possible == 0 ? 0 : Math.round(earned * 100f / possible);
        return new GapResult(canonicalRole, matched, missing, score);
    }
}
