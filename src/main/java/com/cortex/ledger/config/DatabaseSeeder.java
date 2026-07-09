package com.cortex.ledger.config;

import com.cortex.ledger.dao.AccountDAO;
import com.cortex.ledger.dao.AtmCardDAO;
import com.cortex.ledger.dao.AtmMachineDAO;
import com.cortex.ledger.dao.UserDAO;
import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.AtmCard;
import com.cortex.ledger.model.AtmMachine;
import com.cortex.ledger.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class DatabaseSeeder implements CommandLineRunner {

    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    private final AtmMachineDAO atmMachineDAO;
    private final AtmCardDAO atmCardDAO;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DatabaseSeeder(UserDAO userDAO,
                          AccountDAO accountDAO,
                          AtmMachineDAO atmMachineDAO,
                          AtmCardDAO atmCardDAO,
                          PasswordEncoder passwordEncoder) {
        this.userDAO = userDAO;
        this.accountDAO = accountDAO;
        this.atmMachineDAO = atmMachineDAO;
        this.atmCardDAO = atmCardDAO;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        seedUsersAndAccounts();
        seedAtmMachines();
        seedAtmCards();
    }

    private void seedUsersAndAccounts() {
        if (userDAO.findByEmail("john.doe@cortex.com").isPresent()) {
            return; // Data already seeded
        }

        System.out.println("Seeding default database records for demo...");

        // Create John Doe (Customer)
        User john = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@cortex.com")
                .password(passwordEncoder.encode("password"))
                .role("CUSTOMER")
                .build();
        userDAO.save(john);

        // Create Account for John
        // Create Account for John
        Account johnAccount = Account.builder()
                .user(john)
                .accountNumber("100020003000")
                .accountType("SAVINGS")
                .balance(new BigDecimal("5000.00"))
                .accountHolderName("John Doe")
                .build();
        accountDAO.save(johnAccount);

        // Create Jane Smith (Customer)
        User jane = User.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@cortex.com")
                .password(passwordEncoder.encode("password"))
                .role("CUSTOMER")
                .build();
        userDAO.save(jane);

        // Create Account for Jane
        Account janeAccount = Account.builder()
                .user(jane)
                .accountNumber("100040005000")
                .accountType("CURRENT")
                .balance(new BigDecimal("2500.00"))
                .accountHolderName("Jane Smith")
                .build();
        accountDAO.save(janeAccount);

        // Create Admin User
        User admin = User.builder()
                .firstName("Admin")
                .lastName("Cortex")
                .email("admin@cortex.com")
                .password(passwordEncoder.encode("admin"))
                .role("ADMIN")
                .build();
        userDAO.save(admin);
    }

    private void seedAtmMachines() {
        if (!atmMachineDAO.findAllActive().isEmpty()) {
            return;
        }

        // ATM 1 (Mumbai)
        AtmMachine atm1 = AtmMachine.builder()
                .atmCode("ATM-MUM-001")
                .location("Mumbai Central, Mumbai")
                .branchName("Mumbai Branch")
                .isActive(true)
                .currentCashBalance(new BigDecimal("75000.00"))
                .build();
        atmMachineDAO.save(atm1);

        // ATM 2 (Delhi)
        AtmMachine atm2 = AtmMachine.builder()
                .atmCode("ATM-DEL-002")
                .location("Connaught Place, Delhi")
                .branchName("Delhi Branch")
                .isActive(true)
                .currentCashBalance(new BigDecimal("45000.00"))
                .build();
        atmMachineDAO.save(atm2);

        // ATM 3 (Andhra Pradesh)
        AtmMachine atm3 = AtmMachine.builder()
                .atmCode("ATM-AP-003")
                .location("Vijayawada MG Road, Andhra Pradesh")
                .branchName("Andhra Pradesh Branch")
                .isActive(true)
                .currentCashBalance(new BigDecimal("75000.00"))
                .build();
        atmMachineDAO.save(atm3);

        // ATM 4 (Bangalore)
        AtmMachine atm4 = AtmMachine.builder()
                .atmCode("ATM-BLR-004")
                .location("Indiranagar Metro Station, Bangalore")
                .branchName("Bangalore Branch")
                .isActive(true)
                .currentCashBalance(new BigDecimal("100000.00"))
                .build();
        atmMachineDAO.save(atm4);
    }

    private void seedAtmCards() {
        // Find john's account
        Account johnAccount = accountDAO.findByAccountNumber("100020003000").orElse(null);
        if (johnAccount != null && atmCardDAO.findByCardNumber("1111222233334444").isEmpty()) {
            AtmCard johnCard = AtmCard.builder()
                    .account(johnAccount)
                    .cardNumber("1111222233334444")
                    .pinHash(passwordEncoder.encode("1234"))
                    .expiryDate(LocalDate.now().plusYears(3))
                    .cvv("123")
                    .isBlocked(false)
                    .build();
            atmCardDAO.save(johnCard);
        }

        // Find jane's account
        Account janeAccount = accountDAO.findByAccountNumber("100040005000").orElse(null);
        if (janeAccount != null && atmCardDAO.findByCardNumber("5555666677778888").isEmpty()) {
            AtmCard janeCard = AtmCard.builder()
                    .account(janeAccount)
                    .cardNumber("5555666677778888")
                    .pinHash(passwordEncoder.encode("4321"))
                    .expiryDate(LocalDate.now().plusYears(3))
                    .cvv("456")
                    .isBlocked(false)
                    .build();
            atmCardDAO.save(janeCard);
        }
    }
}
