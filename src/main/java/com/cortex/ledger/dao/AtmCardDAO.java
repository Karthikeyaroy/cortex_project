package com.cortex.ledger.dao;

import com.cortex.ledger.model.AtmCard;
import java.util.List;
import java.util.Optional;

public interface AtmCardDAO {
    Optional<AtmCard> findById(Long id);
    Optional<AtmCard> findByCardNumber(String cardNumber);
    List<AtmCard> findByUserId(Long userId);
    List<AtmCard> findBlockedCards();
    AtmCard save(AtmCard atmCard);
}
