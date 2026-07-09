package com.cortex.ledger.dao;

import com.cortex.ledger.model.User;
import java.util.Optional;

public interface UserDAO {
    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);
    java.util.List<User> findAll();
    User save(User user);
    void delete(User user);
}
