package com.team26.project.controllers;

import com.team26.project.domain.AssessmentState;
import com.team26.project.service.AssessmentStateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin("http://localhost:8080")
@RequestMapping("/api/assessments")
public class AssessmentStateController {

    private final AssessmentStateService assessmentStateService;

    public AssessmentStateController(AssessmentStateService assessmentStateService) {
        this.assessmentStateService = assessmentStateService;
    }

    @GetMapping("/{id}/state")
    public ResponseEntity<AssessmentState> getCurrentState(@PathVariable Long id) {
        AssessmentState state = assessmentStateService.getLatestStateFromHistory(id);
        return ResponseEntity.ok(state);
    }

    @PostMapping("/{id}/progress")
    public ResponseEntity<AssessmentState> progressState(@PathVariable Long id,
                                                         @RequestBody Map<String, Long> request) {
        Long userId = request.get("userId");
        AssessmentState newState = assessmentStateService.progressAssessment(id, userId);
        return ResponseEntity.ok(newState);
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<AssessmentState>> getStateHistory(@PathVariable Long id) {
        List<AssessmentState> history = assessmentStateService.getHistoryForAssessment(id);
        return ResponseEntity.ok(history);
    }
}
