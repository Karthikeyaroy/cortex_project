package com.cortex.ledger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "card_requests")
public class CardRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @NotBlank
    @Column(name = "status", nullable = false, length = 20)
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    @Column(name = "comments", length = 500)
    private String comments;

    @Column(name = "created_at", insertable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    public CardRequest() {}

    public CardRequest(Long id, User user, Account account, String status, String comments, LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.account = account;
        this.status = status != null ? status : "PENDING";
        this.comments = comments;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Builder
    public static CardRequestBuilder builder() {
        return new CardRequestBuilder();
    }

    public static class CardRequestBuilder {
        private Long id;
        private User user;
        private Account account;
        private String status = "PENDING";
        private String comments;
        private LocalDateTime createdAt;

        public CardRequestBuilder id(Long id) { this.id = id; return this; }
        public CardRequestBuilder user(User user) { this.user = user; return this; }
        public CardRequestBuilder account(Account account) { this.account = account; return this; }
        public CardRequestBuilder status(String status) { this.status = status; return this; }
        public CardRequestBuilder comments(String comments) { this.comments = comments; return this; }
        public CardRequestBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public CardRequest build() {
            return new CardRequest(id, user, account, status, comments, createdAt);
        }
    }
}
