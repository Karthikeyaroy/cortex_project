package com.cortex.ledger.dao;

import com.cortex.ledger.model.FixedDeposit;
import java.util.List;
import java.util.Optional;

public interface FixedDepositDAO {
    List<FixedDeposit> findByAccountId(Long accountId);
    List<FixedDeposit> findByUserId(Long userId);
    Optional<FixedDeposit> findById(Long id);
    FixedDeposit save(FixedDeposit fd);
}
