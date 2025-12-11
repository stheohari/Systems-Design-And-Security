package com.team26.project.service;

import com.team26.project.domain.*;
import com.team26.project.domain.Module;
import com.team26.project.domain.composite_keys.ModuleStaffKey;
import com.team26.project.enums.UserRoles;
import com.team26.project.exceptions.UserNotFoundException;
import com.team26.project.repository.*;
import com.team26.project.stores.TokenRefreshStore;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class UserRoleService {
    private final UserRepository userRepository;
    private final TeachingSupportStaffRepository teachingSupportStaffRepository;
    private final ExamsOfficerStaffRepository examsOfficerStaffRepository;
    private final ModuleRepository  moduleRepository;
    private final AssessmentRepository  assessmentRepository;
    private final ExternalExaminerRepository externalExaminerRepository;
    private final ModuleStaffRepository moduleStaffRepository;
    private final TokenRefreshStore tokenRefreshStore;

    public UserRoleService (UserRepository userRepository, TeachingSupportStaffRepository teachingSupportStaffRepository, ExamsOfficerStaffRepository examsOfficerStaffRepository,
                            ModuleRepository moduleRepository, AssessmentRepository assessmentRepository, ExternalExaminerRepository externalExaminerRepository,
                            ModuleStaffRepository moduleStaffRepository, TokenRefreshStore tokenRefreshStore) {
        this.userRepository = userRepository;
        this.teachingSupportStaffRepository = teachingSupportStaffRepository;
        this.examsOfficerStaffRepository = examsOfficerStaffRepository;
        this.moduleRepository = moduleRepository;
        this.assessmentRepository = assessmentRepository;
        this.externalExaminerRepository = externalExaminerRepository;
        this.moduleStaffRepository = moduleStaffRepository;
        this.tokenRefreshStore = tokenRefreshStore;
    }
    @Transactional
    public void assignTeachingSupport(Long userID) {
        //throws up the call stack if no user found
        User user = getUser(userID);

        TeachingSupportStaff staff = new TeachingSupportStaff();
        staff.setUser(user);
        teachingSupportStaffRepository.save(staff);
        tokenRefreshStore.flagUserForRefresh(user.getEmail());
    }
    @Transactional
    public void assignExamsOfficer(Long userID) {
        User user = getUser(userID);
        ExamsOfficerStaff staff = new ExamsOfficerStaff();
        staff.setUser(user);
        examsOfficerStaffRepository.save(staff);
        tokenRefreshStore.flagUserForRefresh(user.getEmail());
    }
    @Transactional
    public void assignModuleLead(Long userID, String moduleCode) {
        User user = getUser(userID);
        Optional<Module> module = moduleRepository.findById(moduleCode);
        if (module.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found");
        }
        module.get().setModuleLead(user);
        moduleRepository.save(module.get());
        tokenRefreshStore.flagUserForRefresh(user.getEmail());
    }
    @Transactional
    public void assignSetter(Long userId, Long assessmentId) {
        User user = getUser(userId);
        Optional<Assessment> assessment = assessmentRepository.findById(assessmentId);
        if (assessment.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found");
        }
        assessment.get().setSetter(user);
        assessmentRepository.save(assessment.get());
        tokenRefreshStore.flagUserForRefresh(user.getEmail());

    }
    @Transactional
    public void assignChecker(Long userId, Long assessmentId) {
        User user = getUser(userId);
        Optional<Assessment> assessment = assessmentRepository.findById(assessmentId);
        if (assessment.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found");
        }
        assessment.get().setChecker(user);
        assessmentRepository.save(assessment.get());
        tokenRefreshStore.flagUserForRefresh(user.getEmail());
    }
    @Transactional
    public void assignExternalExaminer(Long userId, String moduleCode) {
        User user = getUser(userId);
        Optional<Module> module = moduleRepository.findById(moduleCode);
        if (module.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found");

        }

        ExternalExaminer externalExaminer = new ExternalExaminer();
        externalExaminer.setUser(user);
        externalExaminer.setModule(module.get());
        externalExaminerRepository.save(externalExaminer);
        tokenRefreshStore.flagUserForRefresh(user.getEmail());


    }
    @Transactional
    public void assignModuleStaff(Long userId, String moduleCode) {
        User user = getUser(userId);
        Optional<Module> module = moduleRepository.findById(moduleCode);
        if (module.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found");
        }

        ModuleStaff moduleStaff = new ModuleStaff();
        moduleStaff.setUser(user);
        moduleStaff.setModule(module.get());
        moduleStaffRepository.save(moduleStaff);
        tokenRefreshStore.flagUserForRefresh(user.getEmail());

    }
    @Transactional
    public void assignModerator(Long userId, String moduleCode) {
        User user = getUser(userId);
        Optional<Module> module = moduleRepository.findById(moduleCode);
        if (module.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found");
        }
        module.get().setModerator(user);
        moduleRepository.save(module.get());
        tokenRefreshStore.flagUserForRefresh(user.getEmail());
    }

    //REMOVE
    @Transactional
    public void removeTeachingSupport(Long userID) {
        User user = getUser(userID);

        if (!isTeachingSupport(user)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User is not a Teaching Support Staff member");
        }

        teachingSupportStaffRepository.deleteById(user.getId());
        tokenRefreshStore.flagUserForRefresh(user.getEmail());
    }

    @Transactional
    public void removeExamsOfficer(Long userID) {
        User user = getUser(userID);
        if (isExternalExaminer(user)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User is not an Exams Officer");
        }
        examsOfficerStaffRepository.deleteById(user.getId());
        tokenRefreshStore.flagUserForRefresh(user.getEmail());

    }




    @Transactional
    public void removeExternalExaminer(Long userId, String moduleCode) {
        User user = getUser(userId);
        if (isExternalExaminer(user, moduleCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "External Examiner assignment not found for this user and module");
        }

        externalExaminerRepository.deleteById(new ModuleStaffKey(userId, moduleCode));
        tokenRefreshStore.flagUserForRefresh(user.getEmail());

    }

    @Transactional
    public void removeModuleStaff(Long userId, String moduleCode) {
        ModuleStaffKey id = new ModuleStaffKey(userId, moduleCode);
        User user = getUser(userId);
        if (isModuleStaff(user, moduleCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Module Staff assignment not found for this user and module");
        }
        tokenRefreshStore.flagUserForRefresh(user.getEmail());
        moduleStaffRepository.deleteById(id);
    }

    @Transactional
    public void removeModerator(Long userId, String moduleCode) {
        User user = getUser(userId);
        if (isModerator(user, moduleCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User is not the current Moderator for this module");
        }
        //module must exist by now, there is a check in ismoderator
        Optional<Module> module = moduleRepository.findById(moduleCode);
        module.get().setModerator(null);
        tokenRefreshStore.flagUserForRefresh(user.getEmail());
        moduleRepository.save(module.get());
    }


    //BOOLEAN METHODS

    public boolean isTeachingSupport(User user) {
        return teachingSupportStaffRepository.existsByUser(user);
    }
    public boolean isExamsOfficer(User user) {
        return examsOfficerStaffRepository.existsByUser(user);
    }
    public boolean isModuleLead(User user) {
        return moduleRepository.existsByModuleLead(user);
    }
    public boolean isModuleStaff(User user) {
        return moduleStaffRepository.existsByUser(user);
    }
    public boolean isExternalExaminer(User user) {
        return externalExaminerRepository.existsByUser(user);
    }
    public boolean isModerator(User user) {
        return moduleRepository.existsByModerator(user);
    }
    public boolean isChecker(User user) {
        return assessmentRepository.existsByChecker(user);
    }
    public boolean isSetter(User user) {
        return assessmentRepository.existsBySetter(user);
    }
    public boolean isChecker(User user, String moduleCode) {
        return assessmentRepository.existsByCheckerAndModuleCode(user, moduleCode);
    }
    public boolean isSetter(User user, String moduleCode) {
        return assessmentRepository.existsBySetterAndModuleCode(user, moduleCode);
    }
    public boolean isExternalExaminer(User user, String moduleCode) {
        ModuleStaffKey id =  new ModuleStaffKey(user.getId(), moduleCode);
        return externalExaminerRepository.existsById(id);
    }
    public boolean isModuleStaff(User user, String moduleCode) {
        ModuleStaffKey id =  new ModuleStaffKey(user.getId(), moduleCode);
        return moduleStaffRepository.existsById(id);
    }
    public boolean isModuleLead(User user, String moduleCode) {
        return moduleRepository.existsByCodeAndModuleLead(moduleCode, user);
    }
    public boolean isModerator(User user, String moduleCode) {
        return moduleRepository.existsByCodeAndModerator(moduleCode, user);
    }
    @Transactional
    public void promoteUser(User user, UserRoles role) {
        switch(role) {
            case EXAMS_OFFICER ->
                assignExamsOfficer(user.getId());
            case TEACHING_SUPPORT ->
                assignTeachingSupport(user.getId());
            default ->
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not promotable to role");
        }
    }



    public Set<GrantedAuthority> getAuthorities(Long id) {
        User user = getUser(id);

        Set<GrantedAuthority> authorities = new HashSet<>();
        if (isExamsOfficer(user)) {
            authorities.add(UserRoles.EXAMS_OFFICER);
        }
        if (isTeachingSupport(user)) {
            authorities.add(UserRoles.TEACHING_SUPPORT);
        }
        if (isExternalExaminer(user)) {
            authorities.add(UserRoles.EXTERNAL_EXAMINER);
        }
        if (isModuleStaff(user)) {
            authorities.add(UserRoles.MODULE_STAFF);
        }
        if (isModuleLead(user)) {
            authorities.add(UserRoles.MODULE_LEAD);
        }
        if (isModerator(user)) {
            authorities.add(UserRoles.MODERATOR);
        }
        if (isChecker(user)) {
            authorities.add(UserRoles.CHECKER);
        }
        if (isSetter(user)) {
            authorities.add(UserRoles.SETTER);
        }
        authorities.add(UserRoles.AUTHENTICATED_USER);

        return authorities;
    }


    private User getUser(Long userID) {
        Optional<User> user = userRepository.findById(userID);
        if (user.isEmpty()) {
            throw new UserNotFoundException("User not found");
        }
        return user.get();
    }
}
