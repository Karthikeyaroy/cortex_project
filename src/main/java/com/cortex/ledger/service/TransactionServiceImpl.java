package com.cortex.ledger.service;

import com.cortex.ledger.dao.AccountDAO;
import com.cortex.ledger.dao.TransactionDAO;
import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final NotificationService notificationService;

    @Autowired
    public TransactionServiceImpl(AccountDAO accountDAO,
                                  TransactionDAO transactionDAO,
                                  NotificationService notificationService) {
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
        this.notificationService = notificationService;
    }

    @Override
    public Transaction deposit(String accountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }

        Account account = accountDAO.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));

        account.setBalance(account.getBalance().add(amount));
        accountDAO.save(account);

        Transaction transaction = Transaction.builder()
                .amount(amount)
                .description(description)
                .transactionType("DEPOSIT")
                .targetAccount(account)
                .build();

        Transaction saved = transactionDAO.save(transaction);
        notificationService.sendNotification(account.getUser(), "Deposit of ₹" + String.format("%.2f", amount) + " credited to account " + accountNumber);
        return saved;
    }

    @Override
    public Transaction withdraw(String accountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        Account account = accountDAO.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds. Balance cannot fall below 0.00.");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountDAO.save(account);

        Transaction transaction = Transaction.builder()
                .amount(amount)
                .description(description)
                .transactionType("WITHDRAWAL")
                .sourceAccount(account)
                .build();

        Transaction saved = transactionDAO.save(transaction);
        notificationService.sendNotification(account.getUser(), "Withdrawal of ₹" + String.format("%.2f", amount) + " debited from account " + accountNumber);
        return saved;
    }

    @Override
    public Transaction transfer(String sourceAccountNumber, String targetAccountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }

        if (sourceAccountNumber.equals(targetAccountNumber)) {
            throw new IllegalArgumentException("Source and target accounts must be different.");
        }

        Account sourceAccount = accountDAO.findByAccountNumber(sourceAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Source account not found: " + sourceAccountNumber));

        Account targetAccount = accountDAO.findByAccountNumber(targetAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Target account not found: " + targetAccountNumber));

        if (sourceAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds. Balance cannot fall below 0.00.");
        }

        // Perform balances updates
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(amount));
        targetAccount.setBalance(targetAccount.getBalance().add(amount));

        accountDAO.save(sourceAccount);
        accountDAO.save(targetAccount);

        Transaction transaction = Transaction.builder()
                .amount(amount)
                .description(description)
                .transactionType("TRANSFER")
                .sourceAccount(sourceAccount)
                .targetAccount(targetAccount)
                .build();

        Transaction saved = transactionDAO.save(transaction);
        
        // Notify source user
        notificationService.sendNotification(sourceAccount.getUser(), "Transferred ₹" + String.format("%.2f", amount) + " to account " + targetAccountNumber);
        // Notify target user
        notificationService.sendNotification(targetAccount.getUser(), "Received ₹" + String.format("%.2f", amount) + " from account " + sourceAccountNumber);

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getRecentTransactions(Long userId, int limit) {
        return transactionDAO.findRecentByUserId(userId, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getFilteredTransactions(Long accountId, java.time.LocalDateTime start, java.time.LocalDateTime end, String type) {
        return transactionDAO.findFiltered(accountId, start, end, type);
    }
}
