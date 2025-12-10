package com.team26.project.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.team26.project.domain.Module;
import com.team26.project.domain.ModuleStaff;
import com.team26.project.enums.ModuleRole;
import com.team26.project.repository.ModuleRepository;

import jakarta.transaction.Transactional;

/**
 * Service class responsible for managing {@link Module} entities.
 * <p>
 * This service contains the main business logic for:
 * - Creating modules and validating required fields
 * - Retrieving modules individually or as a collection
 * - Updating module details, including the lead and moderator
 * - Assigning and removing staff members through {@link ModuleStaffService}
 * - Deleting modules safely with appropriate validation
 * <p>
 * All methods rely on {@link ResponseStatusException} to signal meaningful
 * HTTP errors when modules do not exist or when validation fails.
 */
@Service
@Transactional
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final UserService userService;
    private final ModuleStaffService moduleStaffService;
    private static final String MODULE_NOT_FOUND = "Module not found";

    /**
     * Constructs a new {@code ModuleService} with the required dependencies.
     *
     * @param moduleRepository repository for managing module persistence
     * @param userService service for retrieving and validating users
     * @param moduleStaffService service for assigning and removing module staff
     */
    public ModuleService(ModuleRepository moduleRepository,
                         UserService userService,
                         ModuleStaffService moduleStaffService) {
        this.moduleRepository = moduleRepository;
        this.userService = userService;
        this.moduleStaffService = moduleStaffService;
    }

    /**
     * Creates and persists a new {@link Module}.
     *
     * @param newModule the module to be created
     * @return the saved {@link Module}
     * @throws ResponseStatusException if required fields are missing or invalid
     */
    public Module createModule(Module newModule) {

        // Module lead is required
        if (newModule.getModuleLead() == null || newModule.getModuleLead().getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Module lead is required");
        }

        newModule.setModuleLead(
                userService.getUser(newModule.getModuleLead().getUserId())
        );

        // Moderator is optional
        if (newModule.getModerator() != null && newModule.getModerator().getUserId() != null) {
            newModule.setModerator(
                    userService.getUser(newModule.getModerator().getUserId())
            );
        } else {
            newModule.setModerator(null);
        }

        return moduleRepository.save(newModule);
    }

    /**
     * Retrieves all modules in the system.
     *
     * @return list of all modules
     */
    public List<Module> getModules() {
        return moduleRepository.findAll();
    }

    /**
     * Retrieves a specific {@link Module} by its code.
     *
     * @param moduleCode the identifier of the module
     * @return the matching {@link Module}
     * @throws ResponseStatusException if no module exists with the specified code
     */
    public Module getModule(String moduleCode) {
        return moduleRepository.findById(moduleCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, MODULE_NOT_FOUND));
    }

    /**
     * Deletes a module by its code.
     *
     * @param moduleCode the code of the module to delete
     * @throws ResponseStatusException if the module does not exist
     */
    public void deleteModule(String moduleCode) {
        if (!moduleRepository.existsById(moduleCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, MODULE_NOT_FOUND);
        }
        moduleRepository.deleteById(moduleCode);
    }

    /**
     * Updates an existing module with new details.
     *
     * @param updatedModule module containing the updated values
     * @param moduleCode identifier of the module to update
     * @return the updated {@link Module}
     * @throws ResponseStatusException if validation fails or module does not exist
     */
    public Module updateModule(Module updatedModule, String moduleCode) {
        Module storedModule = getModule(moduleCode);

        storedModule.setModuleTitle(updatedModule.getModuleTitle());

        if (updatedModule.getModuleLead() == null || updatedModule.getModuleLead().getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Module lead is required");
        }
        storedModule.setModuleLead(
                userService.getUser(updatedModule.getModuleLead().getUserId())
        );
        if (updatedModule.getModerator() != null && updatedModule.getModerator().getUserId() != null) {
            storedModule.setModerator(
                    userService.getUser(updatedModule.getModerator().getUserId())
            );
        } else {
            storedModule.setModerator(null);
        }

        return moduleRepository.save(storedModule);
    }

    /**
     * Adds a staff member to a module using the rules defined in {@link ModuleStaffService}.
     *
     * @param moduleCode the module to which the staff will be assigned
     * @param userId the ID of the user being assigned
     * @param role the role the user will hold
     * @return the created {@link ModuleStaff} entry
     */
    public ModuleStaff addStaff(String moduleCode, Long userId, ModuleRole role) {
        return moduleStaffService.addStaff(moduleCode, userId, role);
    }

    /**
     * Removes a staff assignment from a module.
     *
     * @param moduleCode the code of the module
     * @param userId the ID of the user being removed
     */
    public void removeStaff(String moduleCode, Long userId) {
        moduleStaffService.removeStaff(moduleCode, userId);
    }
}
