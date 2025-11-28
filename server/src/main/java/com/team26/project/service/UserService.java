package com.team26.project.service;

import com.team26.project.domain.SecurityUser;
import com.team26.project.domain.User;
import com.team26.project.dto.TokenDTO;
import com.team26.project.dto.UserSignupDTO;
import com.team26.project.exceptions.UsernameExistsException;
import com.team26.project.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class UserService {

    private static final String USER_NOT_FOUND = "User does not exist";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JpaUserDetailsService detailsService;
    private final TokenService tokenService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JpaUserDetailsService jpaUserDetailsService, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.detailsService = jpaUserDetailsService;
        this.tokenService = tokenService;
    }

    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    public TokenDTO signupNewUser(UserSignupDTO userSignupDTO) {
        if (userRepository.existsUserByName(userSignupDTO.getUsername())) {
            throw new UsernameExistsException("Username already exists, please try to be original");
        }
        User newUser = new User(
                userSignupDTO.getUsername(),
                passwordEncoder.encode(userSignupDTO.getPassword()),
                userSignupDTO.getRoles()
        );
        User savedUser;
        savedUser = userRepository.save(newUser);
        SecurityUser securityUser = (SecurityUser) detailsService.loadUserByUsername(newUser.getName());
        return new TokenDTO(tokenService.generateToken(securityUser.getAuthorities(), newUser.getName()), savedUser.toDto());
    }

    public TokenDTO loginUser(Authentication authentication) {
        String username = authentication.getName();
        User authedUser = userRepository.findByName(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return new TokenDTO(tokenService.generateToken(authentication.getAuthorities(), username), authedUser.toDto());
    }

    public List<User> getUsers() {
        return userRepository.findAll();
    }

    public User getUser(int id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND));
    }

    public User getUserByUsername(String username) {
        return userRepository.findByName(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND));
    }

    public void deleteUser(int id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND);
        }
        userRepository.deleteById(id);
    }

    public User updateUser(User updatedUser, int id) {
        User storedUser = getUser(id);
        storedUser.setName(updatedUser.getName());
        return userRepository.save(storedUser);
    }
}
