package com.cortex.ledger.dao;

import com.cortex.ledger.model.Payee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class PayeeDAOImpl implements PayeeDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Payee> findByUserId(Long userId) {
        return entityManager.createQuery(
                "SELECT p FROM Payee p WHERE p.user.id = :userId",
                Payee.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public Optional<Payee> findById(Long id) {
        Payee payee = entityManager.find(Payee.class, id);
        return Optional.ofNullable(payee);
    }

    @Override
    public Payee save(Payee payee) {
        if (payee.getId() == null) {
            entityManager.persist(payee);
            return payee;
        } else {
            return entityManager.merge(payee);
        }
    }

    @Override
    public void delete(Payee payee) {
        if (entityManager.contains(payee)) {
            entityManager.remove(payee);
        } else {
            Payee managed = findById(payee.getId()).orElse(null);
            if (managed != null) {
                entityManager.remove(managed);
            }
        }
    }
}
