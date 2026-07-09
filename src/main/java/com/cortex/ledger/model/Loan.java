package com.cortex.ledger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @NotNull
    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate;

    @NotNull
    @Column(name = "tenure_months", nullable = false)
    private Integer tenureMonths;

    @NotNull
    @Column(name = "monthly_emi", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyEmi;

    @NotBlank
    @Column(name = "purpose", nullable = false, length = 255)
    private String purpose;

    @NotBlank
    @Column(name = "status", nullable = false, length = 20)
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    @Column(name = "created_at", insertable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    public Loan() {}

    public Loan(Long id, User user, Account account, BigDecimal amount, BigDecimal interestRate, Integer tenureMonths, BigDecimal monthlyEmi, String purpose, String status, LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.account = account;
        this.amount = amount;
        this.interestRate = interestRate;
        this.tenureMonths = tenureMonths;
        this.monthlyEmi = monthlyEmi;
        this.purpose = purpose;
        this.status = status != null ? status : "PENDING";
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }

    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }

    public BigDecimal getMonthlyEmi() { return monthlyEmi; }
    public void setMonthlyEmi(BigDecimal monthlyEmi) { this.monthlyEmi = monthlyEmi; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Builder pattern
    public static LoanBuilder builder() {
        return new LoanBuilder();
    }

    public static class LoanBuilder {
        private Long id;
        private User user;
        private Account account;
        private BigDecimal amount;
        private BigDecimal interestRate;
        private Integer tenureMonths;
        private BigDecimal monthlyEmi;
        private String purpose;
        private String status = "PENDING";
        private LocalDateTime createdAt;

        public LoanBuilder id(Long id) { this.id = id; return this; }
        public LoanBuilder user(User user) { this.user = user; return this; }
        public LoanBuilder account(Account account) { this.account = account; return this; }
        public LoanBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public LoanBuilder interestRate(BigDecimal interestRate) { this.interestRate = interestRate; return this; }
        public LoanBuilder tenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; return this; }
        public LoanBuilder monthlyEmi(BigDecimal monthlyEmi) { this.monthlyEmi = monthlyEmi; return this; }
        public LoanBuilder purpose(String purpose) { this.purpose = purpose; return this; }
        public LoanBuilder status(String status) { this.status = status; return this; }
        public LoanBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public Loan build() {
            return new Loan(id, user, account, amount, interestRate, tenureMonths, monthlyEmi, purpose, status, createdAt);
        }
    }
}
