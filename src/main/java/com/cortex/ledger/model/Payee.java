package com.cortex.ledger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "payees")
public class Payee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank
    @Size(max = 100)
    @Column(name = "payee_name", nullable = false, length = 100)
    private String payeeName;

    @NotBlank
    @Size(max = 20)
    @Column(name = "payee_account_number", nullable = false, length = 20)
    private String payeeAccountNumber;

    public Payee() {}

    public Payee(Long id, User user, String payeeName, String payeeAccountNumber) {
        this.id = id;
        this.user = user;
        this.payeeName = payeeName;
        this.payeeAccountNumber = payeeAccountNumber;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getPayeeName() { return payeeName; }
    public void setPayeeName(String payeeName) { this.payeeName = payeeName; }

    public String getPayeeAccountNumber() { return payeeAccountNumber; }
    public void setPayeeAccountNumber(String payeeAccountNumber) { this.payeeAccountNumber = payeeAccountNumber; }

    // Builder pattern
    public static PayeeBuilder builder() {
        return new PayeeBuilder();
    }

    public static class PayeeBuilder {
        private Long id;
        private User user;
        private String payeeName;
        private String payeeAccountNumber;

        public PayeeBuilder id(Long id) { this.id = id; return this; }
        public PayeeBuilder user(User user) { this.user = user; return this; }
        public PayeeBuilder payeeName(String payeeName) { this.payeeName = payeeName; return this; }
        public PayeeBuilder payeeAccountNumber(String payeeAccountNumber) { this.payeeAccountNumber = payeeAccountNumber; return this; }

        public Payee build() {
            return new Payee(id, user, payeeName, payeeAccountNumber);
        }
    }
}
