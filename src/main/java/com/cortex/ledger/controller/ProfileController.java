package com.cortex.ledger.controller;

import com.cortex.ledger.model.User;
import com.cortex.ledger.service.NotificationService;
import com.cortex.ledger.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/customer/profile")
public class ProfileController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    @Autowired
    public ProfileController(UserService userService,
                             PasswordEncoder passwordEncoder,
                             NotificationService notificationService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");

        if (currentPassword == null || newPassword == null || newPassword.trim().isEmpty()) {
            return new ResponseEntity<>(Map.of("error", "Both current and new passwords are required."), HttpStatus.BAD_REQUEST);
        }

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return new ResponseEntity<>(Map.of("error", "Invalid current password."), HttpStatus.BAD_REQUEST);
        }

        userService.changePassword(user, newPassword);
        notificationService.sendNotification(user, "Security alert: Your online banking password has been successfully updated.");
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }
}
