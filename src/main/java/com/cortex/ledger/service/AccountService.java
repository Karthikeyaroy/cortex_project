package com.cortex.ledger.service;

import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.User;
import java.util.List;
import java.util.Optional;

public interface AccountService {
    Account createAccount(User user, String accountType);
    Optional<Account> findById(Long id);
    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByUserId(Long userId);
}
