package com.cortex.ledger.dao;

import com.cortex.ledger.model.Payee;
import java.util.List;
import java.util.Optional;

public interface PayeeDAO {
    List<Payee> findByUserId(Long userId);
    Optional<Payee> findById(Long id);
    Payee save(Payee payee);
    void delete(Payee payee);
}
