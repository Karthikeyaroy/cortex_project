package com.cortex.ledger.dao;

import com.cortex.ledger.model.AtmSession;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class AtmSessionDAOImpl implements AtmSessionDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<AtmSession> findById(Long id) {
        AtmSession session = entityManager.find(AtmSession.class, id);
        return Optional.ofNullable(session);
    }

    @Override
    public AtmSession save(AtmSession atmSession) {
        if (atmSession.getId() == null) {
            entityManager.persist(atmSession);
            return atmSession;
        } else {
            return entityManager.merge(atmSession);
        }
    }
}
