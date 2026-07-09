package com.cortex.ledger.controller;

import com.cortex.ledger.model.AtmMachine;
import com.cortex.ledger.model.AtmSession;
import com.cortex.ledger.model.Transaction;
import com.cortex.ledger.service.AtmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/atm")
public class AtmController {

    private final AtmService atmService;

    @Autowired
    public AtmController(AtmService atmService) {
        this.atmService = atmService;
    }

    @GetMapping("/machines")
    public ResponseEntity<List<AtmMachine>> getMachines() {
        return ResponseEntity.ok(atmService.getActiveAtms());
    }

    @PostMapping("/auth")
    public ResponseEntity<?> authenticateCard(@RequestBody Map<String, Object> request) {
        String cardNumber = (String) request.get("cardNumber");
        String pin = (String) request.get("pin");
        Long atmId = Long.valueOf(request.get("atmId").toString());

        try {
            AtmSession session = atmService.authenticateCard(cardNumber, pin, atmId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "ATM Card authenticated successfully");
            response.put("sessionId", session.getId());
            response.put("status", session.getStatus());
            response.put("atmCode", session.getAtmMachine().getAtmCode());
            response.put("cardNumber", "**** **** **** " + cardNumber.substring(cardNumber.length() - 4));
            response.put("accountOwner", session.getAtmCard().getAccount().getUser().getFirstName() + " " + session.getAtmCard().getAccount().getUser().getLastName());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.UNAUTHORIZED);
        }
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<?> getSessionInfo(@PathVariable Long sessionId) {
        AtmSession session = atmService.getSession(sessionId);
        if (session == null || !"SUCCESS".equals(session.getStatus()) || session.getSessionEnd() != null) {
            return new ResponseEntity<>(Map.of("error", "Active session not found"), HttpStatus.UNAUTHORIZED);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", session.getId());
        response.put("atmCode", session.getAtmMachine().getAtmCode());
        response.put("accountNumber", session.getAtmCard().getAccount().getAccountNumber());
        response.put("accountType", session.getAtmCard().getAccount().getAccountType());
        response.put("balance", session.getAtmCard().getAccount().getBalance());
        response.put("accountOwner", session.getAtmCard().getAccount().getUser().getFirstName() + " " + session.getAtmCard().getAccount().getUser().getLastName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody Map<String, Object> request) {
        Long sessionId = Long.valueOf(request.get("sessionId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());

        try {
            Transaction tx = atmService.withdrawCash(sessionId, amount);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Cash dispensed successfully");
            response.put("transactionId", tx.getId());
            response.put("amount", tx.getAmount());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, Object> request) {
        Long sessionId = Long.valueOf(request.get("sessionId").toString());
        atmService.endSession(sessionId);
        return ResponseEntity.ok(Map.of("message", "ATM Session ended successfully"));
    }
}
