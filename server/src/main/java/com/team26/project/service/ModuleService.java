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

@Service
@Transactional
public class ModuleService {
    
    private final ModuleRepository moduleRepository;
    private final UserService userService;
    private final ModuleStaffService moduleStaffService;
    private static final String MODULE_NOT_FOUND = "Module not found";

    public ModuleService(ModuleRepository moduleRepository,
                             UserService userService,
                             ModuleStaffService moduleStaffService){
        this.moduleRepository = moduleRepository;
        this.userService = userService;
        this.moduleStaffService = moduleStaffService;
    }

    public Module createModule(Module newModule){

        // module lead is required
        if (newModule.getModuleLead() == null || newModule.getModuleLead().getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Module lead is required");
        }

        newModule.setModuleLead(
            userService.getUser(newModule.getModuleLead().getUserId())
        );

        // moderator is optional
        if (newModule.getModerator() != null && newModule.getModerator().getUserId() != null) {
            newModule.setModerator(
                userService.getUser(newModule.getModerator().getUserId())
            );
        } else {
            newModule.setModerator(null);
        }

        return moduleRepository.save(newModule);
    }

    public List<Module> getModules(){
        return moduleRepository.findAll();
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

    public Module updateModule(Module updatedModule, String moduleCode) {
        Module storedModule = getModule(moduleCode);
        
        //update module title
        storedModule.setModuleTitle(updatedModule.getModuleTitle());
       
        // update module lead
        if (updatedModule.getModuleLead() == null || updatedModule.getModuleLead().getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Module lead is required");
        }
        storedModule.setModuleLead(
            userService.getUser(updatedModule.getModuleLead().getUserId())
        );

        //update moderator
        if (updatedModule.getModerator() != null && updatedModule.getModerator().getUserId() != null) {
            storedModule.setModerator(
                userService.getUser(updatedModule.getModerator().getUserId())
            );
        } else {
            storedModule.setModerator(null);
        }


        return moduleRepository.save(storedModule);
    }

    public ModuleStaff addStaff(String moduleCode, Long userId, ModuleRole role) {

      return moduleStaffService.addStaff(moduleCode, userId, role);
    }

    public void removeStaff(String moduleCode, Long userId) {

      moduleStaffService.removeStaff(moduleCode, userId);
    }

    //to implement later:
    //ensure modul has at least one assessment (when assessment is implemented)
    //getAssessment && addAssessment as well
}
