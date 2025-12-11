package com.team26.project.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Feedback;
import com.team26.project.domain.User;
import com.team26.project.dto.AssessmentDTO;
import com.team26.project.dto.FeedbackDTO;
import com.team26.project.enums.UserRoles;
import com.team26.project.repository.UserRepository;
import com.team26.project.service.AssessmentService;
import com.team26.project.service.FeedbackService;


 
@RestController
@RequestMapping("/api/external-examiner")

public class ExternalExaminerController {

    private final AssessmentService assessmentService;
    private final FeedbackService feedbackService;
    private final UserRepository userRepository;

    public ExternalExaminerController(AssessmentService assessmentService,
                                      FeedbackService feedbackService,
                                      UserRepository userRepository) {
        this.assessmentService = assessmentService;
        this.feedbackService = feedbackService;
        this.userRepository = userRepository;
    }



    private AssessmentDTO toAssessmentDto(Assessment a) {
        AssessmentDTO dto = new AssessmentDTO();

        dto.setAssessmentId(a.getAssessmentId());
        dto.setType(a.getType());
        dto.setTitle(a.getTitle());
        dto.setDate(a.getDate());
        dto.setTeamMarked(a.isTeamMarked());
        dto.setAutograded(a.isAutograded());

        if (a.getModule() != null) {
            dto.setModuleCode(a.getModule().getModuleCode());
        }

        if (a.getSetter() != null) {
            dto.setSetterId(a.getSetter().getUserId());
        }

        if (a.getChecker() != null) {
            dto.setCheckerId(a.getChecker().getUserId());
        }

        if (a.getCurrentState() != null) {
            dto.setCurrentStateId(a.getCurrentState().getStateId());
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
            dto.setUserId(f.getUser().getUserId());
        }

        return dto;
    }

    private boolean isExam(Assessment a) {
        return "EXAM".equalsIgnoreCase(a.getType());
    }

    private User getExternalExaminerOrThrow(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found with id: " + userId));

        if (user.getRole() != UserRoles.EXTERNAL_EXAMINER) {
            throw new IllegalStateException("User is not an external examiner");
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
