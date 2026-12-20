package com.example.roadmap.web;

import com.example.roadmap.dto.AnalysisRequest;
import com.example.roadmap.dto.AnalysisResponse;
import com.example.roadmap.dto.AnalysisSummary;
import com.example.roadmap.service.AnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analyses")
@Tag(name = "Skill gap analysis")
public class AnalysisController {

    private final AnalysisService service;

    public AnalysisController(AnalysisService service) {
        this.service = service;
    }

    @Operation(summary = "Analyse skill gaps for a target role and generate a learning roadmap")
    @PostMapping
    public ResponseEntity<AnalysisResponse> create(@Valid @RequestBody AnalysisRequest request) {
        AnalysisResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/analyses/" + response.id())).body(response);
    }

    @Operation(summary = "Fetch a saved analysis and its roadmap")
    @GetMapping("/{id}")
    public AnalysisResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @Operation(summary = "List the 20 most recent analyses")
    @GetMapping
    public List<AnalysisSummary> recent() {
        return service.recent();
    }
}
