
package com.learnova.learnova_backend.controller;

import com.learnova.learnova_backend.dto.AuthResponse;
import com.learnova.learnova_backend.dto.LoginRequest;
import com.learnova.learnova_backend.dto.RegisterRequest;
import com.learnova.learnova_backend.dto.UserResponse;
import com.learnova.learnova_backend.entity.User;
import com.learnova.learnova_backend.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // STUDENT AND TUTOR REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request) {

        try {
            User user = authService.registerUser(request);

            UserResponse response = new UserResponse(
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole(),
                    user.isTutorApproved()
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "success", true,
                            "message", "Registration successful!",
                            "user", response
                    ));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "success", false,
                            "message", e.getMessage()
                    ));
        }
    }

    // STUDENT AND TUTOR LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request) {

        try {
            User user = authService.authenticateUser(
                    request.getEmail(),
                    request.getPassword(),
                    request.getRole()
            );

            UserResponse response = new UserResponse(
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole(),
                    user.isTutorApproved()
            );

            /*
             * Temporary response without JWT.
             * We will add secure token authentication
             * in the next security configuration step.
             */

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "message", "Login successful!",
                            "token", "TEMPORARY_TOKEN",
                            "user", response
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "success", false,
                            "message", e.getMessage()
                    ));
        }
    }
}
