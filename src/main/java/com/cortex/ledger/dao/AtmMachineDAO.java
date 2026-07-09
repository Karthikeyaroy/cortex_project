package com.cortex.ledger.dao;

import com.cortex.ledger.model.AtmMachine;
import java.util.List;
import java.util.Optional;

public interface AtmMachineDAO {
    Optional<AtmMachine> findById(Long id);
    Optional<AtmMachine> findByAtmCode(String atmCode);
    List<AtmMachine> findAllActive();
    AtmMachine save(AtmMachine atmMachine);
}
