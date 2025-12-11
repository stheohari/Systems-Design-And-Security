package com.team26.project;
import java.util.Optional;
import java.util.Set;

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
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.team26.project.domain.SecurityUser;
import com.team26.project.domain.User;
import com.team26.project.repository.UserRepository;
import com.team26.project.service.CustomUserDetailsService;
import com.team26.project.service.UserRoleService;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    private static final String EMAIL = "test@example.com";

    @Mock
    private UserRoleService userRoleService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService classUnderTest;

    @Test
    void loadUserByUsername_whenUserMissing_throwsException() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(
                UsernameNotFoundException.class,
                () -> classUnderTest.loadUserByUsername(EMAIL)
        );

        assertThat(ex.getMessage()).contains(EMAIL);

        verify(userRepository).findByEmail(EMAIL);
        verifyNoMoreInteractions(userRepository);
        verifyNoInteractions(userRoleService);
    }

    @Test
    void loadUserByUsername_whenUserExists_returnsSecurityUser() {
        User user = new User();
        user.setId(1L);

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(userRoleService.getAuthorities(user.getId())).thenReturn(Set.of());

        SecurityUser result = (SecurityUser) classUnderTest.loadUserByUsername(EMAIL);

        assertThat(result.getUsername()).isSameAs(user);

        verify(userRepository).findByEmail(EMAIL);
        verify(userRoleService).getAuthorities(user.getId());
        verifyNoMoreInteractions(userRepository, userRoleService);
    }
}
