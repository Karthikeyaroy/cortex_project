package com.cortex.ledger.controller;

import com.cortex.ledger.model.User;
import com.cortex.ledger.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody User user) {
        try {
            User registered = userService.register(user);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully");
            response.put("email", registered.getEmail());
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/status")
    public ResponseEntity<?> getStatus(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            Map<String, Object> anonymous = new HashMap<>();
            anonymous.put("authenticated", false);
            return ResponseEntity.ok(anonymous);
        }

        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            Map<String, Object> anonymous = new HashMap<>();
            anonymous.put("authenticated", false);
            return ResponseEntity.ok(anonymous);
        }

        Map<String, Object> status = new HashMap<>();
        status.put("authenticated", true);
        status.put("userId", user.getId());
        status.put("firstName", user.getFirstName());
        status.put("lastName", user.getLastName());
        status.put("email", user.getEmail());
        status.put("role", user.getRole());
        return ResponseEntity.ok(status);
    }
}
