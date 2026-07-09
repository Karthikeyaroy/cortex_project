package com.cortex.ledger.dao;

import com.cortex.ledger.model.CardRequest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class CardRequestDAOImpl implements CardRequestDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<CardRequest> findById(Long id) {
        CardRequest request = entityManager.find(CardRequest.class, id);
        return Optional.ofNullable(request);
    }

    @Override
    public List<CardRequest> findByStatus(String status) {
        return entityManager.createQuery(
                "SELECT r FROM CardRequest r WHERE r.status = :status",
                CardRequest.class)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public List<CardRequest> findByUserId(Long userId) {
        return entityManager.createQuery(
                "SELECT r FROM CardRequest r WHERE r.user.id = :userId",
                CardRequest.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public CardRequest save(CardRequest request) {
        if (request.getId() == null) {
            entityManager.persist(request);
            return request;
        } else {
            return entityManager.merge(request);
        }
    }
}
