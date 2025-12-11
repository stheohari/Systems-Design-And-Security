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
 * Service class responsible for managing {@link Assessment} entities.
 * <p>
 * This service provides core operations for:
 * - Creating assessments with required validation
 * - Retrieving assessments individually or by module
 * - Updating assessment attributes, including setter and checker
 * - Deleting existing assessments
 * <p>
 * This service does not implement workflow progression; that functionality is
 * handled separately within {@link AssessmentStateService}. All operations here 
 * relate strictly to the assessment's metadata and structural information.
 */
@Service
@Transactional
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;

    /**
     * Constructs a new {@code AssessmentService} with the required dependencies.
     *
     * @param assessmentRepository repository for managing assessment persistence
     * @param moduleRepository repository for retrieving modules
     * @param userRepository repository for retrieving users
     */
    public AssessmentService(AssessmentRepository assessmentRepository,
                             ModuleRepository moduleRepository,
                             UserRepository userRepository) {
        this.assessmentRepository = assessmentRepository;
        this.moduleRepository = moduleRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retrieves all assessments in the system.
     *
     * @return list of all {@link Assessment} entities
     */
    public List<Assessment> getAllAssessments() {
        return assessmentRepository.findAll();
    }

    /**
     * Retrieves all assessments associated with a specific module.
     *
     * @param moduleCode the module code to filter assessments by
     * @return list of assessments belonging to the module
     * @throws IllegalArgumentException if the module does not exist
     */
    public List<Assessment> getAssessmentsByModuleCode(String moduleCode) {
        Module module = moduleRepository.findById(moduleCode)
                .orElseThrow(() ->
                        new IllegalArgumentException("Module not found with code: " + moduleCode));

        return assessmentRepository.findByModule(module);
    }

    /**
     * Retrieves a single assessment by its ID.
     *
     * @param id the assessment identifier
     * @return the matching {@link Assessment} entity
     * @throws IllegalArgumentException if the assessment does not exist
     */
    public Assessment getAssessmentById(Long id) {
        return assessmentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Assessment not found with id: " + id));
    }

    /**
     * Creates a new assessment using values provided via an {@link AssessmentDTO}.
     *
     * @param dto data transfer object containing assessment details
     * @return the created {@link Assessment}
     * @throws IllegalArgumentException if referenced module, setter, or checker do not exist
     */
    public Assessment createAssessment(AssessmentDTO dto) {

        Module module = moduleRepository.findById(dto.getModuleCode())
                .orElseThrow(() ->
                        new IllegalArgumentException("Module not found with code: " + dto.getModuleCode()));

        Assessment assessment = new Assessment();
        assessment.setModule(module);
        assessment.setType(dto.getType());
        assessment.setTitle(dto.getTitle());
        assessment.setTeamMarked(dto.isTeamMarked());
        assessment.setAutograded(dto.isAutograded());
        assessment.setDate(dto.getDate());

        if (dto.getSetterId() != null) {
            User setter = userRepository.findById(dto.getSetterId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Setter not found with id: " + dto.getSetterId()));
            assessment.setSetter(setter);
        }
        if (dto.getCheckerId() != null) {
            User checker = userRepository.findById(dto.getCheckerId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Checker not found with id: " + dto.getCheckerId()));
            assessment.setChecker(checker);
        }
        return assessmentRepository.save(assessment);
    }

    /**
     * Updates an existing assessment with new details.
     *
     * @param id the ID of the assessment to update
     * @param dto the updated values
     * @return the updated {@link Assessment}
     * @throws IllegalArgumentException if the assessment or referenced users/modules do not exist
     */
    public Assessment updateAssessment(Long id, AssessmentDTO dto) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Assessment not found with id: " + id));
        if (dto.getModuleCode() != null) {
            Module module = moduleRepository.findById(dto.getModuleCode())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Module not found with code: " + dto.getModuleCode()));
            assessment.setModule(module);
        }
        if (dto.getType() != null) {
            assessment.setType(dto.getType());
        }
        if (dto.getTitle() != null) {
            assessment.setTitle(dto.getTitle());
        }

        assessment.setTeamMarked(dto.isTeamMarked());
        assessment.setAutograded(dto.isAutograded());
        assessment.setDate(dto.getDate());

        if (dto.getSetterId() != null) {
            User setter = userRepository.findById(dto.getSetterId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Setter not found with id: " + dto.getSetterId()));
            assessment.setSetter(setter);
        }

        if (dto.getCheckerId() != null) {
            User checker = userRepository.findById(dto.getCheckerId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Checker not found with id: " + dto.getCheckerId()));
            assessment.setChecker(checker);
        }

        return assessmentRepository.save(assessment);
    }

    /**
     * Deletes an assessment by its ID.
     *
     * @param id identifier of the assessment to delete
     * @throws IllegalArgumentException if the assessment does not exist
     */
    public void deleteAssessment(Long id) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Assessment not found with id: " + id));
        assessmentRepository.delete(assessment);
    }
}
