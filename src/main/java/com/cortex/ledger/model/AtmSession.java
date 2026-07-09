package com.cortex.ledger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "atm_sessions")
public class AtmSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "atm_id", nullable = false)
    private AtmMachine atmMachine;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "card_id", nullable = false)
    private AtmCard atmCard;

    @Column(name = "session_start", insertable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime sessionStart;

    @Column(name = "session_end")
    private LocalDateTime sessionEnd;

    @Size(max = 20)
    @Column(name = "status", length = 20)
    private String status; // e.g. SUCCESS, FAILED, TIMEOUT

    public AtmSession() {}

    public AtmSession(Long id, AtmMachine atmMachine, AtmCard atmCard, LocalDateTime sessionStart, LocalDateTime sessionEnd, String status) {
        this.id = id;
        this.atmMachine = atmMachine;
        this.atmCard = atmCard;
        this.sessionStart = sessionStart;
        this.sessionEnd = sessionEnd;
        this.status = status;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public AtmMachine getAtmMachine() { return atmMachine; }
    public void setAtmMachine(AtmMachine atmMachine) { this.atmMachine = atmMachine; }

    public AtmCard getAtmCard() { return atmCard; }
    public void setAtmCard(AtmCard atmCard) { this.atmCard = atmCard; }

    public LocalDateTime getSessionStart() { return sessionStart; }
    public void setSessionStart(LocalDateTime sessionStart) { this.sessionStart = sessionStart; }

    public LocalDateTime getSessionEnd() { return sessionEnd; }
    public void setSessionEnd(LocalDateTime sessionEnd) { this.sessionEnd = sessionEnd; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Builder
    public static AtmSessionBuilder builder() {
        return new AtmSessionBuilder();
    }

    public static class AtmSessionBuilder {
        private Long id;
        private AtmMachine atmMachine;
        private AtmCard atmCard;
        private LocalDateTime sessionStart;
        private LocalDateTime sessionEnd;
        private String status;

        public AtmSessionBuilder id(Long id) { this.id = id; return this; }
        public AtmSessionBuilder atmMachine(AtmMachine atmMachine) { this.atmMachine = atmMachine; return this; }
        public AtmSessionBuilder atmCard(AtmCard atmCard) { this.atmCard = atmCard; return this; }
        public AtmSessionBuilder sessionStart(LocalDateTime sessionStart) { this.sessionStart = sessionStart; return this; }
        public AtmSessionBuilder sessionEnd(LocalDateTime sessionEnd) { this.sessionEnd = sessionEnd; return this; }
        public AtmSessionBuilder status(String status) { this.status = status; return this; }

        public AtmSession build() {
            return new AtmSession(id, atmMachine, atmCard, sessionStart, sessionEnd, status);
        }
    }
}
