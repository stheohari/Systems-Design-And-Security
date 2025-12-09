package com.team26.project.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.team26.project.domain.Assessment;
import com.team26.project.dto.AssessmentDTO;
import com.team26.project.service.AssessmentService;

@RestController
@RequestMapping("/api/tests")
public class TestsController {

    private final AssessmentService assessmentService;

    public TestsController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    // ----------------------- Helpers -----------------------

    private AssessmentDTO toDto(Assessment a) {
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

    private boolean isTest(Assessment a) {
        return "TEST".equalsIgnoreCase(a.getType());
    }

    @GetMapping
    public ResponseEntity<List<AssessmentDTO>> getAllTests() {
        List<AssessmentDTO> tests = assessmentService.getAllAssessments().stream()
                .filter(this::isTest)
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(tests);
    }

    @GetMapping("/module/{moduleCode}")
    public ResponseEntity<List<AssessmentDTO>> getTestsByModule(@PathVariable String moduleCode) {
        List<AssessmentDTO> tests = assessmentService.getAssessmentsByModuleCode(moduleCode).stream()
                .filter(this::isTest)
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(tests);
    }
    @GetMapping("/{id}")
    public ResponseEntity<AssessmentDTO> getTestById(@PathVariable Long id) {
        Assessment assessment = assessmentService.getAssessmentById(id);

        if (!isTest(assessment)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        return ResponseEntity.ok(toDto(assessment));
    }

    @PostMapping
    public ResponseEntity<AssessmentDTO> createTest(@RequestBody AssessmentDTO assessmentDTO) {
        assessmentDTO.setType("TEST"); // force type to TEST
        Assessment created = assessmentService.createAssessment(assessmentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(created));
    }
    @PutMapping("/{id}")
    public ResponseEntity<AssessmentDTO> updateTest(@PathVariable Long id,
                                                    @RequestBody AssessmentDTO assessmentDTO) {

        Assessment existing = assessmentService.getAssessmentById(id);
        if (!isTest(existing)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        assessmentDTO.setType("TEST"); // keep as TEST
        Assessment updated = assessmentService.updateAssessment(id, assessmentDTO);

        return ResponseEntity.ok(toDto(updated));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTest(@PathVariable Long id) {
        Assessment existing = assessmentService.getAssessmentById(id);
        if (!isTest(existing)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        assessmentService.deleteAssessment(id);
        return ResponseEntity.noContent().build();
    }
}
