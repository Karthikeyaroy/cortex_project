package com.cortex.ledger.controller;

import com.cortex.ledger.dao.AccountDAO;
import com.cortex.ledger.dao.AtmCardDAO;
import com.cortex.ledger.dao.CardRequestDAO;
import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.AtmCard;
import com.cortex.ledger.model.CardRequest;
import com.cortex.ledger.model.Loan;
import com.cortex.ledger.model.Transaction;
import com.cortex.ledger.model.AtmMachine;
import com.cortex.ledger.model.User;
import com.cortex.ledger.service.AtmService;
import com.cortex.ledger.service.LoanService;
import com.cortex.ledger.service.TransactionService;
import com.cortex.ledger.service.UserService;
import com.cortex.ledger.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/admin")
@Transactional
public class AdminController {

    private final AccountDAO accountDAO;
    private final TransactionService transactionService;
    private final LoanService loanService;
    private final AtmService atmService;
    private final UserService userService;
    private final CardRequestDAO cardRequestDAO;
    private final AtmCardDAO atmCardDAO;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;
    private final Random random = new Random();

    @Autowired
    public AdminController(AccountDAO accountDAO,
                           TransactionService transactionService,
                           LoanService loanService,
                           AtmService atmService,
                           UserService userService,
                           CardRequestDAO cardRequestDAO,
                           AtmCardDAO atmCardDAO,
                           NotificationService notificationService,
                           PasswordEncoder passwordEncoder) {
        this.accountDAO = accountDAO;
        this.transactionService = transactionService;
        this.loanService = loanService;
        this.atmService = atmService;
        this.userService = userService;
        this.cardRequestDAO = cardRequestDAO;
        this.atmCardDAO = atmCardDAO;
        this.notificationService = notificationService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @PostMapping("/users/{id}/toggle-status")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        boolean active = Boolean.parseBoolean(request.get("active").toString());
        try {
            User user = userService.setUserActiveStatus(id, active);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/cards/requests/pending")
    public ResponseEntity<?> getPendingCardRequests() {
        List<CardRequest> reqs = cardRequestDAO.findByStatus("PENDING");
        return ResponseEntity.ok(reqs);
    }

    @PostMapping("/cards/requests/{id}/approve")
    public ResponseEntity<?> approveCardRequest(@PathVariable Long id) {
        try {
            CardRequest cardReq = cardRequestDAO.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Card request not found."));

            if (!"PENDING".equals(cardReq.getStatus())) {
                throw new IllegalArgumentException("This request is already " + cardReq.getStatus().toLowerCase());
            }

            // Generate unique 16-digit card number
            String cardNumber;
            do {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < 16; i++) {
                    sb.append(random.nextInt(10));
                }
                cardNumber = sb.toString();
            } while (atmCardDAO.findByCardNumber(cardNumber).isPresent());

            // Generate 3-digit CVV
            int cvvVal = 100 + random.nextInt(900);
            String cvv = String.valueOf(cvvVal);

            LocalDate expiry = LocalDate.now().plusYears(5);

            AtmCard card = AtmCard.builder()
                    .account(cardReq.getAccount())
                    .cardNumber(cardNumber)
                    .cvv(cvv)
                    .expiryDate(expiry)
                    .isBlocked(false)
                    .pinHash(passwordEncoder.encode("1234")) // default PIN is 1234
                    .build();

            AtmCard savedCard = atmCardDAO.save(card);

            cardReq.setStatus("APPROVED");
            cardRequestDAO.save(cardReq);

            notificationService.sendNotification(cardReq.getUser(), "CONGRATS! Your Debit/ATM card request for account " 
                    + cardReq.getAccount().getAccountNumber() + " has been APPROVED. Card Number: " + cardNumber);

            return ResponseEntity.ok(savedCard);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/cards/requests/{id}/reject")
    public ResponseEntity<?> rejectCardRequest(@PathVariable Long id) {
        try {
            CardRequest cardReq = cardRequestDAO.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Card request not found."));

            if (!"PENDING".equals(cardReq.getStatus())) {
                throw new IllegalArgumentException("This request is already " + cardReq.getStatus().toLowerCase());
            }

            cardReq.setStatus("REJECTED");
            cardRequestDAO.save(cardReq);

            notificationService.sendNotification(cardReq.getUser(), "Sorry, your Debit/ATM card request for account " 
                    + cardReq.getAccount().getAccountNumber() + " has been REJECTED.");

            return ResponseEntity.ok(cardReq);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/cards/frozen")
    public ResponseEntity<?> getFrozenCards() {
        List<AtmCard> frozen = atmCardDAO.findBlockedCards();
        return ResponseEntity.ok(frozen);
    }

    @GetMapping("/accounts/{accountNumber}")
    public ResponseEntity<?> checkBalance(@PathVariable String accountNumber) {
        Account account = accountDAO.findByAccountNumber(accountNumber).orElse(null);
        if (account == null) {
            return new ResponseEntity<>(Map.of("error", "Account not found with number " + accountNumber), HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(account);
    }

    @PostMapping("/transactions/deposit")
    public ResponseEntity<?> deposit(@RequestBody Map<String, Object> request) {
        String accountNumber = request.get("accountNumber").toString();
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String description = request.get("description") != null ? request.get("description").toString() : "Admin Cash Deposit";

        try {
            Transaction tx = transactionService.deposit(accountNumber, amount, description);
            return ResponseEntity.ok(tx);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/transactions/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody Map<String, Object> request) {
        String accountNumber = request.get("accountNumber").toString();
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String description = request.get("description") != null ? request.get("description").toString() : "Admin Cash Withdrawal";

        try {
            Transaction tx = transactionService.withdraw(accountNumber, amount, description);
            return ResponseEntity.ok(tx);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/loans/pending")
    public ResponseEntity<?> getPendingLoans() {
        List<Loan> list = loanService.getPendingLoans();
        return ResponseEntity.ok(list);
    }

    @PostMapping("/loans/{id}/approve")
    public ResponseEntity<?> approveLoan(@PathVariable Long id) {
        try {
            Loan loan = loanService.approveLoan(id);
            return ResponseEntity.ok(loan);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/loans/{id}/reject")
    public ResponseEntity<?> rejectLoan(@PathVariable Long id) {
        try {
            Loan loan = loanService.rejectLoan(id);
            return ResponseEntity.ok(loan);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/atms")
    public ResponseEntity<?> getAtms() {
        List<AtmMachine> active = atmService.getActiveAtms();
        return ResponseEntity.ok(active);
    }

    @PostMapping("/atms/{id}/replenish")
    public ResponseEntity<?> replenishAtm(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        try {
            AtmMachine atm = atmService.replenishAtm(id, amount);
            return ResponseEntity.ok(atm);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }
}
