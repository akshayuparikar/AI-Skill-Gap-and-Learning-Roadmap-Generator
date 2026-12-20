package com.example.roadmap.service;

import com.example.roadmap.dto.AnalysisRequest;
import com.example.roadmap.dto.AnalysisResponse;
import com.example.roadmap.dto.AnalysisSummary;
import com.example.roadmap.entity.AnalysisRecord;
import com.example.roadmap.repository.AnalysisRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalysisService {

    private final SkillNormalizer normalizer;
    private final GapAnalysisService gapService;
    private final RoadmapService roadmapService;
    private final AnalysisRepository repository;
    private final ObjectMapper objectMapper;

    public AnalysisService(SkillNormalizer normalizer, GapAnalysisService gapService,
                           RoadmapService roadmapService, AnalysisRepository repository,
                           ObjectMapper objectMapper) {
        this.normalizer = normalizer;
        this.gapService = gapService;
        this.roadmapService = roadmapService;
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AnalysisResponse create(AnalysisRequest request) {
        Set<String> skills = normalizer.normalizeAll(request.skills());
        GapResult gap = gapService.analyze(request.targetRole(), skills);

        RoadmapInput input = new RoadmapInput(request.candidateName().trim(), gap.role(),
                List.copyOf(skills), gap.missingSkills(), request.weeklyHours(), request.durationWeeks());
        RoadmapService.Result plan = roadmapService.create(input);

        AnalysisRecord record = repository.save(new AnalysisRecord(
                request.candidateName().trim(), gap.role(), gap.readinessScore(), plan.generatedBy()));

        AnalysisResponse response = new AnalysisResponse(record.getId(), record.getCandidateName(),
                record.getTargetRole(), gap.readinessScore(), gap.matchedSkills(), gap.missingSkills(),
                plan.roadmap(), plan.generatedBy(), record.getCreatedAt());
        record.setResultJson(toJson(response));
        return response;
    }

    @Transactional(readOnly = true)
    public AnalysisResponse get(Long id) {
        AnalysisRecord record = repository.findById(id).orElseThrow(() -> new AnalysisNotFoundException(id));
        try {
            return objectMapper.readValue(record.getResultJson(), AnalysisResponse.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Stored analysis is corrupted", e);
        }
    }

    @Transactional(readOnly = true)
    public List<AnalysisSummary> recent() {
        return repository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(r -> new AnalysisSummary(r.getId(), r.getCandidateName(), r.getTargetRole(),
                        r.getReadinessScore(), r.getGeneratedBy(), r.getCreatedAt()))
                .toList();
    }

    private String toJson(AnalysisResponse response) {
        try {
            return objectMapper.writeValueAsString(response);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize analysis", e);
        }
    }
}
