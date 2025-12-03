package com.team26.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.AssessmentState;

public interface AssessmentStateRepository extends JpaRepository<AssessmentState, Long> {

    List<AssessmentState> findByAssessmentOrderByTimestampDesc(Assessment assessment);
    List<AssessmentState> findByAssessmentOrderByTimestampAsc(Assessment assessment);
    
}
