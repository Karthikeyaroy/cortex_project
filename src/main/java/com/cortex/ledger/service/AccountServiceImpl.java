package com.cortex.ledger.service;

import com.cortex.ledger.dao.AccountDAO;
import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@Transactional
public class AccountServiceImpl implements AccountService {

    private final AccountDAO accountDAO;
    private final Random random = new Random();

    @Autowired
    public AccountServiceImpl(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    @Override
    public Account createAccount(User user, String accountType) {
        if (!"SAVINGS".equalsIgnoreCase(accountType) && !"CURRENT".equalsIgnoreCase(accountType)) {
            throw new IllegalArgumentException("Invalid account type. Must be SAVINGS or CURRENT.");
        }

        String accountNumber;
        do {
            // Generate a random 12-digit account number
            long num = 100_000_000_000L + (long)(random.nextDouble() * 900_000_000_000L);
            accountNumber = String.valueOf(num);
        } while (accountDAO.findByAccountNumber(accountNumber).isPresent());

        Account account = Account.builder()
                .user(user)
                .accountNumber(accountNumber)
                .accountType(accountType.toUpperCase())
                .balance(BigDecimal.ZERO)
                .accountHolderName(user.getFirstName() + " " + user.getLastName())
                .build();

        return accountDAO.save(account);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> findById(Long id) {
        return accountDAO.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return accountDAO.findByAccountNumber(accountNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> findByUserId(Long userId) {
        return accountDAO.findByUserId(userId);
    }
}
