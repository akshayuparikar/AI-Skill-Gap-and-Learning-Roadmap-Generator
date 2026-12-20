package com.example.roadmap.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "analysis_record")
public class AnalysisRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String candidateName;

    @Column(nullable = false)
    private String targetRole;

    private int readinessScore;

    private String generatedBy;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    /** Full AnalysisResponse serialized as JSON, so the roadmap can be shown again without recomputing. */
    @Column(columnDefinition = "TEXT")
    private String resultJson;

    protected AnalysisRecord() {
    }

    public AnalysisRecord(String candidateName, String targetRole, int readinessScore, String generatedBy) {
        this.candidateName = candidateName;
        this.targetRole = targetRole;
        this.readinessScore = readinessScore;
        this.generatedBy = generatedBy;
    }

    public Long getId() { return id; }
    public String getCandidateName() { return candidateName; }
    public String getTargetRole() { return targetRole; }
    public int getReadinessScore() { return readinessScore; }
    public String getGeneratedBy() { return generatedBy; }
    public Instant getCreatedAt() { return createdAt; }
    public String getResultJson() { return resultJson; }
    public void setResultJson(String resultJson) { this.resultJson = resultJson; }
}
