package com.cortex.ledger.service;

import com.cortex.ledger.dao.AccountDAO;
import com.cortex.ledger.dao.FixedDepositDAO;
import com.cortex.ledger.dao.TransactionDAO;
import com.cortex.ledger.model.Account;
import com.cortex.ledger.model.FixedDeposit;
import com.cortex.ledger.model.Transaction;
import com.cortex.ledger.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class FixedDepositServiceImpl implements FixedDepositService {

    private final FixedDepositDAO fixedDepositDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final NotificationService notificationService;

    @Autowired
    public FixedDepositServiceImpl(FixedDepositDAO fixedDepositDAO,
                                   AccountDAO accountDAO,
                                   TransactionDAO transactionDAO,
                                   NotificationService notificationService) {
        this.fixedDepositDAO = fixedDepositDAO;
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
        this.notificationService = notificationService;
    }

    @Override
    public FixedDeposit createFD(User user, String accountNumber, BigDecimal depositAmount, Integer tenureMonths) {
        if (depositAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        if (tenureMonths <= 0) {
            throw new IllegalArgumentException("Tenure months must be greater than zero.");
        }

        Account account = accountDAO.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Source account not found."));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Unauthorized access to account.");
        }

        if (account.getBalance().compareTo(depositAmount) < 0) {
            throw new IllegalArgumentException("Insufficient funds in account to open Fixed Deposit.");
        }

        // Determine interest rate
        BigDecimal interestRate;
        if (tenureMonths <= 6) {
            interestRate = new BigDecimal("5.50");
        } else if (tenureMonths <= 12) {
            interestRate = new BigDecimal("6.50");
        } else if (tenureMonths <= 24) {
            interestRate = new BigDecimal("7.10");
        } else {
            interestRate = new BigDecimal("7.50");
        }

        // Calculate maturity amount: P * (1 + R / 1200)^n
        double p = depositAmount.doubleValue();
        double r = interestRate.doubleValue();
        double n = tenureMonths.doubleValue();
        double maturityVal = p * Math.pow(1 + (r / 1200.0), n);
        BigDecimal maturityAmount = new BigDecimal(maturityVal).setScale(2, RoundingMode.HALF_UP);

        // Deduct from account balance
        account.setBalance(account.getBalance().subtract(depositAmount));
        accountDAO.save(account);

        // Save locking transaction
        Transaction tx = Transaction.builder()
                .amount(depositAmount)
                .transactionType("WITHDRAWAL")
                .description("Opened Fixed Deposit - Principal Locked")
                .sourceAccount(account)
                .build();
        transactionDAO.save(tx);

        LocalDate maturityDate = LocalDate.now().plusMonths(tenureMonths);

        FixedDeposit fd = FixedDeposit.builder()
                .account(account)
                .depositAmount(depositAmount)
                .interestRate(interestRate)
                .tenureMonths(tenureMonths)
                .maturityAmount(maturityAmount)
                .maturityDate(maturityDate)
                .status("ACTIVE")
                .build();

        FixedDeposit saved = fixedDepositDAO.save(fd);
        notificationService.sendNotification(user, "Successfully opened Fixed Deposit of ₹" + String.format("%.2f", depositAmount) + " locked until " + maturityDate);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FixedDeposit> getCustomerFDs(Long userId) {
        return fixedDepositDAO.findByUserId(userId);
    }

    @Override
    public FixedDeposit liquidateFD(Long fdId, User user) {
        FixedDeposit fd = fixedDepositDAO.findById(fdId)
                .orElseThrow(() -> new IllegalArgumentException("Fixed Deposit record not found."));

        if (!fd.getAccount().getUser().getId().equals(user.getId())) {
            throw new SecurityException("Unauthorized access to Fixed Deposit.");
        }

        if (!"ACTIVE".equals(fd.getStatus())) {
            throw new IllegalArgumentException("This Fixed Deposit is already " + fd.getStatus().toLowerCase());
        }

        fd.setStatus("MATURED");
        FixedDeposit saved = fixedDepositDAO.save(fd);

        // Refund maturity amount back to savings/current account
        Account account = fd.getAccount();
        account.setBalance(account.getBalance().add(fd.getMaturityAmount()));
        accountDAO.save(account);

        // Save transaction
        Transaction tx = Transaction.builder()
                .amount(fd.getMaturityAmount())
                .transactionType("DEPOSIT")
                .description("FD Liquidated - Yield Release (FD-" + fd.getId() + ")")
                .targetAccount(account)
                .build();
        transactionDAO.save(tx);

        notificationService.sendNotification(user, "Fixed Deposit claimed successfully! ₹" + String.format("%.2f", fd.getMaturityAmount()) + " credited back to account " + account.getAccountNumber());
        return saved;
    }
}
