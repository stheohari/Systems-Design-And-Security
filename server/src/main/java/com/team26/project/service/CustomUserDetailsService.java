package com.team26.project.service;

import com.team26.project.domain.SecurityUser;
import com.team26.project.domain.User;
import com.team26.project.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRoleService userRoleService;
    private final UserRepository userRepository;
    public CustomUserDetailsService(UserRoleService userRoleService, UserRepository userRepository) {
        this.userRoleService = userRoleService;
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Optional<User> user = userRepository.findByEmail(username);
        if (!user.isPresent()) {
            throw new UsernameNotFoundException(username);
        }
        Set<GrantedAuthority> authorities = userRoleService.getAuthorities(user.get().getId());

        return new SecurityUser(user.get(), authorities);
    }

}
