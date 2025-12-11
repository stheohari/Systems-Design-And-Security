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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.team26.project.domain.User;
import com.team26.project.dto.UserCreationRequestDTO;
import com.team26.project.enums.UserRoles;
import com.team26.project.repository.UserRepository;
import com.team26.project.service.CustomUserDetailsService;
import com.team26.project.service.TokenService;
import com.team26.project.service.UserRoleService;
import com.team26.project.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final Long USER_ID = 1L;
    private static final String EMAIL = "test@example.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @Mock
    private UserRoleService userRoleService;

    @Mock
    private CustomUserDetailsService customUserDetailsService;

    @InjectMocks
    private UserService classUnderTest;

    @Test
    void getUser_whenMissing_throwsNotFound() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> classUnderTest.getUser(USER_ID)
        );

        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(ex.getReason()).contains("user not found");

        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(userRepository);
    }



    @Test
    void createUser_whenEmailAlreadyUsed_throwsBadRequest() {
        UserCreationRequestDTO dto = new UserCreationRequestDTO();
        dto.setEmail(EMAIL);
        dto.setName("Gokul");
        dto.setRole(UserRoles.TEACHING_SUPPORT.name());

        User existing = new User();
        existing.setEmail(EMAIL);

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(existing));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> classUnderTest.createUser(dto)
        );

        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(ex.getReason()).contains("Email already in use");

        verify(userRepository).findByEmail(EMAIL);
        verifyNoMoreInteractions(userRepository);
        verifyNoInteractions(passwordEncoder, tokenService, customUserDetailsService, userRoleService);
    }


    @Test
    void changePassword_whenCurrentPasswordIncorrect_throwsUnauthorized() {
        User user = new User();
        user.setId(USER_ID);
        user.setPassword("stored-password");

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> classUnderTest.changePassword(USER_ID, "wrong-password", "new-password")
        );

        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(ex.getReason()).contains("Current password is incorrect");

        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(userRepository);
    }
}
