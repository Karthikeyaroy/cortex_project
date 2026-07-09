package com.cortex.ledger.controller;

import com.cortex.ledger.model.Loan;
import com.cortex.ledger.model.User;
import com.cortex.ledger.service.LoanService;
import com.cortex.ledger.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer/loans")
public class LoanController {

    private final LoanService loanService;
    private final UserService userService;

    @Autowired
    public LoanController(LoanService loanService, UserService userService) {
        this.loanService = loanService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<?> getLoans(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        List<Loan> list = loanService.getCustomerLoans(user.getId());
        return ResponseEntity.ok(list);
    }

    @PostMapping
    public ResponseEntity<?> applyLoan(@RequestBody Map<String, Object> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        String accountNumber = request.get("accountNumber").toString();
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        Integer tenureMonths = Integer.valueOf(request.get("tenureMonths").toString());
        String purpose = request.get("purpose").toString();

        try {
            Loan loan = loanService.applyForLoan(user, accountNumber, amount, tenureMonths, purpose);
            return ResponseEntity.ok(loan);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }
}
