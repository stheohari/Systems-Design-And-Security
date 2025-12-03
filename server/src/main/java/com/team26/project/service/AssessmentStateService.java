package com.team26.project.service;

import java.util.List;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.AssessmentState;
import com.team26.project.repository.AssessmentRepository;
import com.team26.project.repository.AssessmentStateRepository;

public class AssessmentStateService {
    
    private final AssessmentStateRepository stateRepository;
    private final AssessmentRepository assessmentRepository;

    public AssessmentStateService(AssessmentStateRepository stateRepository,
                                  AssessmentRepository assessmentRepository) {
        this.stateRepository = stateRepository;
        this.assessmentRepository = assessmentRepository;
    }

    /**
     * Get full state history for an assessment.
     */
    public List<AssessmentState> getHistoryForAssessment(Long assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with id: " + assessmentId));

        return stateRepository.findByAssessmentOrderByTimestampAsc(assessment);
    }

    /**
     * Get latest current state based on history.
     */
    public AssessmentState getLatestStateFromHistory(Long assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with id: " + assessmentId));

        return stateRepository.findByAssessmentOrderByTimestampDesc(assessment)
                .stream()
                .findFirst()
                .orElse(null);
    }
    
}
