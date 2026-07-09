package com.cortex.ledger.service;

import com.cortex.ledger.dao.AccountDAO;
import com.cortex.ledger.dao.LoanDAO;
import com.cortex.ledger.dao.TransactionDAO;
import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.Loan;
import com.cortex.ledger.model.Transaction;
import com.cortex.ledger.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
public class LoanServiceImpl implements LoanService {

    private final LoanDAO loanDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final NotificationService notificationService;

    @Autowired
    public LoanServiceImpl(LoanDAO loanDAO,
                           AccountDAO accountDAO,
                           TransactionDAO transactionDAO,
                           NotificationService notificationService) {
        this.loanDAO = loanDAO;
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
        this.notificationService = notificationService;
    }

    @Override
    public Loan applyForLoan(User user, String accountNumber, BigDecimal amount, Integer tenureMonths, String purpose) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Loan amount must be greater than zero.");
        }
        if (tenureMonths <= 0) {
            throw new IllegalArgumentException("Tenure months must be greater than zero.");
        }

        Account account = accountDAO.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Target account not found."));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Unauthorized access to account.");
        }

        // Fixed annual interest rate at 12% (1% monthly rate)
        BigDecimal annualRate = new BigDecimal("12.00");
        BigDecimal monthlyRate = new BigDecimal("0.01"); // r = 1%

        // Calculate Monthly EMI: P * r * (1+r)^n / ((1+r)^n - 1)
        double p = amount.doubleValue();
        double r = monthlyRate.doubleValue();
        double n = tenureMonths.doubleValue();
        double emiVal = (p * r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1);
        BigDecimal emi = new BigDecimal(emiVal).setScale(2, RoundingMode.HALF_UP);

        Loan loan = Loan.builder()
                .user(user)
                .account(account)
                .amount(amount)
                .interestRate(annualRate)
                .tenureMonths(tenureMonths)
                .monthlyEmi(emi)
                .purpose(purpose)
                .status("PENDING")
                .build();

        Loan saved = loanDAO.save(loan);
        notificationService.sendNotification(user, "Your loan request of ₹" + String.format("%.2f", amount) + " is submitted and pending review.");
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> getCustomerLoans(Long userId) {
        return loanDAO.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> getPendingLoans() {
        return loanDAO.findByStatus("PENDING");
    }

    @Override
    public Loan approveLoan(Long loanId) {
        Loan loan = loanDAO.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan request not found."));

        if (!"PENDING".equals(loan.getStatus())) {
            throw new IllegalArgumentException("This loan is already " + loan.getStatus().toLowerCase());
        }

        loan.setStatus("APPROVED");
        Loan saved = loanDAO.save(loan);

        // Credit to account
        Account account = loan.getAccount();
        account.setBalance(account.getBalance().add(loan.getAmount()));
        accountDAO.save(account);

        // Save transaction
        Transaction tx = Transaction.builder()
                .amount(loan.getAmount())
                .transactionType("DEPOSIT")
                .description("Loan Disbursed - ID: " + loan.getId() + " (" + loan.getPurpose() + ")")
                .targetAccount(account)
                .build();
        transactionDAO.save(tx);

        notificationService.sendNotification(loan.getUser(), "CONGRATS! Your loan request of ₹" + String.format("%.2f", loan.getAmount()) + " has been APPROVED and credited to account " + account.getAccountNumber() + ".");
        return saved;
    }

    @Override
    public Loan rejectLoan(Long loanId) {
        Loan loan = loanDAO.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan request not found."));

        if (!"PENDING".equals(loan.getStatus())) {
            throw new IllegalArgumentException("This loan is already " + loan.getStatus().toLowerCase());
        }

        loan.setStatus("REJECTED");
        Loan saved = loanDAO.save(loan);

        notificationService.sendNotification(loan.getUser(), "Sorry, your loan request of ₹" + String.format("%.2f", loan.getAmount()) + " has been REJECTED.");
        return saved;
    }
}
