package com.cortex.ledger.dao;

import com.cortex.ledger.model.FixedDeposit;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class FixedDepositDAOImpl implements FixedDepositDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<FixedDeposit> findByAccountId(Long accountId) {
        return entityManager.createQuery(
                "SELECT f FROM FixedDeposit f WHERE f.account.id = :accountId ORDER BY f.createdAt DESC",
                FixedDeposit.class)
                .setParameter("accountId", accountId)
                .getResultList();
    }

    @Override
    public List<FixedDeposit> findByUserId(Long userId) {
        return entityManager.createQuery(
                "SELECT f FROM FixedDeposit f WHERE f.account.user.id = :userId ORDER BY f.createdAt DESC",
                FixedDeposit.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public Optional<FixedDeposit> findById(Long id) {
        FixedDeposit fd = entityManager.find(FixedDeposit.class, id);
        return Optional.ofNullable(fd);
    }

    @Override
    public FixedDeposit save(FixedDeposit fd) {
        if (fd.getId() == null) {
            entityManager.persist(fd);
            return fd;
        } else {
            return entityManager.merge(fd);
        }
    }
}
