package com.team26.project;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.team26.project.domain.TeachingSupportStaff;
import com.team26.project.domain.User;
import com.team26.project.repository.ModuleRepository;
import com.team26.project.repository.TeachingSupportStaffRepository;
import com.team26.project.repository.UserRepository;
import com.team26.project.service.UserRoleService;

@ExtendWith(MockitoExtension.class)
class UserRoleServiceTest{

    private static final Long USER_ID = 1L;
    private static final String MODULE_CODE = "COM1001";

    @Mock private UserRepository userRepository;
    @Mock private TeachingSupportStaffRepository teachingSupportStaffRepository;
    @Mock private ModuleRepository moduleRepository;
    @InjectMocks
    private UserRoleService classUnderTest;


    @Test
    void assignModuleLead_whenModuleMissing_throwsNotFound() {
        User user = new User();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(moduleRepository.findById(MODULE_CODE)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> classUnderTest.assignModuleLead(USER_ID, MODULE_CODE)
        );

        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(ex.getReason()).contains("Module not found");

        verify(userRepository).findById(USER_ID);
        verify(moduleRepository).findById(MODULE_CODE);
    }


    @Test
    void assignTeachingSupport_whenValid_savesTeachingSupport() {
        User user = new User();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        classUnderTest.assignTeachingSupport(USER_ID);

        verify(userRepository).findById(USER_ID);
        verify(teachingSupportStaffRepository).save(any(TeachingSupportStaff.class));
        verifyNoMoreInteractions(teachingSupportStaffRepository);
    }

}
