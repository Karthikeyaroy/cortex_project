package com.cortex.ledger.service;

import com.cortex.ledger.model.Loan;
import com.cortex.ledger.model.User;
import java.math.BigDecimal;
import java.util.List;

public interface LoanService {
    Loan applyForLoan(User user, String accountNumber, BigDecimal amount, Integer tenureMonths, String purpose);
    List<Loan> getCustomerLoans(Long userId);
    List<Loan> getPendingLoans();
    Loan approveLoan(Long loanId);
    Loan rejectLoan(Long loanId);
}
