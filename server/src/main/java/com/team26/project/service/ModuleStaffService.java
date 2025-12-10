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

/**
 * Service class responsible for managing {@link ModuleStaff} assignments.
 * <p>
 * This service handles:
 * - Retrieving staff assigned to a module
 * - Adding staff to a module with full rule validation
 * - Removing staff from a module
 * <p>
 * The business rules implemented here ensure correct role assignments such as:
 * - Preventing conflicts between teaching roles and moderator roles
 * - Ensuring module leads cannot hold checking or moderation roles
 * - Avoiding duplicate staff assignments for the same module
 * <p>
 * All errors are reported with {@link ResponseStatusException} to ensure
 * meaningful HTTP responses when exposed through REST controllers.
 */
@Service
@Transactional
public class ModuleStaffService {

    private final ModuleStaffRepository moduleStaffRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;

    /**
     * Constructs a new ModuleStaffService with the required repositories.
     *
     * @param moduleStaffRepository repository for {@link ModuleStaff} entities
     * @param moduleRepository repository for {@link Module} entities
     * @param userRepository repository for {@link User} entities
     */
    public ModuleStaffService(ModuleStaffRepository moduleStaffRepository,
                              ModuleRepository moduleRepository,
                              UserRepository userRepository) {
        this.moduleStaffRepository = moduleStaffRepository;
        this.moduleRepository = moduleRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retrieves all staff assigned to a given module.
     *
     * @param moduleCode the code of the module
     * @return list of {@link ModuleStaff} entries for the module
     */
    public List<ModuleStaff> getStaffForModule(String moduleCode) {
        return moduleStaffRepository.findByModule_ModuleCode(moduleCode);
    }

    /**
     * Assigns a new staff member to a module with a specific role.
     *
     * @param moduleCode the code of the module
     * @param userId the ID of the user being assigned
     * @param role the {@link ModuleRole} to assign
     * @return the newly created {@link ModuleStaff} entry
     * @throws ResponseStatusException if validation fails
     */
    public ModuleStaff addStaff(String moduleCode, Long userId, ModuleRole role) {

        Module module = moduleRepository.findById(moduleCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        ModuleStaffKey id = new ModuleStaffKey(userId, moduleCode);

        // Prevent duplicate assignment
        if (moduleStaffRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This user is already assigned to this module");
        }

        // Module Lead cannot be CHECKER or MODERATOR
        if ((role == ModuleRole.CHECKER || role == ModuleRole.MODERATOR) &&
            module.getModuleLead() != null &&
            module.getModuleLead().getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Module Lead cannot be assigned as CHECKER or MODERATOR");
        }

        // Check existing roles of this user in the module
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

        //Teaching staff cannot also be moderator
        if (role == ModuleRole.MODERATOR && alreadyTeachingRole) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A MODERATOR must be independent and cannot be module lead or setter");
        }

        //Moderators cannot hold teaching roles
        if ((role == ModuleRole.MODULE_LEAD || role == ModuleRole.SETTER) && alreadyModerator) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A MODERATOR cannot also be module lead or setter");
        }

        // Create and save the new assignment
        ModuleStaff moduleStaff = new ModuleStaff();
        moduleStaff.setId(id);
        moduleStaff.setModule(module);
        moduleStaff.setUser(user);
        moduleStaff.setRole(role);

        return moduleStaffRepository.save(moduleStaff);
    }

    /**
     * Removes a staff assignment from a module.
     *
     * @param moduleCode the module code
     * @param userId the ID of the user to unassign
     * @throws ResponseStatusException if the assignment does not exist
     */
    public void removeStaff(String moduleCode, Long userId) {
        ModuleStaffKey id = new ModuleStaffKey(userId, moduleCode);

        if (!moduleStaffRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module staff not found");
        }

        moduleStaffRepository.deleteById(id);
    }
}
