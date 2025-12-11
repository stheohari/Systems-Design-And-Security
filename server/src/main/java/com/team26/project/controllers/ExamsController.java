package com.team26.project.controllers;

import com.team26.project.domain.Assessment;
import com.team26.project.dto.AssessmentDTO;
import com.team26.project.service.AssessmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@CrossOrigin("http://localhost:8080")
@RequestMapping("/api/exams")
public class ExamsController {

    private final AssessmentService assessmentService;

    public ExamsController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

        private AssessmentDTO toDto(Assessment assessment) {
        AssessmentDTO dto = new AssessmentDTO();
        dto.setAssessmentId(assessment.getAssessmentId());
        dto.setType(assessment.getType());
        dto.setTitle(assessment.getTitle());

        if (assessment.getModule() != null) {
            dto.setModuleCode(assessment.getModule().getCode());
        }

        if (assessment.getSetter() != null) {
            dto.setSetterId(assessment.getSetter().getId());
        }

        if (assessment.getChecker() != null) {
            dto.setSetterId(assessment.getChecker().getId());

        
        }

        if (assessment.getCurrentState() != null) {
            dto.setCurrentStateId(assessment.getCurrentState().getStateId());
        }

        dto.setTeamMarked(assessment.isTeamMarked());
        dto.setAutograded(assessment.isAutograded());
        dto.setDate(assessment.getDate());


        return dto;
    }    


    private boolean isExam(Assessment a) {
        return "EXAM".equalsIgnoreCase(a.getType());
    }
    @PreAuthorize("hasRole('ROLE_MODULE_LEADER') or hasRole('ROLE_EXAMS_OFFICER')")
    //to do
    @GetMapping
    public ResponseEntity<List<AssessmentDTO>> getAllExams() {
        List<AssessmentDTO> exams = assessmentService.getAllAssessments().stream()
                .filter(this::isExam)
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(exams);
    }
    @PreAuthorize("hasRole('ROLE_MODULE_LEADER') or hasRole('ROLE_EXAMS_OFFICER')")
    //to do
    @GetMapping("/module/{moduleCode}")
    public ResponseEntity<List<AssessmentDTO>> getExamsByModule(@PathVariable String moduleCode) {
        List<AssessmentDTO> exams = assessmentService.getAssessmentsByModuleCode(moduleCode).stream()
                .filter(this::isExam)
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(exams);
    }
    @PreAuthorize("hasRole('ROLE_MODULE_LEADER') or hasRole('ROLE_EXAMS_OFFICER')")
    //to do
    @GetMapping("/{id}")
    public ResponseEntity<AssessmentDTO> getExamById(@PathVariable Long id) {
        Assessment assessment = assessmentService.getAssessmentById(id);

        if (!isExam(assessment)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        return ResponseEntity.ok(toDto(assessment));
    }
    @PreAuthorize("hasRole('ROLE_MODULE_LEADER') or hasRole('ROLE_EXAMS_OFFICER')")
   //to do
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
    @PreAuthorize("hasRole('ROLE_MODULE_LEADER') or hasRole('ROLE_EXAMS_OFFICER')")
    //to do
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
