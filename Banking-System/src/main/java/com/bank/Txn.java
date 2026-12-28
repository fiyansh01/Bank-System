package com.bank;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Txn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_no", nullable = false, length = 20)
    private String cardNo;

    @Column(name = "type", nullable = false, length = 24)
    private String type;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "counterParty_card", length = 20)
    private String counterPartyCard;

    @Column(name = "note", length = 150)
    private String note;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Txn() {
    }

    public Txn(String cardNo, String type, BigDecimal amount, String counterPartyCard, String note) {
        this.cardNo = cardNo;
        this.type = type;
        this.amount = amount;
        this.counterPartyCard = counterPartyCard;
        this.note = note;
        this.createdAt = LocalDateTime.now();
    }

    public Txn(Long id, String cardNo, String type, BigDecimal amount, String counterPartyCard, String note, LocalDateTime createdAt) {
        this.id = id;
        this.cardNo = cardNo;
        this.type = type;
        this.amount = amount;
        this.counterPartyCard = counterPartyCard;
        this.note = note;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getCardNo() {
        return cardNo;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCounterPartyCard() {
        return counterPartyCard;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
