package com.team26.project.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Module;
import com.team26.project.domain.ModuleStaff;
import com.team26.project.service.AssessmentService;
import com.team26.project.service.ModuleService;
import com.team26.project.service.ModuleStaffService;

@RestController
@RequestMapping("/api/modules")
public class ModuleController {

    private final ModuleService moduleService;
    private final AssessmentService assessmentService;
    private final ModuleStaffService moduleStaffService;

    public ModuleController(ModuleService moduleService,
                           AssessmentService assessmentService,
                           ModuleStaffService moduleStaffService) {
        this.moduleService = moduleService;
        this.assessmentService = assessmentService;
        this.moduleStaffService = moduleStaffService;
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
    public ResponseEntity<Module> createModule(@RequestBody Module module) {
        return ResponseEntity.ok(moduleService.createModule(module));
    }

    @PutMapping("/{code}")
    public ResponseEntity<Module> updateModule(@PathVariable String code, @RequestBody Module module) {
        return ResponseEntity.ok(moduleService.updateModule(module, code));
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
    public ResponseEntity<List<ModuleStaff>> getStaffForModule(@PathVariable String code) {
        return ResponseEntity.ok(moduleStaffService.getStaffForModule(code));
    }
}
