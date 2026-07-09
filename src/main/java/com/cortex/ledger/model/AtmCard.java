package com.cortex.ledger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;

@Entity
@Table(name = "atm_cards")
public class AtmCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "account_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Account account;

    @NotBlank
    @Size(max = 16)
    @Column(name = "card_number", unique = true, nullable = false, length = 16)
    private String cardNumber;

    @NotBlank
    @Size(max = 255)
    @Column(name = "pin_hash", nullable = false, length = 255)
    private String pinHash;

    @NotNull
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "is_blocked")
    private Boolean isBlocked = false;

    @NotBlank
    @Size(max = 3)
    @Column(name = "cvv", nullable = false, length = 3)
    private String cvv;

    @Column(name = "freeze_comments", length = 500)
    private String freezeComments;

    public AtmCard() {}

    public AtmCard(Long id, Account account, String cardNumber, String pinHash, LocalDate expiryDate, Boolean isBlocked, String cvv, String freezeComments) {
        this.id = id;
        this.account = account;
        this.cardNumber = cardNumber;
        this.pinHash = pinHash;
        this.expiryDate = expiryDate;
        this.isBlocked = isBlocked != null ? isBlocked : false;
        this.cvv = cvv;
        this.freezeComments = freezeComments;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getPinHash() { return pinHash; }
    public void setPinHash(String pinHash) { this.pinHash = pinHash; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public Boolean getIsBlocked() { return isBlocked; }
    public void setIsBlocked(Boolean isBlocked) { this.isBlocked = isBlocked; }

    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }

    public String getFreezeComments() { return freezeComments; }
    public void setFreezeComments(String freezeComments) { this.freezeComments = freezeComments; }

    // Builder
    public static AtmCardBuilder builder() {
        return new AtmCardBuilder();
    }

    public static class AtmCardBuilder {
        private Long id;
        private Account account;
        private String cardNumber;
        private String pinHash;
        private LocalDate expiryDate;
        private Boolean isBlocked = false;
        private String cvv;
        private String freezeComments;

        public AtmCardBuilder id(Long id) { this.id = id; return this; }
        public AtmCardBuilder account(Account account) { this.account = account; return this; }
        public AtmCardBuilder cardNumber(String cardNumber) { this.cardNumber = cardNumber; return this; }
        public AtmCardBuilder pinHash(String pinHash) { this.pinHash = pinHash; return this; }
        public AtmCardBuilder expiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; return this; }
        public AtmCardBuilder isBlocked(Boolean isBlocked) { this.isBlocked = isBlocked; return this; }
        public AtmCardBuilder cvv(String cvv) { this.cvv = cvv; return this; }
        public AtmCardBuilder freezeComments(String freezeComments) { this.freezeComments = freezeComments; return this; }

        public AtmCard build() {
            return new AtmCard(id, account, cardNumber, pinHash, expiryDate, isBlocked, cvv, freezeComments);
        }
    }
}
