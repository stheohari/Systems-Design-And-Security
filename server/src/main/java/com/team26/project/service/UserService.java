package com.team26.project.service;

import com.team26.project.domain.SecurityUser;
import com.team26.project.domain.User;
import com.team26.project.dto.UserCreationRequestDTO;
import com.team26.project.dto.UserCreationResponseDTO;
import com.team26.project.enums.UserRoles;
import com.team26.project.repository.UserRepository;
import com.team26.project.stores.TokenRefreshStore;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Service class responsible for managing {@link User} entities.
 * <p>
 * This service provides the core business logic for:
 * - Creating new users with basic validation
 * - Retrieving users by ID, role, or email
 * - Updating user details and roles
 * - Removing users with role-based restrictions
 * - Authenticating users with a simple login method
 * - Changing user passwords
 * <p>
 * All methods use {@link ResponseStatusException} to return appropriate
 * HTTP status codes when errors occur.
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
    private final TokenRefreshStore tokenRefreshStore;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService, UserRoleService userRoleService, CustomUserDetailsService customUserDetailsService, TokenRefreshStore tokenRefreshStore) {


        /**
         * Constructs a new UserService with the required repository.
         *
         * @param userRepository repository used to manage User entities
         */
            this.userRepository = userRepository;
            this.passwordEncoder = passwordEncoder;
            this.tokenService = tokenService;
            this.userRoleService = userRoleService;
            this.customUserDetailsService = customUserDetailsService;
        this.tokenRefreshStore = tokenRefreshStore;
    }

        /**
         * Creates and persists a new User
         *
         * @param signupDTO the sign up values
         * @return the created User token and dummy password
         * @throws ResponseStatusException if validation fails or email is taken
         */
        public UserCreationResponseDTO createUser (UserCreationRequestDTO signupDTO){

            User newUser = new User();
            newUser.setEmail(signupDTO.getEmail().toLowerCase());
            String dummyPassword = generateDummyPass(8);
            newUser.setPassword(passwordEncoder.encode(dummyPassword));
            newUser.setName(signupDTO.getName());
            UserRoles role = UserRoles.fromAuthorityString(signupDTO.getRole());
            if (!(role == UserRoles.TEACHING_SUPPORT || role == UserRoles.AUTHENTICATED_USER || role == UserRoles.EXAMS_OFFICER)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not a valid role to create a role");
            }

            //check if email is not already used
            userRepository.findByEmail(signupDTO.getEmail()).ifPresent(existing -> {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
            });
            userRepository.save(newUser);
            userRoleService.promoteUser(newUser, role);
            SecurityUser securityUser = (SecurityUser) customUserDetailsService.loadUserByUsername(newUser.getEmail());
            return new UserCreationResponseDTO(tokenService.generateToken(securityUser.getAuthorities(), newUser.getEmail()), dummyPassword);
        }


        /**
         * Retrieves all users in the system.
         *
         * @return list of all User entities
         */
        public List<User> getUsers () {
            return userRepository.findAll();
        }

        /**
         * Retrieves a User by its unique ID.
         *
         * @param id user ID
         * @return the User matching the ID
         * @throws ResponseStatusException if not found
         */
        public User getUser (Long id){
            return userRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND));
        }

        public User updateUser (User updatedUser, Long id){
            User storedUser = getUser(id);
            if (updatedUser.getName() != null && !updatedUser.getName().isBlank()) {
                storedUser.setName(updatedUser.getName());
            }

            if (updatedUser.getEmail() != null && !updatedUser.getEmail().isBlank()) {
                storedUser.setEmail(updatedUser.getEmail());
            }


            return userRepository.save(storedUser);
        }

        /**
         * Deletes a user.
         * Except users with the EXAMS_OFFICER role cannot be deleted.
         *
         * @param userId the user ID
         * @throws ResponseStatusException if not found or deletion not allowed
         */
        public void deleteUser (Long userId){
            User user = getUser(userId);

            if (userRoleService.isExamsOfficer(user)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot delete an exams officer");
            }
            tokenRefreshStore.flagUserForRefresh(user.getEmail());
            userRepository.delete(user);
        }


        /**
         * Changes a user's password.
         *
         * @param userId the user ID
         * @param currentPassword the current password
         * @param newPassword the new password
         * @throws ResponseStatusException if current password is wrong or user not found
         */
        public void changePassword (Long userId, String currentPassword, String newPassword){
            User user = getUser(userId);
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect password");
            }
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        }

        public User getUserByEmail(String email) {
            return userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND));
        }


        private String generateDummyPass ( int length){
            String possibleChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz234567890";
            StringBuilder sb = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                int index = (int) (Math.random() * possibleChars.length());
                sb.append(possibleChars.charAt(index));
            }
            return sb.toString();
        }

}

