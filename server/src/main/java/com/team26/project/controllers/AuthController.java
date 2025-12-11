package com.team26.project.controllers;

import com.team26.project.domain.SecurityUser;
import com.team26.project.dto.TokenDTO;
import com.team26.project.service.TokenService;
import com.team26.project.stores.TokenRefreshStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;
    private final TokenRefreshStore tokenRefreshStore;

    public AuthController(TokenService tokenService, AuthenticationManager authenticationManager, TokenRefreshStore tokenRefreshStore) {
        this.tokenService = tokenService;
        this.authenticationManager = authenticationManager;
        this.tokenRefreshStore = tokenRefreshStore;
    }
    @PostMapping("/login")
    public ResponseEntity<TokenDTO> login(@RequestHeader("Authorization") String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Basic ")) {
            throw new IllegalArgumentException("Missing or invalid Basic Authorization header.");
        }
        String base64Credentials = authorizationHeader.substring("Basic ".length()).trim();
        byte[] decodedBytes = Base64.getDecoder().decode(base64Credentials);
        String credentials = new String(decodedBytes, StandardCharsets.UTF_8);

        String[] parts = credentials.split(":", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid Basic Authorization format.");
        }
        String username = parts[0].toLowerCase();
        String password = parts[1];
        Authentication unauthenticatedToken = new UsernamePasswordAuthenticationToken(username, password);
        try {
            Authentication authenticatedAuthentication = authenticationManager.authenticate(unauthenticatedToken);
            SecurityUser userPrincipal = (SecurityUser) authenticatedAuthentication.getPrincipal();
            //although this says name it actually works on email to be passed in
            TokenDTO tokenDTO = tokenService.generateToken(userPrincipal.getAuthorities(), userPrincipal.getUsername());
            tokenRefreshStore.needsRefreshAndClear(userPrincipal.getUsername());
            return ResponseEntity.ok(tokenDTO);
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

    }
}
