package com.cortex.ledger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Size(max = 255)
    @Column(name = "description", length = 255)
    private String description;

    @NotNull
    @Size(max = 20)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private String transactionType; // e.g. TRANSFER, DEPOSIT, WITHDRAWAL

    @Column(name = "timestamp", insertable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime timestamp;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_account_id")
    private Account sourceAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "target_account_id")
    private Account targetAccount;

    public Transaction() {}

    public Transaction(Long id, BigDecimal amount, String description, String transactionType, LocalDateTime timestamp, Account sourceAccount, Account targetAccount) {
        this.id = id;
        this.amount = amount;
        this.description = description;
        this.transactionType = transactionType;
        this.timestamp = timestamp;
        this.sourceAccount = sourceAccount;
        this.targetAccount = targetAccount;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Account getSourceAccount() { return sourceAccount; }
    public void setSourceAccount(Account sourceAccount) { this.sourceAccount = sourceAccount; }

    public Account getTargetAccount() { return targetAccount; }
    public void setTargetAccount(Account targetAccount) { this.targetAccount = targetAccount; }

    // Builder
    public static TransactionBuilder builder() {
        return new TransactionBuilder();
    }

    public static class TransactionBuilder {
        private Long id;
        private BigDecimal amount;
        private String description;
        private String transactionType;
        private LocalDateTime timestamp;
        private Account sourceAccount;
        private Account targetAccount;

        public TransactionBuilder id(Long id) { this.id = id; return this; }
        public TransactionBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public TransactionBuilder description(String description) { this.description = description; return this; }
        public TransactionBuilder transactionType(String transactionType) { this.transactionType = transactionType; return this; }
        public TransactionBuilder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }
        public TransactionBuilder sourceAccount(Account sourceAccount) { this.sourceAccount = sourceAccount; return this; }
        public TransactionBuilder targetAccount(Account targetAccount) { this.targetAccount = targetAccount; return this; }

        public Transaction build() {
            return new Transaction(id, amount, description, transactionType, timestamp, sourceAccount, targetAccount);
        }
    }
}
