package com.cortex.ledger.controller;

import com.cortex.ledger.dao.AccountDAO;
import com.cortex.ledger.dao.AtmCardDAO;
import com.cortex.ledger.dao.CardRequestDAO;
import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.AtmCard;
import com.cortex.ledger.model.CardRequest;
import com.cortex.ledger.model.User;
import com.cortex.ledger.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/customer/cards")
@Transactional
public class CardManagementController {

    private final AtmCardDAO atmCardDAO;
    private final AccountDAO accountDAO;
    private final CardRequestDAO cardRequestDAO;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final Random random = new Random();

    @Autowired
    public CardManagementController(AtmCardDAO atmCardDAO,
                                    AccountDAO accountDAO,
                                    CardRequestDAO cardRequestDAO,
                                    UserService userService,
                                    PasswordEncoder passwordEncoder) {
        this.atmCardDAO = atmCardDAO;
        this.accountDAO = accountDAO;
        this.cardRequestDAO = cardRequestDAO;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<?> getCards(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        List<AtmCard> cards = atmCardDAO.findByUserId(user.getId());
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/requests")
    public ResponseEntity<?> getCardRequests(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        List<CardRequest> reqs = cardRequestDAO.findByUserId(user.getId());
        return ResponseEntity.ok(reqs);
    }

    @PostMapping("/toggle-freeze")
    public ResponseEntity<?> toggleFreeze(@RequestBody Map<String, Object> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        Long cardId = Long.valueOf(request.get("cardId").toString());
        String reason = request.get("reason") != null ? request.get("reason").toString() : "";
        AtmCard card = atmCardDAO.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found."));

        if (!card.getAccount().getUser().getId().equals(user.getId())) {
            return new ResponseEntity<>(Map.of("error", "Unauthorized access to card."), HttpStatus.FORBIDDEN);
        }

        card.setIsBlocked(!card.getIsBlocked());
        if (card.getIsBlocked()) {
            card.setFreezeComments(reason);
        } else {
            card.setFreezeComments(null);
        }
        AtmCard saved = atmCardDAO.save(card);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/change-pin")
    public ResponseEntity<?> changePin(@RequestBody Map<String, Object> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        Long cardId = Long.valueOf(request.get("cardId").toString());
        String newPin = request.get("newPin").toString();

        if (newPin == null || newPin.length() != 4 || !newPin.matches("\\d+")) {
            return new ResponseEntity<>(Map.of("error", "PIN must be a 4-digit numeric code."), HttpStatus.BAD_REQUEST);
        }

        AtmCard card = atmCardDAO.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found."));

        if (!card.getAccount().getUser().getId().equals(user.getId())) {
            return new ResponseEntity<>(Map.of("error", "Unauthorized access to card."), HttpStatus.FORBIDDEN);
        }

        card.setPinHash(passwordEncoder.encode(newPin));
        AtmCard saved = atmCardDAO.save(card);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/request")
    public ResponseEntity<?> requestCard(@RequestBody Map<String, Object> request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(Map.of("error", "User not found"), HttpStatus.NOT_FOUND);
        }

        Long accountId = Long.valueOf(request.get("accountId").toString());
        String comments = request.get("comments") != null ? request.get("comments").toString() : "";
        Account account = accountDAO.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));

        if (!account.getUser().getId().equals(user.getId())) {
            return new ResponseEntity<>(Map.of("error", "Unauthorized access to account."), HttpStatus.FORBIDDEN);
        }

        CardRequest cardReq = CardRequest.builder()
                .user(user)
                .account(account)
                .status("PENDING")
                .comments(comments)
                .build();

        CardRequest saved = cardRequestDAO.save(cardReq);
        return ResponseEntity.ok(saved);
    }
}
