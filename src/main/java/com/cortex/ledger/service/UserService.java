package com.cortex.ledger.service;

import com.cortex.ledger.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import java.util.Optional;

public interface UserService extends UserDetailsService {
    User register(User user);
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);
    void changePassword(User user, String newPassword);
    java.util.List<User> getAllUsers();
    User setUserActiveStatus(Long userId, boolean active);
}
