package com.team26.project.controllers;

import com.team26.project.dto.UserCreationRequestDTO;
import com.team26.project.dto.UserCreationResponseDTO;
import com.team26.project.service.UserService;
import com.team26.project.stores.TokenRefreshStore;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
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



}
