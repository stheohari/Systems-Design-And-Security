package com.team26.project.controllers;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Module;
import com.team26.project.domain.User;
import com.team26.project.dto.ModuleCreationRequestDTO;
import com.team26.project.service.AssessmentService;
import com.team26.project.service.ModuleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
public class ModuleController {

    private final ModuleService moduleService;
    private final AssessmentService assessmentService;

    public ModuleController(ModuleService moduleService,
                           AssessmentService assessmentService) {
        this.moduleService = moduleService;
        this.assessmentService = assessmentService;
    }

    @GetMapping
    public ResponseEntity<List<Module>> getAllModules() {
        return ResponseEntity.ok(moduleService.getModules());
    }

    @GetMapping("/{code}")
    public ResponseEntity<Module> getModuleByCode(@PathVariable String code) {
        return ResponseEntity.ok(moduleService.getModule(code));
    }

    @PostMapping
    public ResponseEntity<Module> createModule(@RequestBody ModuleCreationRequestDTO module) {
        return ResponseEntity.ok(moduleService.createModule(module));
    }

    @PutMapping("/{code}")
    public ResponseEntity<Module> updateModule(@PathVariable String code, ModuleCreationRequestDTO module) {
        module.setModuleCode(code);
        return ResponseEntity.ok(moduleService.updateModule(module));
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteModule(@PathVariable String code) {
        moduleService.deleteModule(code);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{code}/assessments")
    public ResponseEntity<List<Assessment>> getAssessmentsForModule(@PathVariable String code) {
        return ResponseEntity.ok(assessmentService.getAssessmentsByModuleCode(code));
    }

    @GetMapping("/{code}/staff")
    public ResponseEntity<List<User>> getStaffForModule(@PathVariable String code) {
        return ResponseEntity.ok(moduleService.getStaff(code));
    }
}
