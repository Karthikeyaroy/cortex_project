package com.cortex.ledger.controller;

import com.cortex.ledger.model.FixedDeposit;
import com.cortex.ledger.model.User;
import com.cortex.ledger.service.FixedDepositService;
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
@RequestMapping("/api/customer/fd")
public class FixedDepositController {

    private final FixedDepositService fixedDepositService;
    private final UserService userService;

    @Autowired
    public FixedDepositController(FixedDepositService fixedDepositService, UserService userService) {
        this.fixedDepositService = fixedDepositService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<?> getFDs(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        List<FixedDeposit> list = fixedDepositService.getCustomerFDs(user.getId());
        return ResponseEntity.ok(list);
    }

    @PostMapping("/create")
    public ResponseEntity<?> createFD(@RequestBody Map<String, Object> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        String accountNumber = request.get("accountNumber").toString();
        BigDecimal depositAmount = new BigDecimal(request.get("depositAmount").toString());
        Integer tenureMonths = Integer.valueOf(request.get("tenureMonths").toString());

        try {
            FixedDeposit fd = fixedDepositService.createFD(user, accountNumber, depositAmount, tenureMonths);
            return ResponseEntity.ok(fd);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/{id}/claim")
    public ResponseEntity<?> claimFD(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        try {
            FixedDeposit fd = fixedDepositService.liquidateFD(id, user);
            return ResponseEntity.ok(fd);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }
}
