package com.cortex.ledger.service;

import com.cortex.ledger.dao.AccountDAO;
import com.cortex.ledger.dao.PayeeDAO;
import com.cortex.ledger.model.Payee;
import com.cortex.ledger.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class PayeeServiceImpl implements PayeeService {

    private final PayeeDAO payeeDAO;
    private final AccountDAO accountDAO;

    @Autowired
    public PayeeServiceImpl(PayeeDAO payeeDAO, AccountDAO accountDAO) {
        this.payeeDAO = payeeDAO;
        this.accountDAO = accountDAO;
    }

    @Override
    public Payee addPayee(User user, String payeeName, String payeeAccountNumber) {
        // Validate that payee name is clean
        if (payeeName == null || payeeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Payee name cannot be empty.");
        }
        
        // Validate that account number exists
        accountDAO.findByAccountNumber(payeeAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Payee account number not found in our records."));

        // Check if already exists in saved payees
        boolean exists = payeeDAO.findByUserId(user.getId()).stream()
                .anyMatch(p -> p.getPayeeAccountNumber().equals(payeeAccountNumber));
        if (exists) {
            throw new IllegalArgumentException("This account is already in your payees list.");
        }

        Payee payee = Payee.builder()
                .user(user)
                .payeeName(payeeName.trim())
                .payeeAccountNumber(payeeAccountNumber)
                .build();
        return payeeDAO.save(payee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payee> getPayees(Long userId) {
        return payeeDAO.findByUserId(userId);
    }

    @Override
    public void deletePayee(Long payeeId, Long userId) {
        Payee payee = payeeDAO.findById(payeeId)
                .orElseThrow(() -> new IllegalArgumentException("Payee not found."));
        if (!payee.getUser().getId().equals(userId)) {
            throw new SecurityException("Unauthorized access to delete payee.");
        }
        payeeDAO.delete(payee);
    }
}
