package com.team26.project.controllers;

import com.team26.project.domain.User;
import com.team26.project.dto.PasswordChangeRequestDTO;
import com.team26.project.dto.UserCreationRequestDTO;
import com.team26.project.dto.UserCreationResponseDTO;
import com.team26.project.service.UserService;
import com.team26.project.stores.TokenRefreshStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final TokenRefreshStore tokenRefreshStore;

    public UserController(UserService userService, TokenRefreshStore tokenRefreshStore) {
        this.userService = userService;
        this.tokenRefreshStore = tokenRefreshStore;
    }
    @PostMapping("/create")
    public UserCreationResponseDTO createUser(@RequestBody UserCreationRequestDTO userCreationRequestDTO) {
        return userService.createUser(userCreationRequestDTO);
    }


    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUser(id));
    }



    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        return ResponseEntity.ok(userService.updateUser(user, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(@PathVariable Long id, @RequestBody PasswordChangeRequestDTO passwordChangeRequestDTO) {
        String currentPassword = passwordChangeRequestDTO.getOldPassword();
        String newPassword = passwordChangeRequestDTO.getNewPassword();
        userService.changePassword(id, currentPassword, newPassword);
        return ResponseEntity.ok().build();
    }
}
