package com.team26.project.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.AssessmentState;
import com.team26.project.domain.User;
import com.team26.project.enums.CourseworkState;
import com.team26.project.enums.ExamState;
import com.team26.project.enums.TestState;
import com.team26.project.enums.UserRoles;
import com.team26.project.repository.AssessmentRepository;
import com.team26.project.repository.AssessmentStateRepository;

import jakarta.transaction.Transactional;

/**
 * Service class responsible for managing the progression and history
 * of {@link AssessmentState} records.
 * <p>
 * This service provides logic for:
 * - Retrieving full state history for an assessment
 * - Identifying the latest state in the workflow
 * - Progressing an assessment to its next state based on assessment type
 * - Enforcing role-based permissions for progressing workflows
 * <p>
 * State transitions are driven by enums:
 * {@link CourseworkState}, {@link TestState}, and {@link ExamState},
 * ensuring each assessment type follows the appropriate workflow.
 */
@Service
@Transactional
public class AssessmentStateService {

    private final AssessmentStateRepository stateRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserService userService;

    /**
     * Constructs a new {@code AssessmentStateService} with the required components.
     *
     * @param stateRepository repository for managing assessment state records
     * @param assessmentRepository repository for retrieving assessments
     * @param userService service for retrieving user information and roles
     */
    public AssessmentStateService(AssessmentStateRepository stateRepository,
                                  AssessmentRepository assessmentRepository,
                                  UserService userService) {
        this.stateRepository = stateRepository;
        this.assessmentRepository = assessmentRepository;
        this.userService = userService;
    }

    /**
     * Retrieves the full ordered history of states for a specific assessment.
     *
     * @param assessmentId ID of the assessment
     * @return list of {@link AssessmentState} records, ordered from earliest to latest
     * @throws ResponseStatusException if the assessment does not exist
     */
    public List<AssessmentState> getHistoryForAssessment(Long assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found"));
        return stateRepository.findByAssessmentOrderByTimestampAsc(assessment);
    }

    /**
     * Retrieves the most recent state in an assessment's workflow.
     *
     * @param assessmentId ID of the assessment
     * @return latest {@link AssessmentState}, or null if no history exists
     * @throws ResponseStatusException if the assessment does not exist
     */
    public AssessmentState getLatestStateFromHistory(Long assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found"));
        return stateRepository.findByAssessmentOrderByTimestampDesc(assessment)
                .stream()
                .findFirst()
                .orElse(null);
    }

    /**
     * Progresses an assessment to its next workflow state.
     *
     * @param assessmentId ID of the assessment being progressed
     * @param userId ID of the user performing the progression
     * @return the newly created {@link AssessmentState}
     * @throws ResponseStatusException if validation fails or assessment does not exist
     */
    public AssessmentState progressAssessment(Long assessmentId, Long userId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found"));

        User user = userService.getUser(userId);

        AssessmentState latestState = getLatestStateFromHistory(assessmentId);
        String currentStateName = (latestState != null)
                ? latestState.getState()
                : "CREATED";

        if (!canUserProgress(user, assessment, currentStateName)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User cannot progress this assessment"
            );
        }
        // Determine next state based on assessment type
        String nextStateName = getNextState(assessment.getType(), currentStateName);
        if (nextStateName.equals(currentStateName)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assessment is already at final state"
            );
        }

        AssessmentState newState = new AssessmentState();
        newState.setAssessment(assessment);
        newState.setProgressingByUser(user);
        newState.setState(nextStateName);
        newState.setTimestamp(LocalDateTime.now());

        AssessmentState savedState = stateRepository.save(newState);
        assessment.setCurrentState(savedState);
        assessmentRepository.save(assessment);

        return savedState;
    }

    /**
     * Determines whether a user is permitted to progress an assessment
     * based on their role and the current workflow state.
     *
     * @param user the user attempting the progression
     * @param assessment the assessment being progressed
     * @param currentState current workflow state
     * @return true if the user is allowed to progress; false otherwise
     */
    private boolean canUserProgress(User user, Assessment assessment, String currentState) {
        UserRoles role = user.getRole();

        if (role == UserRoles.TEACHING_SUPPORT || role == UserRoles.EXAMS_OFFICER) {
            return true;
        }
        if (currentState.equals("CREATED")) {
            return assessment.getSetter() != null &&
                   assessment.getSetter().getUserId().equals(user.getUserId());
        }
        if (currentState.equals("CHECKING") || currentState.equals("CHECKER_REVIEW")) {
            return assessment.getChecker() != null &&
                   assessment.getChecker().getUserId().equals(user.getUserId());
        }
        if (currentState.equals("STANDARDISATION") || currentState.equals("MARKING")) {
            return role == UserRoles.ACADEMIC_STAFF;
        }
        if (currentState.equals("MODERATION")) {
            return role == UserRoles.ACADEMIC_STAFF || role == UserRoles.EXTERNAL_EXAMINER;
        }
        //
        return role == UserRoles.ACADEMIC_STAFF;
    }

    /**
     * Determines the next workflow state for an assessment based on
     * the assessment type (CW, TEST, EXAM).
     *
     * @param type the assessment type
     * @param currentState current workflow state name
     * @return the next state's name
     */
    private String getNextState(String type, String currentState) {
        if (type.equals("CW")) {
            CourseworkState current = CourseworkState.valueOf(currentState);
            return current.getNextState().name();
        }
        if (type.equals("TEST")) {
            TestState current = TestState.valueOf(currentState);
            return current.getNextState().name();
        }
        if (type.equals("EXAM")) {
            ExamState current = ExamState.valueOf(currentState);
            return current.getNextState().name();
        }
        return currentState;
    }
}
