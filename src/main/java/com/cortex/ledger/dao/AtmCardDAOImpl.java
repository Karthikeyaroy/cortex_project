package com.cortex.ledger.dao;

import com.cortex.ledger.model.AtmCard;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class AtmCardDAOImpl implements AtmCardDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<AtmCard> findById(Long id) {
        AtmCard card = entityManager.find(AtmCard.class, id);
        return Optional.ofNullable(card);
    }

    @Override
    public Optional<AtmCard> findByCardNumber(String cardNumber) {
        try {
            AtmCard card = entityManager.createQuery("SELECT c FROM AtmCard c WHERE c.cardNumber = :cardNumber", AtmCard.class)
                    .setParameter("cardNumber", cardNumber)
                    .getSingleResult();
            return Optional.of(card);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<AtmCard> findByUserId(Long userId) {
        return entityManager.createQuery(
                "SELECT c FROM AtmCard c WHERE c.account.user.id = :userId",
                AtmCard.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public List<AtmCard> findBlockedCards() {
        return entityManager.createQuery(
                "SELECT c FROM AtmCard c WHERE c.isBlocked = true",
                AtmCard.class)
                .getResultList();
    }

    @Override
    public AtmCard save(AtmCard atmCard) {
        if (atmCard.getId() == null) {
            entityManager.persist(atmCard);
            return atmCard;
        } else {
            return entityManager.merge(atmCard);
        }
    }
}
