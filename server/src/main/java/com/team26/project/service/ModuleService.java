package com.team26.project.service;

import com.team26.project.domain.Module;
import com.team26.project.domain.User;
import com.team26.project.dto.ModuleCreationRequestDTO;
import com.team26.project.repository.ModuleRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ModuleService {
    
    private final ModuleRepository moduleRepository;
    private final UserService userService;
    private static final String MODULE_NOT_FOUND = "Module not found";
    private final UserRoleService userRoleService;

    public ModuleService(ModuleRepository moduleRepository,
                         UserService userService,
                         UserRoleService userRoleService){
        this.moduleRepository = moduleRepository;
        this.userService = userService;
        this.userRoleService = userRoleService;
    }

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


    public Module getModule(String moduleCode){
        return moduleRepository.findById(moduleCode)
                 .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, MODULE_NOT_FOUND));
    }

    public void deleteModule(String moduleCode) {
        if (!moduleRepository.existsById(moduleCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, MODULE_NOT_FOUND);
        }
        moduleRepository.deleteById(moduleCode);
    }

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

    public void addStaff(String moduleCode, User user) {
        userRoleService.assignModuleStaff(user.getId(), moduleCode);
    }



    public void removeStaff(String moduleCode, Long userId) {
      userRoleService.removeModuleStaff(userId, moduleCode);
    }

    //to implement later:
    //ensure modul has at least one assessment (when assessment is implemented)
    //getAssessment && addAssessment as well
}
