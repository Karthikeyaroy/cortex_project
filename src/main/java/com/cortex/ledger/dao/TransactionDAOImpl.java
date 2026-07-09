package com.cortex.ledger.dao;

import com.cortex.ledger.model.Transaction;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class TransactionDAOImpl implements TransactionDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Transaction> findById(Long id) {
        Transaction transaction = entityManager.find(Transaction.class, id);
        return Optional.ofNullable(transaction);
    }

    @Override
    public List<Transaction> findByAccountId(Long accountId) {
        return entityManager.createQuery(
                "SELECT t FROM Transaction t WHERE t.sourceAccount.id = :accountId OR t.targetAccount.id = :accountId ORDER BY t.timestamp DESC",
                Transaction.class)
                .setParameter("accountId", accountId)
                .getResultList();
    }

    @Override
    public List<Transaction> findRecentByUserId(Long userId, int limit) {
        return entityManager.createQuery(
                "SELECT t FROM Transaction t " +
                "LEFT JOIN t.sourceAccount sa " +
                "LEFT JOIN sa.user sau " +
                "LEFT JOIN t.targetAccount ta " +
                "LEFT JOIN ta.user tau " +
                "WHERE sau.id = :userId OR tau.id = :userId " +
                "ORDER BY t.timestamp DESC",
                Transaction.class)
                .setParameter("userId", userId)
                .setMaxResults(limit)
                .getResultList();
    }

    @Override
    public List<Transaction> findFiltered(Long accountId, java.time.LocalDateTime start, java.time.LocalDateTime end, String type) {
        StringBuilder jpql = new StringBuilder("SELECT t FROM Transaction t WHERE (t.sourceAccount.id = :accountId OR t.targetAccount.id = :accountId)");
        if (start != null) {
            jpql.append(" AND t.timestamp >= :start");
        }
        if (end != null) {
            jpql.append(" AND t.timestamp <= :end");
        }
        if (type != null && !type.trim().isEmpty() && !type.equalsIgnoreCase("ALL")) {
            jpql.append(" AND t.transactionType = :type");
        }
        jpql.append(" ORDER BY t.timestamp DESC");

        jakarta.persistence.TypedQuery<Transaction> query = entityManager.createQuery(jpql.toString(), Transaction.class)
                .setParameter("accountId", accountId);
        if (start != null) {
            query.setParameter("start", start);
        }
        if (end != null) {
            query.setParameter("end", end);
        }
        if (type != null && !type.trim().isEmpty() && !type.equalsIgnoreCase("ALL")) {
            query.setParameter("type", type);
        }
        return query.getResultList();
    }

    @Override
    public Transaction save(Transaction transaction) {
        if (transaction.getId() == null) {
            entityManager.persist(transaction);
            return transaction;
        } else {
            return entityManager.merge(transaction);
        }
    }
}
