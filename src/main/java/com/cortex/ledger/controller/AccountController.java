package com.cortex.ledger.controller;

import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.User;
import com.cortex.ledger.service.AccountService;
import com.cortex.ledger.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer/accounts")
public class AccountController {

    private final AccountService accountService;
    private final UserService userService;

    @Autowired
    public AccountController(AccountService accountService, UserService userService) {
        this.accountService = accountService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<?> getCustomerAccounts(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        List<Account> accounts = accountService.findByUserId(user.getId());
        return ResponseEntity.ok(accounts);
    }

    @PostMapping
    public ResponseEntity<?> openAccount(@RequestBody Map<String, String> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        String accountType = request.get("accountType");
        if (accountType == null || accountType.trim().isEmpty()) {
            return new ResponseEntity<>(Map.of("error", "Account type is required"), HttpStatus.BAD_REQUEST);
        }

        try {
            Account account = accountService.createAccount(user, accountType);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Account opened successfully");
            response.put("accountNumber", account.getAccountNumber());
            response.put("accountType", account.getAccountType());
            response.put("balance", account.getBalance());
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }
}
