package com.team26.project.service;

import com.team26.project.domain.SecurityUser;
import com.team26.project.domain.User;
import com.team26.project.dto.UserCreationRequestDTO;
import com.team26.project.dto.UserCreationResponseDTO;
import com.team26.project.enums.UserRoles;
import com.team26.project.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Implementation of UserService class.
 * 
 * Provides business logic related to user management in the system,
 * including CRUD operations, authentication, password management,
 * and role-based queries.
 */


@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private static final String USER_NOT_FOUND = "user not found";
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final UserRoleService userRoleService;
    private final CustomUserDetailsService customUserDetailsService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService, UserRoleService userRoleService, CustomUserDetailsService customUserDetailsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.userRoleService = userRoleService;
        this.customUserDetailsService = customUserDetailsService;
    }


    public UserCreationResponseDTO createUser(UserCreationRequestDTO signupDTO){

        User newUser = new User();
        newUser.setEmail(signupDTO.getEmail().toLowerCase());
        String dummyPassword = generateDummyPass(8);
        newUser.setPassword(passwordEncoder.encode(dummyPassword));
        newUser.setName(signupDTO.getName());
        UserRoles role = UserRoles.valueOf(signupDTO.getRole());
        if (!(role == UserRoles.TEACHING_SUPPORT || role == UserRoles.AUTHENTICATED_USER || role == UserRoles.EXAMS_OFFICER)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not a valid role to create a role");
        }
        //check if email is not already used
        userRepository.findByEmail(signupDTO.getEmail()).ifPresent(existing -> {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
        });

        userRepository.save(newUser);
        SecurityUser securityUser = (SecurityUser) customUserDetailsService.loadUserByUsername(newUser.getEmail());
        return new UserCreationResponseDTO(tokenService.generateToken(securityUser.getAuthorities(), newUser.getEmail()), dummyPassword);
    }



    public User getUser(Long id){
        return userRepository.findById(id)
                 .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND));
    }

    public User updateUser(User updatedUser, Long id) {
        User storedUser = getUser(id);
        if (updatedUser.getName() != null && !updatedUser.getName().isBlank()) {
            storedUser.setName(updatedUser.getName());
        }

        if (updatedUser.getEmail() != null && !updatedUser.getEmail().isBlank()) {
            storedUser.setEmail(updatedUser.getEmail());
        }


        return userRepository.save(storedUser);
    }

    public void deleteUser(Long userId) {
        User user = getUser(userId);

        //TODO exams officers cannot be deleted

        userRepository.delete(user);
    }

    //login()
    public User login(String email, String password) {
      User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

      if (!user.getPassword().equals(password)) {
          throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        } return user;
    }
    
    //changePassword()
    public void changePassword(Long userId, String currentPassword, String newPassword){
        User user = getUser(userId);
        if (!user.getPassword().equals(currentPassword)) {
          throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Current password is incorrect");
        }
        user.setPassword(newPassword);
        userRepository.save(user);
    }



    private String generateDummyPass(int length) {
        String possibleChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz234567890";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index  = (int) (Math.random() * possibleChars.length());
            sb.append(possibleChars.charAt(index));
        }
        return sb.toString();
    }


}
