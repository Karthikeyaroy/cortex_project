package com.cortex.ledger.dao;

import com.cortex.ledger.model.AtmMachine;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class AtmMachineDAOImpl implements AtmMachineDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<AtmMachine> findById(Long id) {
        AtmMachine machine = entityManager.find(AtmMachine.class, id);
        return Optional.ofNullable(machine);
    }

    @Override
    public Optional<AtmMachine> findByAtmCode(String atmCode) {
        try {
            AtmMachine machine = entityManager.createQuery("SELECT a FROM AtmMachine a WHERE a.atmCode = :atmCode", AtmMachine.class)
                    .setParameter("atmCode", atmCode)
                    .getSingleResult();
            return Optional.of(machine);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<AtmMachine> findAllActive() {
        return entityManager.createQuery("SELECT a FROM AtmMachine a WHERE a.isActive = true", AtmMachine.class)
                .getResultList();
    }

    @Override
    public AtmMachine save(AtmMachine atmMachine) {
        if (atmMachine.getId() == null) {
            entityManager.persist(atmMachine);
            return atmMachine;
        } else {
            return entityManager.merge(atmMachine);
        }
    }
}
