package com.team26.project.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Module;
import com.team26.project.domain.User;
import com.team26.project.dto.AssessmentDTO;
import com.team26.project.repository.AssessmentRepository;
import com.team26.project.repository.ModuleRepository;
import com.team26.project.repository.UserRepository;

/**
 * Service for managing {@link Assessment} entities.
 * Provides basic CRUD operations: create, read, update, delete.
 */
@Service
@Transactional
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;

    public AssessmentService(AssessmentRepository assessmentRepository,
                             ModuleRepository moduleRepository,
                             UserRepository userRepository) {
        this.assessmentRepository = assessmentRepository;
        this.moduleRepository = moduleRepository;
        this.userRepository = userRepository;
    }

    /**
     * Get all assessments in the system.
     */
    public List<Assessment> getAllAssessments() {
        return assessmentRepository.findAll();
    }

    /**
     * Get all assessments for a given module code.
     */
    public List<Assessment> getAssessmentsByModuleCode(String moduleCode) {
        Module module = moduleRepository.findById(moduleCode)
                .orElseThrow(() -> new IllegalArgumentException("Module not found with code: " + moduleCode));

        return assessmentRepository.findByModule(module);
    }

    /**
     * Get a single assessment by id.
     */
    public Assessment getAssessmentById(Long id) {
        return assessmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with id: " + id));
    }

    /**
     * Create a new assessment from a DTO.
     */
    public Assessment createAssessment(AssessmentDTO dto) {

        Module module = moduleRepository.findById(dto.getModuleCode())
                .orElseThrow(() -> new IllegalArgumentException("Module not found with code: " + dto.getModuleCode()));

        Assessment assessment = new Assessment();
        assessment.setModule(module);
        assessment.setType(dto.getType());
        assessment.setTitle(dto.getTitle());
        assessment.setTeamMarked(dto.isTeamMarked());
        assessment.setAutograded(dto.isAutograded());
        assessment.setDate(dto.getDate());

        if (dto.getSetterId() != null) {
            User setter = userRepository.findById(dto.getSetterId())
                    .orElseThrow(() -> new IllegalArgumentException("Setter not found with id: " + dto.getSetterId()));
            assessment.setSetter(setter);
        }

        if (dto.getCheckerId() != null) {
            User checker = userRepository.findById(dto.getCheckerId())
                    .orElseThrow(() -> new IllegalArgumentException("Checker not found with id: " + dto.getCheckerId()));
            assessment.setChecker(checker);
        }

        return assessmentRepository.save(assessment);
    }

    /**
     * Update an existing assessment by id using a DTO.
     */
    public Assessment updateAssessment(Long id, AssessmentDTO dto) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with id: " + id));

        // Update module if provided
        if (dto.getModuleCode() != null) {
            Module module = moduleRepository.findById(dto.getModuleCode())
                    .orElseThrow(() -> new IllegalArgumentException("Module not found with code: " + dto.getModuleCode()));
            assessment.setModule(module);
        }

        // Update type if provided
        if (dto.getType() != null) {
            assessment.setType(dto.getType());
        }

        // Update title if provided
        if (dto.getTitle() != null) {
            assessment.setTitle(dto.getTitle());
        }

        // These are primitives in DTO, so we just overwrite
        assessment.setTeamMarked(dto.isTeamMarked());
        assessment.setAutograded(dto.isAutograded());
        assessment.setDate(dto.getDate());

        // Update setter if provided
        if (dto.getSetterId() != null) {
            User setter = userRepository.findById(dto.getSetterId())
                    .orElseThrow(() -> new IllegalArgumentException("Setter not found with id: " + dto.getSetterId()));
            assessment.setSetter(setter);
        }

        // Update checker if provided
        if (dto.getCheckerId() != null) {
            User checker = userRepository.findById(dto.getCheckerId())
                    .orElseThrow(() -> new IllegalArgumentException("Checker not found with id: " + dto.getCheckerId()));
            assessment.setChecker(checker);
        }

        return assessmentRepository.save(assessment);
    }

    /**
     * Delete an assessment by id.
     */
    public void deleteAssessment(Long id) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with id: " + id));

        assessmentRepository.delete(assessment);
    }

    //gotta implement progress and reverse later

    
}
