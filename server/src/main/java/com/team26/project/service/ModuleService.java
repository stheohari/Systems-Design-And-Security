package com.team26.project.service;

import com.team26.project.domain.Module;
import com.team26.project.domain.User;
import com.team26.project.dto.ModuleCreationRequestDTO;
import com.team26.project.repository.ModuleRepository;
import com.team26.project.repository.ModuleStaffRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Service class responsible for managing {@link Module} entities.
 * <p>
 * This service contains the main business logic for:
 * - Creating modules and validating required fields
 * - Retrieving modules individually or as a collection
 * - Updating module details, including the lead and moderator
 * - Assigning and removing staff members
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
    private static final String MODULE_NOT_FOUND = "Module not found";
    private final UserRoleService userRoleService;
    private final ModuleStaffRepository moduleStaffRepository;

    /**
     * Constructs a new {@code ModuleService} with the required dependencies.
     *
     * @param moduleRepository repository for managing module persistence
     * @param userService service for retrieving and validating users
     * @param userRoleService service for assigning and removing user roles
     */
    public ModuleService(ModuleRepository moduleRepository,
                         UserService userService,
                         UserRoleService userRoleService, ModuleStaffRepository moduleStaffRepository){
        this.moduleRepository = moduleRepository;
        this.userService = userService;
        this.userRoleService = userRoleService;
        this.moduleStaffRepository = moduleStaffRepository;
    }
    /**
     * Creates and persists a new {@link Module}.
     *
     * @param moduleCreationRequestDTO the module values to be created
     * @return the saved {@link Module}
     * @throws ResponseStatusException if required fields are missing or invalid
     */
    public Module createModule(ModuleCreationRequestDTO moduleCreationRequestDTO) {
        Module newModule = new Module();
        User moduleLeadUser = userService.getUser(moduleCreationRequestDTO.getModuleLeadId());
        newModule.setModuleLead(moduleLeadUser);
        if (moduleCreationRequestDTO.getModeratorId() == null) {
            newModule.setModerator(null);
        } else {
            if (!moduleCreationRequestDTO.getModeratorId().equals(moduleLeadUser.getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Moderator cannot be the module lead");
            }
            User  moderator = userService.getUser(moduleCreationRequestDTO.getModeratorId());
            newModule.setModerator(moderator);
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

    public List<Module> getModulesById(Long id) {
        return moduleStaffRepository.findAllModuleById_UserId(id);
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
     * @param updatedModuleDTO module dto containing the updated values
     * @return the updated {@link Module}
     * @throws ResponseStatusException if validation fails or module does not exist
     */
    public Module updateModule(ModuleCreationRequestDTO updatedModuleDTO) {
        Module storedModule = getModule(updatedModuleDTO.getModuleCode());

        //update module title
        storedModule.setModuleTitle(updatedModuleDTO.getModuleTitle());


        storedModule.setModuleLead(
            userService.getUser(updatedModuleDTO.getModuleLeadId())
        );

        //update moderator
        if (updatedModuleDTO.getModeratorId() != null) {
            if (!updatedModuleDTO.getModeratorId().equals(updatedModuleDTO.getModuleLeadId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Moderator cannot be the module lead");
            }
            User newModerator = userService.getUser(updatedModuleDTO.getModeratorId());
            if (userRoleService.isSetter(newModerator, updatedModuleDTO.getModuleCode())) {
                //cannot be setter and moderator
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Moderator cannot be a checker in the module");
            }
            storedModule.setModerator(newModerator);
        } else {
            storedModule.setModerator(null);
        }


        return moduleRepository.save(storedModule);
    }
    /**
     * Adds a staff member to a module
     *
     * @param moduleCode the module to which the staff will be assigned
     * @param user the user being assigned
     */
    public void addStaff(String moduleCode, User user) {
        userRoleService.assignModuleStaff(user.getId(), moduleCode);
    }

    public List<User> getStaff(String moduleCode) {
        return moduleStaffRepository.findAllByModuleCode(moduleCode);
    }

    /**
     * Removes a staff member from a module.
     *
     * @param moduleCode the code of the module
     * @param userId the ID of the user being removed
     */
    public void removeStaff(String moduleCode, Long userId) {
      userRoleService.removeModuleStaff(userId, moduleCode);
    }

    //to implement later:
    //ensure modul has at least one assessment (when assessment is implemented)
    //getAssessment && addAssessment as well
}
