package com.team26.project.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.team26.project.domain.User;
import com.team26.project.enums.UserRoles;
import com.team26.project.repository.UserRepository;

import jakarta.transaction.Transactional;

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

    /**
     * Constructs a new UserService with the required repository.
     *
     * @param userRepository repository used to manage User entities
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Creates and persists a new User
     *
     * @param newUser the user being created
     * @return the created User
     * @throws ResponseStatusException if validation fails or email is taken
     */
    public User createUser(User newUser) {

        if (newUser.getEmail() == null || newUser.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        if (newUser.getPassword() == null || newUser.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        }
        if (newUser.getName() == null || newUser.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }

        // Ensure email is unique
        userRepository.findByEmail(newUser.getEmail()).ifPresent(existing -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        });

        return userRepository.save(newUser);
    }

    /**
     * Retrieves all users in the system.
     *
     * @return list of all User entities
     */
    public List<User> getUsers() {
        return userRepository.findAll();
    }

    /**
     * Retrieves a User by its unique ID.
     *
     * @param id user ID
     * @return the User matching the ID
     * @throws ResponseStatusException if not found
     */
    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND));
    }

    /**
     * Retrieves all users with a specific role.
     *
     * @param role the role to filter by
     * @return list of users with the given role
     */
    public List<User> getUserByRole(UserRoles role) {
        return userRepository.findByRole(role);
    }

    /**
     * Retrieves a User by their email.
     *
     * @param email user email
     * @return the matching User
     * @throws ResponseStatusException if no user exists with the email
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    /**
     * Retrieves the role of a specific user.
     *
     * @param userId the ID of the user
     * @return the user's role
     */
    public UserRoles getUserRole(Long userId) {
        return getUser(userId).getRole();
    }

    /**
     * Updates an existing user's details.
     *
     * @param updatedUser the new values
     * @param id ID of the user being updated
     * @return the updated User
     */
    public User updateUser(User updatedUser, Long id) {
        User storedUser = getUser(id);

        if (updatedUser.getName() != null && !updatedUser.getName().isBlank()) {
            storedUser.setName(updatedUser.getName());
        }

        if (updatedUser.getEmail() != null && !updatedUser.getEmail().isBlank()) {
            storedUser.setEmail(updatedUser.getEmail());
        }

        if (updatedUser.getRole() != null) {
            storedUser.setRole(updatedUser.getRole());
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
    public void deleteUser(Long userId) {
        User user = getUser(userId);

        // Exams officer users cannot be deleted
        if (user.getRole() == UserRoles.EXAMS_OFFICER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Users with the exams officer role cannot be deleted"
            );
        }

        userRepository.delete(user);
    }

    /**
     * Authenticates a user using email and password.
     *
     * @param email user email
     * @param password user password
     * @return authenticated User
     * @throws ResponseStatusException if credentials are invalid
     */
    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!user.getPassword().equals(password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return user;
    }

    /**
     * Changes a user's password.
     *
     * @param userId the user ID
     * @param currentPassword the current password
     * @param newPassword the new password
     * @throws ResponseStatusException if current password is wrong or user not found
     */
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = getUser(userId);

        if (!user.getPassword().equals(currentPassword)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Current password is incorrect");
        }

        user.setPassword(newPassword);
        userRepository.save(user);
    }
}
