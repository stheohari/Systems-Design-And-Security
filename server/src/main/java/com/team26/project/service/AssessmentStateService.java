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

@Service
@Transactional
public class AssessmentStateService {

    private final AssessmentStateRepository stateRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserService userService;

    public AssessmentStateService(AssessmentStateRepository stateRepository,
                                  AssessmentRepository assessmentRepository,
                                  UserService userService) {
        this.stateRepository = stateRepository;
        this.assessmentRepository = assessmentRepository;
        this.userService = userService;
    }

    public List<AssessmentState> getHistoryForAssessment(Long assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found"));
        return stateRepository.findByAssessmentOrderByTimestampAsc(assessment);
    }

    public AssessmentState getLatestStateFromHistory(Long assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found"));
        return stateRepository.findByAssessmentOrderByTimestampDesc(assessment)
                .stream()
                .findFirst()
                .orElse(null);
    }

    public AssessmentState progressAssessment(Long assessmentId, Long userId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found"));

        User user = userService.getUser(userId);

        AssessmentState latestState = getLatestStateFromHistory(assessmentId);
        String currentStateName = latestState != null ? latestState.getState() : "CREATED";

        if (!canUserProgress(user, assessment, currentStateName)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User cannot progress this assessment");
        }

        String nextStateName = getNextState(assessment.getType(), currentStateName);

        if (nextStateName.equals(currentStateName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assessment is already at final state");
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
            return role == UserRoles.ACADEMIC_STUFF;
        }

        if (currentState.equals("MODERATION")) {
            return role == UserRoles.ACADEMIC_STUFF || role == UserRoles.EXTERNAL_EXAMINER;
        }

        return role == UserRoles.ACADEMIC_STUFF;
    }

    private String getNextState(String type, String currentState) {
        if (type.equals("CW")) {
            CourseworkState current = CourseworkState.valueOf(currentState);
            return current.getNextState().name();
        } else if (type.equals("TEST")) {
            TestState current = TestState.valueOf(currentState);
            return current.getNextState().name();
        } else if (type.equals("EXAM")) {
            ExamState current = ExamState.valueOf(currentState);
            return current.getNextState().name();
        }
        return currentState;
    }
}
