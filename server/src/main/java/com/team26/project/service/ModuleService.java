package com.team26.project.service;

import com.team26.project.config.Authorities;
import com.team26.project.domain.Module;
import com.team26.project.domain.User;
import com.team26.project.repository.ModuleRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final UserService userService;

    private static final String MODULE_NOT_FOUND = "Module does not exist";

    @Autowired
    public ModuleService(ModuleRepository moduleRepository, UserService userService) {
        this.moduleRepository = moduleRepository;
        this.userService = userService;
    }

    public Module createModule(com.team26.project.domain.Module newModule, Authentication auth) {
        User creatingUser = userService.getUserByUsername(auth.getName());
        newModule.setLead(creatingUser);
        return moduleRepository.save(newModule);
    }

    public List<Module> getModules() {
        return moduleRepository.findAll();
    }

    public Page<Module> getModulesPaged(Pageable pageable) {
        return moduleRepository.findAll(pageable);
    }

    public List<Module> getModulesByUser(String username) {
        return moduleRepository.findModuleByLead_Name(username);
    }

    public Module getModule(int moduleId) {
        return moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, MODULE_NOT_FOUND));
    }

    private static final String NOT_AUTHED_TO_DELETE = "You are not authorised to delete this module";

    private static boolean isAdmin(Authentication auth) {
        return auth
                .getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals(Authorities.SCOPED_ADMIN));
    }

    private void checkModuleLead(Module module, Authentication auth) {
        User authedUser = userService.getUserByUsername(auth.getName());
        if (!Objects.equals(authedUser.getUserId(), module.getLead().getUserId()) && !isAdmin(auth)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, NOT_AUTHED_TO_DELETE);
        }
    }

    public void deleteModule(int moduleCode, Authentication auth) {
        Module moduleToDelete = getModule(moduleCode);
        checkModuleLead(moduleToDelete, auth);
        moduleRepository.deleteById(moduleCode);
    }

    public Module updateModule(int moduleId, Module updatedModule, Authentication auth) {
        Module storedModule = getModule(moduleId);
        checkModuleLead(storedModule, auth);
        storedModule.setTitle(updatedModule.getTitle());
        return moduleRepository.save(storedModule);
    }
}
