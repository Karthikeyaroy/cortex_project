package com.cortex.ledger.dao;

import com.cortex.ledger.model.Transaction;
import java.util.List;
import java.util.Optional;

public interface TransactionDAO {
    Optional<Transaction> findById(Long id);
    List<Transaction> findByAccountId(Long accountId);
    List<Transaction> findRecentByUserId(Long userId, int limit);
    List<Transaction> findFiltered(Long accountId, java.time.LocalDateTime start, java.time.LocalDateTime end, String type);
    Transaction save(Transaction transaction);
}
