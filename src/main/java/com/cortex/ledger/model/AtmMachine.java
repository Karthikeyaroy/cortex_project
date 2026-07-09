package com.cortex.ledger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Entity
@Table(name = "atm_machines")
public class AtmMachine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Column(name = "atm_code", unique = true, nullable = false, length = 20)
    private String atmCode; // e.g. ATM-MUM-001

    @Size(max = 255)
    @Column(name = "location", length = 255)
    private String location;

    @Size(max = 100)
    @Column(name = "branch_name", length = 100)
    private String branchName;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @NotNull
    @Column(name = "current_cash_balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal currentCashBalance = BigDecimal.ZERO;

    public AtmMachine() {}

    public AtmMachine(Long id, String atmCode, String location, String branchName, Boolean isActive, BigDecimal currentCashBalance) {
        this.id = id;
        this.atmCode = atmCode;
        this.location = location;
        this.branchName = branchName;
        this.isActive = isActive != null ? isActive : true;
        this.currentCashBalance = currentCashBalance != null ? currentCashBalance : BigDecimal.ZERO;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAtmCode() { return atmCode; }
    public void setAtmCode(String atmCode) { this.atmCode = atmCode; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public BigDecimal getCurrentCashBalance() { return currentCashBalance; }
    public void setCurrentCashBalance(BigDecimal currentCashBalance) { this.currentCashBalance = currentCashBalance; }

    // Builder
    public static AtmMachineBuilder builder() {
        return new AtmMachineBuilder();
    }

    public static class AtmMachineBuilder {
        private Long id;
        private String atmCode;
        private String location;
        private String branchName;
        private Boolean isActive = true;
        private BigDecimal currentCashBalance = BigDecimal.ZERO;

        public AtmMachineBuilder id(Long id) { this.id = id; return this; }
        public AtmMachineBuilder atmCode(String atmCode) { this.atmCode = atmCode; return this; }
        public AtmMachineBuilder location(String location) { this.location = location; return this; }
        public AtmMachineBuilder branchName(String branchName) { this.branchName = branchName; return this; }
        public AtmMachineBuilder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public AtmMachineBuilder currentCashBalance(BigDecimal currentCashBalance) { this.currentCashBalance = currentCashBalance; return this; }

        public AtmMachine build() {
            return new AtmMachine(id, atmCode, location, branchName, isActive, currentCashBalance);
        }
    }
}
