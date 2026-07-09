package com.cortex.ledger.dao;

import com.cortex.ledger.model.Loan;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class LoanDAOImpl implements LoanDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Loan> findByUserId(Long userId) {
        return entityManager.createQuery(
                "SELECT l FROM Loan l WHERE l.user.id = :userId ORDER BY l.createdAt DESC",
                Loan.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public List<Loan> findByStatus(String status) {
        return entityManager.createQuery(
                "SELECT l FROM Loan l WHERE l.status = :status ORDER BY l.createdAt DESC",
                Loan.class)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public Optional<Loan> findById(Long id) {
        Loan loan = entityManager.find(Loan.class, id);
        return Optional.ofNullable(loan);
    }

    @Override
    public Loan save(Loan loan) {
        if (loan.getId() == null) {
            entityManager.persist(loan);
            return loan;
        } else {
            return entityManager.merge(loan);
        }
    }
}
