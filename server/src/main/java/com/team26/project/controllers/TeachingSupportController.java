package com.team26.project.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.AssessmentState;
import com.team26.project.domain.Module;
import com.team26.project.domain.User;
import com.team26.project.dto.AssessmentDTO;
import com.team26.project.dto.ModuleCreationRequestDTO;
import com.team26.project.dto.UserCreationRequestDTO;
import com.team26.project.dto.UserCreationResponseDTO;
import com.team26.project.service.AssessmentService;
import com.team26.project.service.AssessmentStateService;
import com.team26.project.service.ExternalExaminerService;
import com.team26.project.service.ModuleService;
import com.team26.project.service.UserService;

@RestController
@CrossOrigin("http://localhost:8080")
@RequestMapping("/api/teaching-support")
public class TeachingSupportController {

    private final UserService userService;
    private final ModuleService moduleService;
    private final AssessmentService assessmentService;
    private final AssessmentStateService assessmentStateService;
    private final com.team26.project.repository.UserRepository userRepository;
    private final ExternalExaminerService externalExaminerService;

    public TeachingSupportController(
            UserService userService,
            ModuleService moduleService,
            AssessmentService assessmentService,
            AssessmentStateService assessmentStateService,
            ExternalExaminerService externalExaminerService,
            com.team26.project.repository.UserRepository userRepository
    ) {
        this.userService = userService;
        this.moduleService = moduleService;
        this.assessmentService = assessmentService;
        this.assessmentStateService = assessmentStateService;
        this.externalExaminerService = externalExaminerService;
        this.userRepository = userRepository;
    }

    @PostMapping("/users/create")
    public ResponseEntity<UserCreationResponseDTO> createUser(@RequestBody UserCreationRequestDTO userCreationRequestDTO) {
        return ResponseEntity.ok(userService.createUser(userCreationRequestDTO));
    }
    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUser(id));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        return ResponseEntity.ok(userService.updateUser(user, id));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/modules")
    public ResponseEntity<List<Module>> getAllModules() {
        return ResponseEntity.ok(moduleService.getModules());
    }
    @GetMapping("/modules/{code}")
    public ResponseEntity<Module> getModuleByCode(@PathVariable String code) {
        return ResponseEntity.ok(moduleService.getModule(code));
    }

    @PostMapping("/modules")
    public ResponseEntity<Module> createModule(@RequestBody ModuleCreationRequestDTO module) {
        return ResponseEntity.ok(moduleService.createModule(module));
    }

    @PutMapping("/modules/{code}")
    public ResponseEntity<Module> updateModule(@PathVariable String code, @RequestBody ModuleCreationRequestDTO module) {
        module.setModuleCode(code);
        return ResponseEntity.ok(moduleService.updateModule(module));
    }

    @DeleteMapping("/modules/{code}")
    public ResponseEntity<Void> deleteModule(@PathVariable String code) {
        moduleService.deleteModule(code);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/modules/{code}/assessments")
    public ResponseEntity<List<Assessment>> getAssessmentsForModule(@PathVariable String code) {
        return ResponseEntity.ok(assessmentService.getAssessmentsByModuleCode(code));
    }

    @GetMapping("/modules/{code}/staff")
    public ResponseEntity<List<User>> getStaffForModule(@PathVariable String code) {
        return ResponseEntity.ok(moduleService.getStaff(code));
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
            dto.setCheckerId(assessment.getChecker().getId());
        }

        if (assessment.getCurrentState() != null) {
            dto.setCurrentStateId(assessment.getCurrentState().getStateId());
        }

        dto.setTeamMarked(assessment.isTeamMarked());
        dto.setAutograded(assessment.isAutograded());
        dto.setDate(assessment.getDate());

        return dto;
    }

    private boolean isType(Assessment a, String type) {
        return type.equalsIgnoreCase(a.getType());
    }



    @GetMapping("/courseworks")
    public ResponseEntity<List<AssessmentDTO>> getAllCourseworks() {
        List<AssessmentDTO> coursework = assessmentService.getAllAssessments().stream()
                .filter(a -> isType(a, "CW"))
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(coursework);
    }

    @GetMapping("/courseworks/module/{moduleCode}")
    public ResponseEntity<List<AssessmentDTO>> getCourseworksByModule(@PathVariable String moduleCode) {
        List<AssessmentDTO> coursework = assessmentService.getAssessmentsByModuleCode(moduleCode).stream()
                .filter(a -> isType(a, "CW"))
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(coursework);
    }

    @GetMapping("/courseworks/{id}")
    public ResponseEntity<AssessmentDTO> getCourseworkById(@PathVariable Long id) {
        Assessment assessment = assessmentService.getAssessmentById(id);
        if (!isType(assessment, "CW")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(toDto(assessment));
    }

    @PostMapping("/courseworks")
    public ResponseEntity<AssessmentDTO> createCoursework(@RequestBody AssessmentDTO assessmentDTO) {
        assessmentDTO.setType("CW");
        Assessment createdAssessment = assessmentService.createAssessment(assessmentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(createdAssessment));
    }

    @PutMapping("/courseworks/{id}")
    public ResponseEntity<AssessmentDTO> updateCoursework(@PathVariable Long id, @RequestBody AssessmentDTO assessmentDTO) {
        Assessment existingAssessment = assessmentService.getAssessmentById(id);
        if (!isType(existingAssessment, "CW")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        assessmentDTO.setType("CW");
        Assessment updatedAssessment = assessmentService.updateAssessment(id, assessmentDTO);
        return ResponseEntity.ok(toDto(updatedAssessment));
    }

    @DeleteMapping("/courseworks/{id}")
    public ResponseEntity<Void> deleteCoursework(@PathVariable Long id) {
        Assessment existingAssessment = assessmentService.getAssessmentById(id);
        if (!isType(existingAssessment, "CW")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        assessmentService.deleteAssessment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tests")
    public ResponseEntity<List<AssessmentDTO>> getAllTests() {
        List<AssessmentDTO> tests = assessmentService.getAllAssessments().stream()
                .filter(a -> isType(a, "TEST"))
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tests);
    }
    @GetMapping("/tests/module/{moduleCode}")
    public ResponseEntity<List<AssessmentDTO>> getTestsByModule(@PathVariable String moduleCode) {
        List<AssessmentDTO> tests = assessmentService.getAssessmentsByModuleCode(moduleCode).stream()
                .filter(a -> isType(a, "TEST"))
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/{id}")
    public ResponseEntity<AssessmentDTO> getTestById(@PathVariable Long id) {
        Assessment assessment = assessmentService.getAssessmentById(id);
        if (!isType(assessment, "TEST")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(toDto(assessment));
    }

    @PostMapping("/tests")
    public ResponseEntity<AssessmentDTO> createTest(@RequestBody AssessmentDTO assessmentDTO) {
        assessmentDTO.setType("TEST");
        Assessment createdAssessment = assessmentService.createAssessment(assessmentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(createdAssessment));
    }

    @PutMapping("/tests/{id}")
    public ResponseEntity<AssessmentDTO> updateTest(@PathVariable Long id, @RequestBody AssessmentDTO assessmentDTO) {
        Assessment existingAssessment = assessmentService.getAssessmentById(id);
        if (!isType(existingAssessment, "TEST")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        assessmentDTO.setType("TEST");
        Assessment updatedAssessment = assessmentService.updateAssessment(id, assessmentDTO);
        return ResponseEntity.ok(toDto(updatedAssessment));
    }

    @DeleteMapping("/tests/{id}")
    public ResponseEntity<Void> deleteTest(@PathVariable Long id) {
        Assessment existingAssessment = assessmentService.getAssessmentById(id);
        if (!isType(existingAssessment, "TEST")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        assessmentService.deleteAssessment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/exams")
    public ResponseEntity<List<AssessmentDTO>> getAllExams() {
        List<AssessmentDTO> exams = assessmentService.getAllAssessments().stream()
                .filter(a -> isType(a, "EXAM"))
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(exams);
    }

    @GetMapping("/exams/module/{moduleCode}")
    public ResponseEntity<List<AssessmentDTO>> getExamsByModule(@PathVariable String moduleCode) {
        List<AssessmentDTO> exams = assessmentService.getAssessmentsByModuleCode(moduleCode).stream()
                .filter(a -> isType(a, "EXAM"))
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(exams);
    }

    @GetMapping("/exams/{id}")
    public ResponseEntity<AssessmentDTO> getExamById(@PathVariable Long id) {
        Assessment assessment = assessmentService.getAssessmentById(id);
        if (!isType(assessment, "EXAM")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(toDto(assessment));
    }

    @PostMapping("/exams")
    public ResponseEntity<AssessmentDTO> createExam(@RequestBody AssessmentDTO assessmentDTO) {
        assessmentDTO.setType("EXAM");
        Assessment createdAssessment = assessmentService.createAssessment(assessmentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(createdAssessment));
    }

    @PutMapping("/exams/{id}")
    public ResponseEntity<AssessmentDTO> updateExam(@PathVariable Long id, @RequestBody AssessmentDTO assessmentDTO) {
        Assessment existingAssessment = assessmentService.getAssessmentById(id);
        if (!isType(existingAssessment, "EXAM")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        assessmentDTO.setType("EXAM");
        Assessment updatedAssessment = assessmentService.updateAssessment(id, assessmentDTO);
        return ResponseEntity.ok(toDto(updatedAssessment));
    }

    @DeleteMapping("/exams/{id}")
    public ResponseEntity<Void> deleteExam(@PathVariable Long id) {
        Assessment existingAssessment = assessmentService.getAssessmentById(id);
        if (!isType(existingAssessment, "EXAM")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        assessmentService.deleteAssessment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/assessments/{assessmentId}/history")
    public ResponseEntity<List<AssessmentState>> getAssessmentHistory(@PathVariable Long assessmentId) {
        return ResponseEntity.ok(assessmentStateService.getHistoryForAssessment(assessmentId));
    }

    @PostMapping("/assessments/{assessmentId}/progress")
    public ResponseEntity<AssessmentState> progressAssessment(
            @PathVariable Long assessmentId,
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(assessmentStateService.progressAssessment(assessmentId, userId));
    }

}
