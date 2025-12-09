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
@RequestMapping("/api/exams")
public class ExamsController {

    private final AssessmentService assessmentService;

    public ExamsController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

        private AssessmentDTO toDto(Assessment a) {
        AssessmentDTO dto = new AssessmentDTO();
        dto.setAssessmentId(a.getAssessmentId());
        dto.setType(a.getType());
        dto.setTitle(a.getTitle());

        if (a.getModule() != null) {
            dto.setModuleCode(a.getModule().getModuleCode());
        }

        if (a.getSetter() != null) {
            dto.setSetterId(a.getSetter().getUserId());
        }

        if (a.getChecker() != null) {
            dto.setSetterId(a.getChecker().getUserId());

        
        }

        if (a.getCurrentState() != null) {
            dto.setCurrentStateId(a.getCurrentState().getStateId());
        }

        dto.setTeamMarked(a.isTeamMarked());
        dto.setAutograded(a.isAutograded());
        dto.setDate(a.getDate());


        return dto;
    }    


    private boolean isExam(Assessment a) {
        return "EXAM".equalsIgnoreCase(a.getType());
    }

    @GetMapping
    public ResponseEntity<List<AssessmentDTO>> getAllExams() {
        List<AssessmentDTO> exams = assessmentService.getAllAssessments().stream()
                .filter(this::isExam)
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(exams);
    }

    @GetMapping("/module/{moduleCode}")
    public ResponseEntity<List<AssessmentDTO>> getExamsByModule(@PathVariable String moduleCode) {
        List<AssessmentDTO> exams = assessmentService.getAssessmentsByModuleCode(moduleCode).stream()
                .filter(this::isExam)
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(exams);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssessmentDTO> getExamById(@PathVariable Long id) {
        Assessment assessment = assessmentService.getAssessmentById(id);

        if (!isExam(assessment)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        return ResponseEntity.ok(toDto(assessment));
    }

    @PostMapping
    public ResponseEntity<AssessmentDTO> createExam(@RequestBody AssessmentDTO assessmentDTO) {
        assessmentDTO.setType("EXAM"); // force exam type
        Assessment created = assessmentService.createAssessment(assessmentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssessmentDTO> updateExam(@PathVariable Long id,
                                                    @RequestBody AssessmentDTO assessmentDTO) {

        Assessment existing = assessmentService.getAssessmentById(id);

        if (!isExam(existing)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        assessmentDTO.setType("EXAM"); // keep type locked as exam
        Assessment updated = assessmentService.updateAssessment(id, assessmentDTO);

        return ResponseEntity.ok(toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExam(@PathVariable Long id) {
        Assessment existing = assessmentService.getAssessmentById(id);

        if (!isExam(existing)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        assessmentService.deleteAssessment(id);
        return ResponseEntity.noContent().build();
    }
}
