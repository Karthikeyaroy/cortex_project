package com.cortex.ledger;

import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.Transaction;
import com.cortex.ledger.model.User;
import com.cortex.ledger.service.AccountService;
import com.cortex.ledger.service.TransactionService;
import com.cortex.ledger.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CortexLedgerApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Test
    void contextLoads() {
        assertNotNull(userService);
        assertNotNull(accountService);
        assertNotNull(transactionService);
    }

    @Test
    @Transactional
    void testUserRegistrationAndAccountFlow() {
        // 1. Register User
        User testUser = User.builder()
                .firstName("Test")
                .lastName("User")
                .email("test.user@cortex.com")
                .password("password123")
                .build();
        User registered = userService.register(testUser);
        assertNotNull(registered.getId());
        assertEquals("test.user@cortex.com", registered.getEmail());

        // 2. Open Savings Account
        Account savings = accountService.createAccount(registered, "SAVINGS");
        assertNotNull(savings.getId());
        assertEquals("SAVINGS", savings.getAccountType());
        assertEquals(BigDecimal.ZERO, savings.getBalance());

        // 3. Open Current Account
        Account current = accountService.createAccount(registered, "CURRENT");
        assertNotNull(current.getId());
        assertEquals("CURRENT", current.getAccountType());

        // 4. Deposit into Savings
        Transaction depTx = transactionService.deposit(savings.getAccountNumber(), new BigDecimal("1000.00"), "Initial Deposit");
        assertNotNull(depTx.getId());
        
        // Refresh account details
        Account updatedSavings = accountService.findByAccountNumber(savings.getAccountNumber()).orElseThrow();
        assertEquals(new BigDecimal("1000.00"), updatedSavings.getBalance());

        // 5. Transfer from Savings to Current
        Transaction transTx = transactionService.transfer(
                savings.getAccountNumber(), 
                current.getAccountNumber(), 
                new BigDecimal("400.00"), 
                "Transfer for current account"
        );
        assertNotNull(transTx.getId());

        // Verify balances
        Account finalSavings = accountService.findByAccountNumber(savings.getAccountNumber()).orElseThrow();
        Account finalCurrent = accountService.findByAccountNumber(current.getAccountNumber()).orElseThrow();

        assertEquals(new BigDecimal("600.00"), finalSavings.getBalance());
        assertEquals(new BigDecimal("400.00"), finalCurrent.getBalance());

        // 6. Test rollback - Transfer too much (insufficient funds)
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            transactionService.transfer(
                    savings.getAccountNumber(),
                    current.getAccountNumber(),
                    new BigDecimal("1000.00"),
                    "Overdraft attempt"
            );
        });
        
        assertTrue(exception.getMessage().contains("Insufficient funds"));

        // Verify balances did not change (rollbacked successfully)
        Account checkSavings = accountService.findByAccountNumber(savings.getAccountNumber()).orElseThrow();
        assertEquals(new BigDecimal("600.00"), checkSavings.getBalance());
    }
}
