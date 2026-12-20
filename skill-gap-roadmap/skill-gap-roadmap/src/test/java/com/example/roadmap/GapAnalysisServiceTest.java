package com.example.roadmap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.roadmap.catalog.Importance;
import com.example.roadmap.catalog.SkillCatalog;
import com.example.roadmap.dto.SkillGap;
import com.example.roadmap.service.GapAnalysisService;
import com.example.roadmap.service.GapResult;
import com.example.roadmap.service.UnknownRoleException;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GapAnalysisServiceTest {

    private final GapAnalysisService service = new GapAnalysisService(new SkillCatalog());

    @Test
    void emptySkillsGiveZeroScoreAndEverythingMissing() {
        GapResult r = service.analyze("Java Backend Developer", Set.of());
        assertThat(r.readinessScore()).isZero();
        assertThat(r.matchedSkills()).isEmpty();
        assertThat(r.missingSkills()).hasSize(14);
    }

    @Test
    void coreSkillsWeighMoreThanNiceToHave() {
        GapResult core = service.analyze("Java Backend Developer", Set.of("Java"));
        GapResult nice = service.analyze("Java Backend Developer", Set.of("AWS"));
        assertThat(core.readinessScore()).isGreaterThan(nice.readinessScore());
    }

    @Test
    void missingSkillsAreOrderedByImportance() {
        GapResult r = service.analyze("Java Backend Developer", Set.of("Java"));
        assertThat(r.missingSkills().get(0).importance()).isEqualTo(Importance.CORE);
        assertThat(r.missingSkills()).extracting(SkillGap::skill).doesNotContain("Java");
        int lastWeight = Integer.MAX_VALUE;
        for (SkillGap g : r.missingSkills()) {
            assertThat(g.importance().weight()).isLessThanOrEqualTo(lastWeight);
            lastWeight = g.importance().weight();
        }
    }

    @Test
    void roleLookupIsCaseInsensitive() {
        GapResult r = service.analyze("java backend developer", Set.of());
        assertThat(r.role()).isEqualTo("Java Backend Developer");
        assertThat(r.missingSkills()).isNotEmpty();
    }

    @Test
    void unknownRoleIsRejected() {
        assertThatThrownBy(() -> service.analyze("Astronaut", Set.of()))
                .isInstanceOf(UnknownRoleException.class);
    }
}
