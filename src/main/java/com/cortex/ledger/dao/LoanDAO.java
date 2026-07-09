package com.cortex.ledger.dao;

import com.cortex.ledger.model.Loan;
import java.util.List;
import java.util.Optional;

public interface LoanDAO {
    List<Loan> findByUserId(Long userId);
    List<Loan> findByStatus(String status);
    Optional<Loan> findById(Long id);
    Loan save(Loan loan);
}
