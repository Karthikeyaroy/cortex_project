package com.cortex.ledger.dao;

import com.cortex.ledger.model.CardRequest;
import java.util.List;
import java.util.Optional;

public interface CardRequestDAO {
    Optional<CardRequest> findById(Long id);
    List<CardRequest> findByStatus(String status);
    List<CardRequest> findByUserId(Long userId);
    CardRequest save(CardRequest request);
}
