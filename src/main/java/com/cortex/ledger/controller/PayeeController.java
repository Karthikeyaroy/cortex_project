package com.cortex.ledger.controller;

import com.cortex.ledger.model.Payee;
import com.cortex.ledger.model.User;
import com.cortex.ledger.service.PayeeService;
import com.cortex.ledger.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer/payees")
public class PayeeController {

    private final PayeeService payeeService;
    private final UserService userService;

    @Autowired
    public PayeeController(PayeeService payeeService, UserService userService) {
        this.payeeService = payeeService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<?> getPayees(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        List<Payee> list = payeeService.getPayees(user.getId());
        return ResponseEntity.ok(list);
    }

    @PostMapping
    public ResponseEntity<?> addPayee(@RequestBody Map<String, String> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        String name = request.get("payeeName");
        String accountNumber = request.get("payeeAccountNumber");

        try {
            Payee payee = payeeService.addPayee(user, name, accountNumber);
            return ResponseEntity.ok(payee);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePayee(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        try {
            payeeService.deletePayee(id, user.getId());
            return ResponseEntity.ok(Map.of("message", "Payee deleted successfully"));
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }
}
