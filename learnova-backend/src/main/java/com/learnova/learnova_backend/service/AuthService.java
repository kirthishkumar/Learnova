
package com.learnova.learnova_backend.service;

import com.learnova.learnova_backend.dto.RegisterRequest;
import com.learnova.learnova_backend.entity.User;
import com.learnova.learnova_backend.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // STUDENT AND TUTOR REGISTRATION
    @Transactional
    public User registerUser(RegisterRequest request) {

        String role = request.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!role.equals("STUDENT") && !role.equals("TUTOR")) {
            throw new IllegalArgumentException(
                    "Only Student and Tutor registration is allowed."
            );
        }

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "This email is already registered."
            );
        }

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setCollege(request.getCollege());
        user.setDepartment(request.getDepartment());
        user.setYear(request.getYear());

        // Secure password hashing
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(role);

        if (role.equals("TUTOR")) {

            if (request.getSubjects() == null ||
                    request.getSubjects().stream()
                            .noneMatch(s -> s != null && !s.isBlank())) {

                throw new IllegalArgumentException(
                        "Tutor subjects are required."
                );
            }

            user.setSubjects(
                    request.getSubjects().stream()
                            .filter(s -> s != null && !s.isBlank())
                            .map(String::trim)
                            .collect(Collectors.joining(", "))
            );

            user.setExperience(request.getExperience());

            // Tutor must be approved by admin
            user.setTutorApproved(false);

        } else {

            user.setTutorApproved(false);
        }

        return userRepository.save(user);
    }

    // STUDENT AND TUTOR LOGIN
    public User authenticateUser(
            String email,
            String password,
            String role) {

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        String normalizedRole = role.trim()
                .toUpperCase(Locale.ROOT);

        if (!normalizedRole.equals("STUDENT") &&
                !normalizedRole.equals("TUTOR")) {

            throw new IllegalArgumentException(
                    "Invalid user role."
            );
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password."
                        )
                );

        if (!passwordEncoder.matches(
                password,
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password."
            );
        }

        if (!user.getRole().equals(normalizedRole)) {

            throw new IllegalArgumentException(
                    "Selected role does not match this account."
            );
        }

        return user;
    }
}
