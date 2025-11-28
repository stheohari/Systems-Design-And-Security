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

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    //Create User

    public User createUser(User newUser){

         if (newUser.getEmail() == null || newUser.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        if (newUser.getPassword() == null || newUser.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        }
        if (newUser.getName() == null || newUser.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }

        //check if email is not already used
        userRepository.findByEmail(newUser.getEmail()).ifPresent(existing -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        });


        return userRepository.save(newUser);
    }


    public List<User> getUsers(){
        return userRepository.findAll();
    }

    public User getUser(Long id){
        return userRepository.findById(id)
                 .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND));
    }

    public List<User> getUserByRole(UserRoles role){
        return userRepository.findByRole(role);
    }

    public User getUserByEmail(String email) {
     return userRepository.findByEmail(email)
         .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
    
    public UserRoles getUserRole(Long userId) {
      return getUser(userId).getRole();
    }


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

    public void deleteUser(Long userId) {
        User user = getUser(userId);

        //exams officer users should not be deletable
        if (user.getRole() == UserRoles.EXAMS_OFFICER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Users with the exams officer role cannot be deleted");
        }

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


}
