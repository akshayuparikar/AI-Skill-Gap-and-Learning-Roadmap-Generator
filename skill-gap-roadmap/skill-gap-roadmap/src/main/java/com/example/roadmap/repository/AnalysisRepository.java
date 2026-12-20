package com.example.roadmap.repository;

import com.example.roadmap.entity.AnalysisRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisRepository extends JpaRepository<AnalysisRecord, Long> {
    List<AnalysisRecord> findTop20ByOrderByCreatedAtDesc();
}
