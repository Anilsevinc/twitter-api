package com.twitter.api.controller;

import com.twitter.api.dto.request.LoginRequest;
import com.twitter.api.dto.request.RegisterRequest;
import com.twitter.api.dto.response.AuthResponse;
import com.twitter.api.dto.response.UserResponse;
import com.twitter.api.entity.User;
import com.twitter.api.security.JwtService;
import com.twitter.api.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.authenticate(request);
        String token = jwtService.generateToken(user);

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .user(UserResponse.fromEntity(user))
                .build();

        return ResponseEntity.ok(response);
    }
}
