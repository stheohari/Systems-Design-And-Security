package com.team26.project.controller;

import com.team26.project.domain.Module;
import com.team26.project.dto.ModuleDTO;
import com.team26.project.service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/module")
public class ModuleController {

    private final ModuleService moduleService;

    @Autowired
    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @GetMapping({"", "/"})
    public ResponseEntity<List<ModuleDTO>> getModules() {
        return ResponseEntity.status(HttpStatus.OK).body(moduleService
                .getModules()
                .stream()
                .map(Module::toDto)
                .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModuleDTO> getModule(@PathVariable int id) {
        return ResponseEntity.status(HttpStatus.OK).body(moduleService.getModule(id).toDto());
    }

    @PostMapping({"", "/"})
    public ResponseEntity<ModuleDTO> createModule(Authentication authentication, @RequestBody ModuleDTO moduleDTO) {
        ModuleDTO createdModule = moduleService.createModule(moduleDTO.toEntity(), authentication).toDto();
        return ResponseEntity.status(HttpStatus.CREATED).body(createdModule);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(Authentication authentication, @PathVariable int id) {
        moduleService.deleteModule(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ModuleDTO> updateUser(Authentication authentication,
                                                @PathVariable int id,
                                                @RequestBody ModuleDTO updatedModule) {
        return ResponseEntity.ok(moduleService.updateModule(id, updatedModule.toEntity(), authentication).toDto());
    }

    @GetMapping("/byusername")
    public ResponseEntity<List<ModuleDTO>> getModulesByUser(@RequestParam String username) {
        return ResponseEntity.status(HttpStatus.OK).body(moduleService
                .getModulesByUser(username)
                .stream()
                .map(Module::toDto)
                .toList());
    }

    @GetMapping("/paged")
    public ResponseEntity<List<ModuleDTO>> getModulesPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        Sort sortBy = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        Pageable pageable = PageRequest.of(page, size, sortBy);
        return ResponseEntity.status(HttpStatus.OK).body(moduleService
                .getModulesPaged(pageable)
                .stream()
                .map(Module::toDto)
                .toList());
    }
}
