package com.team26.project.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


import com.team26.project.domain.Module;
import com.team26.project.domain.ModuleStaff;
import com.team26.project.domain.ModuleStaffKey;
import com.team26.project.domain.User;
import com.team26.project.enums.ModuleRole;
import com.team26.project.repository.ModuleRepository;
import com.team26.project.repository.ModuleStaffRepository;
import com.team26.project.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ModuleStaffService {
    
    private final ModuleStaffRepository moduleStaffRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;

    public ModuleStaffService(ModuleStaffRepository moduleStaffRepository,
                              ModuleRepository moduleRepository,
                              UserRepository userRepository) {
        this.moduleStaffRepository = moduleStaffRepository;
        this.moduleRepository = moduleRepository;
        this.userRepository = userRepository;
    }

    public List<ModuleStaff> getStaffForModule(String moduleCode) {
        return moduleStaffRepository.findByModule_ModuleCode(moduleCode);
    }

    public ModuleStaff addStaff(String moduleCode, Long userId, ModuleRole role) {

        Module module = moduleRepository.findById(moduleCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        ModuleStaffKey id = new ModuleStaffKey(userId, moduleCode);

        if (moduleStaffRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This user is already assigned to this module");
        }

        // RULE 1: Module Lead cannot be CHECKER or MODERATOR
        if ((role == ModuleRole.CHECKER || role == ModuleRole.MODERATOR) &&
            module.getModuleLead() != null &&
            module.getModuleLead().getUserId().equals(userId)) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Module Lead cannot be assigned as CHECKER or MODERATOR");
        }

        // Get existing roles for the user in this module (if any)
        List<ModuleStaff> existingRoles = moduleStaffRepository.findByModule_ModuleCode(moduleCode);

        boolean alreadyModerator = false;
        boolean alreadyTeachingRole = false; // teaching = MODULE_LEAD or SETTER

        for (ModuleStaff ms : existingRoles) {
            if (ms.getUser().getUserId().equals(userId)) {
                if (ms.getRole() == ModuleRole.MODERATOR) {
                    alreadyModerator = true;
                }
                if (ms.getRole() == ModuleRole.MODULE_LEAD || ms.getRole() == ModuleRole.SETTER) {
                    alreadyTeachingRole = true;
                }
            }
        }

        // RULE 2a: A teaching staff (MODULE_LEAD / SETTER) cannot also be MODERATOR
        if (role == ModuleRole.MODERATOR && alreadyTeachingRole) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A MODERATOR must be independent and cannot be module lead or setter");
        }

        // RULE 2b: If user is already moderator, they cannot become teaching staff
        if ((role == ModuleRole.MODULE_LEAD || role == ModuleRole.SETTER) && alreadyModerator) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A MODERATOR cannot also be module lead or setter");
        }

        // Create new staff entry
        ModuleStaff moduleStaff = new ModuleStaff();
        moduleStaff.setId(id);
        moduleStaff.setModule(module);
        moduleStaff.setUser(user);
        moduleStaff.setRole(role);

        return moduleStaffRepository.save(moduleStaff);
    }

    public void removeStaff(String moduleCode, Long userId) {
        ModuleStaffKey id = new ModuleStaffKey(userId, moduleCode);

        if (!moduleStaffRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module staff not found");
        }

        moduleStaffRepository.deleteById(id);
    }
}
