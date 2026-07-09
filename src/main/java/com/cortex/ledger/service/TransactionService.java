package com.cortex.ledger.service;

import com.cortex.ledger.model.Transaction;
import java.math.BigDecimal;
import java.util.List;

public interface TransactionService {
    Transaction deposit(String accountNumber, BigDecimal amount, String description);
    Transaction withdraw(String accountNumber, BigDecimal amount, String description);
    Transaction transfer(String sourceAccountNumber, String targetAccountNumber, BigDecimal amount, String description);
    List<Transaction> getRecentTransactions(Long userId, int limit);
    List<Transaction> getFilteredTransactions(Long accountId, java.time.LocalDateTime start, java.time.LocalDateTime end, String type);
}
