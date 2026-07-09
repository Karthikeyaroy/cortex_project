package com.cortex.ledger.service;

import com.cortex.ledger.model.Payee;
import com.cortex.ledger.model.User;
import java.util.List;

public interface PayeeService {
    Payee addPayee(User user, String payeeName, String payeeAccountNumber);
    List<Payee> getPayees(Long userId);
    void deletePayee(Long payeeId, Long userId);
}
