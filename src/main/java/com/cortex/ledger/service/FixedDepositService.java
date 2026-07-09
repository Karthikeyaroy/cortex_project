package com.cortex.ledger.service;

import com.cortex.ledger.model.FixedDeposit;
import com.cortex.ledger.model.User;
import java.math.BigDecimal;
import java.util.List;

public interface FixedDepositService {
    FixedDeposit createFD(User user, String accountNumber, BigDecimal depositAmount, Integer tenureMonths);
    List<FixedDeposit> getCustomerFDs(Long userId);
    FixedDeposit liquidateFD(Long fdId, User user);
}
