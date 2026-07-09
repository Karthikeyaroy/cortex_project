package com.cortex.ledger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fixed_deposits")
public class FixedDeposit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @NotNull
    @Column(name = "deposit_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal depositAmount;

    @NotNull
    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate;

    @NotNull
    @Column(name = "tenure_months", nullable = false)
    private Integer tenureMonths;

    @NotNull
    @Column(name = "maturity_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal maturityAmount;

    @NotNull
    @Column(name = "maturity_date", nullable = false)
    private LocalDate maturityDate;

    @NotBlank
    @Column(name = "status", nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, MATURED

    @Column(name = "created_at", insertable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    public FixedDeposit() {}

    public FixedDeposit(Long id, Account account, BigDecimal depositAmount, BigDecimal interestRate, Integer tenureMonths, BigDecimal maturityAmount, LocalDate maturityDate, String status, LocalDateTime createdAt) {
        this.id = id;
        this.account = account;
        this.depositAmount = depositAmount;
        this.interestRate = interestRate;
        this.tenureMonths = tenureMonths;
        this.maturityAmount = maturityAmount;
        this.maturityDate = maturityDate;
        this.status = status != null ? status : "ACTIVE";
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public BigDecimal getDepositAmount() { return depositAmount; }
    public void setDepositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; }

    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }

    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }

    public BigDecimal getMaturityAmount() { return maturityAmount; }
    public void setMaturityAmount(BigDecimal maturityAmount) { this.maturityAmount = maturityAmount; }

    public LocalDate getMaturityDate() { return maturityDate; }
    public void setMaturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Builder pattern
    public static FixedDepositBuilder builder() {
        return new FixedDepositBuilder();
    }

    public static class FixedDepositBuilder {
        private Long id;
        private Account account;
        private BigDecimal depositAmount;
        private BigDecimal interestRate;
        private Integer tenureMonths;
        private BigDecimal maturityAmount;
        private LocalDate maturityDate;
        private String status = "ACTIVE";
        private LocalDateTime createdAt;

        public FixedDepositBuilder id(Long id) { this.id = id; return this; }
        public FixedDepositBuilder account(Account account) { this.account = account; return this; }
        public FixedDepositBuilder depositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; return this; }
        public FixedDepositBuilder interestRate(BigDecimal interestRate) { this.interestRate = interestRate; return this; }
        public FixedDepositBuilder tenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; return this; }
        public FixedDepositBuilder maturityAmount(BigDecimal maturityAmount) { this.maturityAmount = maturityAmount; return this; }
        public FixedDepositBuilder maturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; return this; }
        public FixedDepositBuilder status(String status) { this.status = status; return this; }
        public FixedDepositBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public FixedDeposit build() {
            return new FixedDeposit(id, account, depositAmount, interestRate, tenureMonths, maturityAmount, maturityDate, status, createdAt);
        }
    }
}
