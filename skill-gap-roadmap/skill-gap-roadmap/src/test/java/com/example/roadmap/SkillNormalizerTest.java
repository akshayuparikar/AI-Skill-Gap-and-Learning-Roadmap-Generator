package com.example.roadmap;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.roadmap.service.SkillNormalizer;
import java.util.List;
import org.junit.jupiter.api.Test;

class SkillNormalizerTest {

    private final SkillNormalizer normalizer = new SkillNormalizer();

    @Test
    void mapsAliasesToCanonicalNames() {
        assertThat(normalizer.normalize("springboot")).isEqualTo("Spring Boot");
        assertThat(normalizer.normalize("  Spring-Boot ")).isEqualTo("Spring Boot");
        assertThat(normalizer.normalize("JS")).isEqualTo("JavaScript");
        assertThat(normalizer.normalize("PostgreSQL")).isEqualTo("SQL");
        assertThat(normalizer.normalize("K8s")).isEqualTo("Kubernetes");
    }

    @Test
    void keepsUnknownSkillsAsTyped() {
        assertThat(normalizer.normalize("Rust")).isEqualTo("Rust");
    }

    @Test
    void removesDuplicatesAndBlanks() {
        assertThat(normalizer.normalizeAll(List.of("java", "Core Java", "  ", "JAVA")))
                .containsExactly("Java");
    }
}
