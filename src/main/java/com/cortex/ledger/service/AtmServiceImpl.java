package com.cortex.ledger.service;

import com.cortex.ledger.dao.*;
import com.cortex.ledger.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Transactional
public class AtmServiceImpl implements AtmService {

    private final AtmMachineDAO atmMachineDAO;
    private final AtmCardDAO atmCardDAO;
    private final AtmSessionDAO atmSessionDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    // Track failed PIN attempts in memory
    private final Map<String, Integer> failedPinAttempts = new ConcurrentHashMap<>();

    @Autowired
    public AtmServiceImpl(AtmMachineDAO atmMachineDAO,
                          AtmCardDAO atmCardDAO,
                          AtmSessionDAO atmSessionDAO,
                          AccountDAO accountDAO,
                          TransactionDAO transactionDAO,
                          PasswordEncoder passwordEncoder,
                          NotificationService notificationService) {
        this.atmMachineDAO = atmMachineDAO;
        this.atmCardDAO = atmCardDAO;
        this.atmSessionDAO = atmSessionDAO;
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AtmMachine> getActiveAtms() {
        return atmMachineDAO.findAllActive();
    }

    @Override
    public AtmSession authenticateCard(String cardNumber, String pin, Long atmId) {
        AtmMachine atm = atmMachineDAO.findById(atmId)
                .orElseThrow(() -> new IllegalArgumentException("ATM Machine not found."));

        if (!atm.getIsActive()) {
            throw new IllegalArgumentException("ATM Machine is currently inactive.");
        }

        AtmCard card = atmCardDAO.findByCardNumber(cardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Invalid card number."));

        if (card.getIsBlocked()) {
            // Log session as FAILED due to blocked card
            logSessionAttempt(atm, card, "FAILED");
            throw new IllegalArgumentException("This card has been blocked. Please contact branch.");
        }

        if (card.getExpiryDate().isBefore(LocalDate.now())) {
            // Log session as FAILED due to expired card
            logSessionAttempt(atm, card, "FAILED");
            throw new IllegalArgumentException("This card has expired.");
        }

        // Verify PIN
        if (!passwordEncoder.matches(pin, card.getPinHash())) {
            int attempts = failedPinAttempts.merge(cardNumber, 1, Integer::sum);
            if (attempts >= 3) {
                card.setIsBlocked(true);
                atmCardDAO.save(card);
                failedPinAttempts.remove(cardNumber);
                logSessionAttempt(atm, card, "FAILED");
                throw new IllegalArgumentException("Incorrect PIN. Card has been blocked due to 3 failed attempts.");
            }
            throw new IllegalArgumentException("Incorrect PIN. Attempt " + attempts + " of 3.");
        }

        // Authentication Success
        failedPinAttempts.remove(cardNumber);
        AtmSession session = AtmSession.builder()
                .atmMachine(atm)
                .atmCard(card)
                .status("SUCCESS")
                .build();

        return atmSessionDAO.save(session);
    }

    @Override
    public Transaction withdrawCash(Long sessionId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        AtmSession session = atmSessionDAO.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found."));

        if (!"SUCCESS".equals(session.getStatus()) || session.getSessionEnd() != null) {
            throw new IllegalArgumentException("Invalid or inactive ATM session.");
        }

        AtmMachine atm = session.getAtmMachine();
        if (atm.getCurrentCashBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("ATM machine has insufficient cash. Maximum available: ₹" + atm.getCurrentCashBalance());
        }

        AtmCard card = session.getAtmCard();
        Account account = card.getAccount();
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds in account.");
        }

        // Deduct balances
        account.setBalance(account.getBalance().subtract(amount));
        atm.setCurrentCashBalance(atm.getCurrentCashBalance().subtract(amount));

        accountDAO.save(account);
        atmMachineDAO.save(atm);

        Transaction transaction = Transaction.builder()
                .amount(amount)
                .description("ATM Withdrawal - " + atm.getAtmCode())
                .transactionType("WITHDRAWAL")
                .sourceAccount(account)
                .build();

        Transaction saved = transactionDAO.save(transaction);
        notificationService.sendNotification(account.getUser(), "ATM Withdrawal of ₹" + String.format("%.2f", amount) + " completed at terminal " + atm.getAtmCode());
        return saved;
    }

    @Override
    public void endSession(Long sessionId) {
        AtmSession session = atmSessionDAO.findById(sessionId).orElse(null);
        if (session != null && session.getSessionEnd() == null) {
            session.setSessionEnd(LocalDateTime.now());
            atmSessionDAO.save(session);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public AtmSession getSession(Long sessionId) {
        return atmSessionDAO.findById(sessionId).orElse(null);
    }

    @Override
    public AtmMachine replenishAtm(Long atmId, BigDecimal amount) {
        AtmMachine atm = atmMachineDAO.findById(atmId)
                .orElseThrow(() -> new IllegalArgumentException("ATM Terminal not found."));
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Replenishment amount must be greater than zero.");
        }
        atm.setCurrentCashBalance(atm.getCurrentCashBalance().add(amount));
        return atmMachineDAO.save(atm);
    }

    private void logSessionAttempt(AtmMachine atm, AtmCard card, String status) {
        AtmSession session = AtmSession.builder()
                .atmMachine(atm)
                .atmCard(card)
                .status(status)
                .sessionEnd(LocalDateTime.now())
                .build();
        atmSessionDAO.save(session);
    }
}
