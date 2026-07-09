package com.cortex.ledger.dao;

import com.cortex.ledger.model.AtmSession;
import java.util.Optional;

public interface AtmSessionDAO {
    Optional<AtmSession> findById(Long id);
    AtmSession save(AtmSession atmSession);
}
