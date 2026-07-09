package com.cortex.ledger.service;

import com.cortex.ledger.model.AtmCard;
import com.cortex.ledger.model.AtmMachine;
import com.cortex.ledger.model.AtmSession;
import com.cortex.ledger.model.Transaction;
import java.math.BigDecimal;
import java.util.List;

public interface AtmService {
    List<AtmMachine> getActiveAtms();
    AtmSession authenticateCard(String cardNumber, String pin, Long atmId);
    Transaction withdrawCash(Long sessionId, BigDecimal amount);
    void endSession(Long sessionId);
    AtmSession getSession(Long sessionId);
    AtmMachine replenishAtm(Long atmId, BigDecimal amount);
}
