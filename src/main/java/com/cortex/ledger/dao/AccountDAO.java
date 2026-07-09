package com.cortex.ledger.dao;

import com.cortex.ledger.model.Account;
import java.util.List;
import java.util.Optional;

public interface AccountDAO {
    Optional<Account> findById(Long id);
    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByUserId(Long userId);
    Account save(Account account);
    void delete(Account account);
}
