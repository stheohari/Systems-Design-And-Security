package com.team26.project;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.team26.project.domain.Module;
import com.team26.project.domain.User;
import com.team26.project.dto.ModuleCreationRequestDTO;
import com.team26.project.repository.ModuleRepository;
import com.team26.project.repository.ModuleStaffRepository;
import com.team26.project.service.ModuleService;
import com.team26.project.service.UserRoleService;
import com.team26.project.service.UserService;

@ExtendWith(MockitoExtension.class)
class ModuleServiceTest {

    private static final String MODULE_CODE = "COM1001";
    private static final Long LEAD_ID = 10L;
    private static final Long MOD_ID = 11L;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private UserService userService;

    @Mock
    private UserRoleService userRoleService;

    @Mock
    private ModuleStaffRepository moduleStaffRepository;

    @InjectMocks
    private ModuleService classUnderTest;

    // ---------------------------
    // getModule tests
    // ---------------------------

    @Test
    void getModule_whenExists_returnsModule() {
        Module module = new Module();
        when(moduleRepository.findById(MODULE_CODE)).thenReturn(Optional.of(module));

        Module result = classUnderTest.getModule(MODULE_CODE);

        assertThat(result).isSameAs(module);

        verify(moduleRepository).findById(MODULE_CODE);
        verifyNoMoreInteractions(moduleRepository);
        verifyNoInteractions(userService, userRoleService, moduleStaffRepository);
    }

    @Test
    void getModule_whenMissing_throwsNotFound() {
        when(moduleRepository.findById(MODULE_CODE)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> classUnderTest.getModule(MODULE_CODE)
        );

        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(ex.getReason()).contains("Module not found");

        verify(moduleRepository).findById(MODULE_CODE);
        verifyNoMoreInteractions(moduleRepository);
        verifyNoInteractions(userService, userRoleService, moduleStaffRepository);
    }

    // ---------------------------
    // createModule tests
    // ---------------------------

    @Test
    void createModule_whenModeratorNotModuleLead_throwsForbidden() {
        ModuleCreationRequestDTO dto = new ModuleCreationRequestDTO();
        dto.setModuleLeadId(LEAD_ID);
        dto.setModeratorId(MOD_ID);

        User lead = new User();
        lead.setId(LEAD_ID);

        when(userService.getUser(LEAD_ID)).thenReturn(lead);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> classUnderTest.createModule(dto)
        );

        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(ex.getReason()).contains("Moderator cannot be the module lead");

        verify(userService).getUser(LEAD_ID);
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(moduleRepository, userRoleService, moduleStaffRepository);
    }

    // ---------------------------
    // deleteModule tests
    // ---------------------------

    @Test
    void deleteModule_whenModuleMissing_throwsNotFound() {
        when(moduleRepository.existsById(MODULE_CODE)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> classUnderTest.deleteModule(MODULE_CODE)
        );

        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        verify(moduleRepository).existsById(MODULE_CODE);
        verifyNoMoreInteractions(moduleRepository);
        verifyNoInteractions(userService, userRoleService, moduleStaffRepository);
    }


}
