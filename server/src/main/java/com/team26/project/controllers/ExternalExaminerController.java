package com.team26.project.controllers;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Feedback;
import com.team26.project.domain.User;
import com.team26.project.dto.AssessmentDTO;
import com.team26.project.dto.FeedbackDTO;
import com.team26.project.repository.UserRepository;
import com.team26.project.service.AssessmentService;
import com.team26.project.service.FeedbackService;
import com.team26.project.service.UserRoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;


 
@RestController
@CrossOrigin("http://localhost:8080")
@RequestMapping("/api/external-examiner")

public class ExternalExaminerController {

    private final AssessmentService assessmentService;
    private final FeedbackService feedbackService;
    private final UserRepository userRepository;
    private final UserRoleService userRoleService;

    public ExternalExaminerController(AssessmentService assessmentService,
                                      FeedbackService feedbackService,
                                      UserRepository userRepository, UserRoleService userRoleService) {
        this.assessmentService = assessmentService;
        this.feedbackService = feedbackService;
        this.userRepository = userRepository;
        this.userRoleService = userRoleService;
    }



    private AssessmentDTO toAssessmentDto(Assessment assessment) {
        AssessmentDTO dto = new AssessmentDTO();

        dto.setAssessmentId(assessment.getAssessmentId());
        dto.setType(assessment.getType());
        dto.setTitle(assessment.getTitle());
        dto.setDate(assessment.getDate());
        dto.setTeamMarked(assessment.isTeamMarked());
        dto.setAutograded(assessment.isAutograded());

        if (assessment.getModule() != null) {
            dto.setModuleCode(assessment.getModule().getCode());
        }

        if (assessment.getSetter() != null) {
            dto.setSetterId(assessment.getSetter().getId());
        }

        if (assessment.getChecker() != null) {
            dto.setCheckerId(assessment.getChecker().getId());
        }

        if (assessment.getCurrentState() != null) {
            dto.setCurrentStateId(assessment.getCurrentState().getStateId());
        }

        return dto;
    }
    
    private FeedbackDTO toFeedbackDto(Feedback f) {
        FeedbackDTO dto = new FeedbackDTO();
        dto.setFeedbackId(f.getFeedbackId());
        dto.setContent(f.getContent());
        dto.setTimestamp(f.getTimestamp());
        dto.setFeedbackType(f.getFeedbackType());

        if (f.getAssessment() != null) {
            dto.setAssessmentId(f.getAssessment().getAssessmentId());
        }
        if (f.getUser() != null) {
            dto.setUserId(f.getUser().getId());
        }

        return dto;
    }

    private boolean isExam(Assessment a) {
        return "EXAM".equalsIgnoreCase(a.getType());
    }

    private User getExternalExaminerOrThrow(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "User Not Found"));

        if (!userRoleService.isExternalExaminer(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return user;
    }

    private Assessment getExamOrThrow(Long examId) {
        Assessment exam = assessmentService.getAssessmentById(examId);
        if (!isExam(exam)) {
            throw new IllegalStateException("Assessment with id " + examId + " is not an exam");
        }
        return exam;
    }


    @GetMapping("/{userId}/exams")
    public ResponseEntity<List<AssessmentDTO>> getExamsForExternalExaminer(@PathVariable Long userId) {
        getExternalExaminerOrThrow(userId);

        List<AssessmentDTO> exams = assessmentService.getAllAssessments().stream()
                .filter(this::isExam)
                .map(this::toAssessmentDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(exams);
    }
    @PostMapping("/{userId}/exams/{examId}/feedback")
    public ResponseEntity<FeedbackDTO> submitFeedback(
            @PathVariable Long userId,
            @PathVariable Long examId,
            @RequestBody FeedbackDTO request) {

        // ensure user is external examiner
        getExternalExaminerOrThrow(userId);

        // ensure assessment is an exam
        getExamOrThrow(examId);

    
        Feedback saved = feedbackService.createFeedback(
                examId,
                userId,
                request.getContent(),
                "EXTERNAL_EXAMINER_FEEDBACK"
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(toFeedbackDto(saved));
    }

    @GetMapping("/{userId}/exams/{examId}/feedback")
    public ResponseEntity<List<FeedbackDTO>> getFeedbackForExam(
            @PathVariable Long userId,
            @PathVariable Long examId) {

        // validate user & role
        getExternalExaminerOrThrow(userId);

        // ensure assessment is an exam
        getExamOrThrow(examId);

        List<FeedbackDTO> feedbackDtos = feedbackService.getFeedbackForAssessment(examId)
                .stream()
                .map(this::toFeedbackDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(feedbackDtos);
    }
}
