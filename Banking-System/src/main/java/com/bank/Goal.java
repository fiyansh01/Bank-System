package com.bank;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "goals")
public class Goal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_no", nullable = false, length = 20)
    private String cardNo;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "target_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal targetAmount;

    @Column(name = "locked_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal lockedAmount = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Goal() {
    }

    public Goal(String cardNo, String title, BigDecimal targetAmount) {
        this.cardNo = cardNo;
        this.title = title;
        this.targetAmount = targetAmount;
        this.lockedAmount = BigDecimal.ZERO;
        this.createdAt = LocalDateTime.now();
    }

    public Goal(Long id, String cardNo, String title, BigDecimal targetAmount, BigDecimal lockedAmount, LocalDateTime createdAt) {
        this.id = id;
        this.cardNo = cardNo;
        this.title = title;
        this.targetAmount = targetAmount;
        this.lockedAmount = lockedAmount;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (lockedAmount == null) {
            lockedAmount = BigDecimal.ZERO;
        }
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

    public String getTitle() {
        return title;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public BigDecimal getLockedAmount() {
        return lockedAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setLockedAmount(BigDecimal lockedAmount) {
        this.lockedAmount = lockedAmount;
    }
}
