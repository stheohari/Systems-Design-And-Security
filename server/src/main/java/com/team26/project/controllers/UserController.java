package com.team26.project.controllers;

import com.team26.project.domain.User;
import com.team26.project.dto.PasswordChangeRequestDTO;
import com.team26.project.dto.UserCreationRequestDTO;
import com.team26.project.dto.UserCreationResponseDTO;
import com.team26.project.service.UserService;
import com.team26.project.stores.TokenRefreshStore;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin("http://localhost:8080")
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final TokenRefreshStore tokenRefreshStore;

    public UserController(UserService userService, TokenRefreshStore tokenRefreshStore) {
        this.userService = userService;
        this.tokenRefreshStore = tokenRefreshStore;
    }
    @PostMapping("/create")
    public ResponseEntity<UserCreationResponseDTO> createUser(@RequestBody UserCreationRequestDTO userCreationRequestDTO) {
        return ResponseEntity.ok(userService.createUser(userCreationRequestDTO));
    }
    @Transactional
    @GetMapping("/testCreateEO")
    public ResponseEntity<String> createTestUser() {
        UserCreationRequestDTO  userCreationRequestDTO = new UserCreationRequestDTO();
        userCreationRequestDTO.setEmail("c@sheffield.ac.uk");
        userCreationRequestDTO.setName("Bonrad Cobinson");
        userCreationRequestDTO.setRole("ROLE_EXAMS_OFFICER");
        UserCreationResponseDTO responseDTO = userService.createUser(userCreationRequestDTO);
        User user = userService.getUserByEmail(userCreationRequestDTO.getEmail());
        userService.changePassword(user.getId(), responseDTO.getDummyPassword(), "Swank1!");
        return ResponseEntity.ok("Username: c@sheffield.ac.uk Password: Swank1!");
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
