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
@RequestMapping("/api/courseworks")
public class CourseworkController {
    private final AssessmentService assessmentService;

    public CourseworkController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    // Helpers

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

    private boolean isCoursework(Assessment a) {
       return "CW".equalsIgnoreCase(a.getType());
    }

    @GetMapping
    public ResponseEntity<List<AssessmentDTO>> getAllCourseworks() {
    List<AssessmentDTO> coursework = assessmentService.getAllAssessments().stream()
            .filter(this::isCoursework)
            .map(this::toDto)
            .collect(Collectors.toList());

        return ResponseEntity.ok(coursework);
    }



    @GetMapping("/module/{moduleCode}")
    public ResponseEntity<List<AssessmentDTO>> getCourseworksByModule(@PathVariable String moduleCode) {
        List<AssessmentDTO> coursework = assessmentService.getAssessmentsByModuleCode(moduleCode).stream()
                .filter(this::isCoursework)
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(coursework);
    }
   
    @GetMapping("/{id}")
    public ResponseEntity<AssessmentDTO> getCourseworkById(@PathVariable Long id) {
        Assessment assessment = assessmentService.getAssessmentById(id);
        if(!isCoursework(assessment)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(toDto(assessment));
    }

    @PostMapping
    public ResponseEntity<AssessmentDTO> createCoursework(@RequestBody AssessmentDTO assessmentDTO) {
        assessmentDTO.setType("CW");
        Assessment createdAssessment = assessmentService.createAssessment(assessmentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(createdAssessment));
    }
    

    @PutMapping("/{id}")
    public ResponseEntity<AssessmentDTO> updateCoursework(@PathVariable Long id, @RequestBody AssessmentDTO assessmentDTO) {
        Assessment existingAssessment = assessmentService.getAssessmentById(id);
        if(!isCoursework(existingAssessment)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        assessmentDTO.setType("CW");
        Assessment updatedAssessment = assessmentService.updateAssessment(id, assessmentDTO);
        return ResponseEntity.ok(toDto(updatedAssessment));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoursework(@PathVariable Long id) {
        Assessment existingAssessment = assessmentService.getAssessmentById(id);
        if(!isCoursework(existingAssessment)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        assessmentService.deleteAssessment(id);
        return ResponseEntity.noContent().build();
    }


    

}
