package com.cortex.ledger.controller;

import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.Transaction;
import com.cortex.ledger.model.User;
import com.cortex.ledger.service.AccountService;
import com.cortex.ledger.service.TransactionService;
import com.cortex.ledger.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final AccountService accountService;
    private final UserService userService;

    @Autowired
    public TransactionController(TransactionService transactionService,
                                 AccountService accountService,
                                 UserService userService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
        this.userService = userService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestBody Map<String, Object> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        String accountNumber = (String) request.get("accountNumber");
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String description = (String) request.get("description");

        try {
            // Check ownership for depositing (optional, but let's check it for safety or allow public deposits)
            Account account = accountService.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new IllegalArgumentException("Account not found."));
            
            if (!account.getUser().getId().equals(user.getId())) {
                return new ResponseEntity<>(Map.of("error", "Access denied. You do not own this account."), HttpStatus.FORBIDDEN);
            }

            Transaction tx = transactionService.deposit(accountNumber, amount, description);
            return ResponseEntity.ok(tx);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody Map<String, Object> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        String accountNumber = (String) request.get("accountNumber");
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String description = (String) request.get("description");

        try {
            // Check ownership
            Account account = accountService.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new IllegalArgumentException("Account not found."));

            if (!account.getUser().getId().equals(user.getId())) {
                return new ResponseEntity<>(Map.of("error", "Access denied. You do not own this account."), HttpStatus.FORBIDDEN);
            }

            Transaction tx = transactionService.withdraw(accountNumber, amount, description);
            return ResponseEntity.ok(tx);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody Map<String, Object> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        String sourceAccountNumber = (String) request.get("sourceAccountNumber");
        String targetAccountNumber = (String) request.get("targetAccountNumber");
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String description = (String) request.get("description");

        try {
            // Check ownership of the source account
            Account sourceAccount = accountService.findByAccountNumber(sourceAccountNumber)
                    .orElseThrow(() -> new IllegalArgumentException("Source account not found."));

            if (!sourceAccount.getUser().getId().equals(user.getId())) {
                return new ResponseEntity<>(Map.of("error", "Access denied. You do not own the source account."), HttpStatus.FORBIDDEN);
            }

            Transaction tx = transactionService.transfer(sourceAccountNumber, targetAccountNumber, amount, description);
            return ResponseEntity.ok(tx);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/recent")
    public ResponseEntity<?> getRecent(Authentication authentication, @RequestParam(defaultValue = "10") int limit) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        List<Transaction> transactions = transactionService.getRecentTransactions(user.getId(), limit);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/statement")
    public ResponseEntity<?> getStatement(
            @RequestParam String accountNumber,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String type,
            Authentication authentication) {
        
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        Account account = accountService.findByAccountNumber(accountNumber).orElse(null);
        if (account == null) {
            return new ResponseEntity<>(Map.of("error", "Account not found"), HttpStatus.NOT_FOUND);
        }

        if (!account.getUser().getId().equals(user.getId())) {
            return new ResponseEntity<>(Map.of("error", "Access denied. You do not own this account."), HttpStatus.FORBIDDEN);
        }

        java.time.LocalDateTime start = null;
        java.time.LocalDateTime end = null;
        try {
            if (startDate != null && !startDate.trim().isEmpty()) {
                start = java.time.LocalDate.parse(startDate).atStartOfDay();
            }
            if (endDate != null && !endDate.trim().isEmpty()) {
                end = java.time.LocalDate.parse(endDate).atTime(23, 59, 59, 999999);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "Invalid date format. Expected yyyy-MM-dd"), HttpStatus.BAD_REQUEST);
        }

        List<Transaction> transactions = transactionService.getFilteredTransactions(account.getId(), start, end, type);
        return ResponseEntity.ok(transactions);
    }
}
