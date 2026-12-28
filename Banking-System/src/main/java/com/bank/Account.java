package com.bank;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "account_type", discriminatorType = DiscriminatorType.STRING)

public abstract  class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "form_no", nullable = false, unique = true, length = 32)
    private String formNo;

    @Column(name = "card_no", nullable = false, unique = true, length = 20)
    private String cardNo;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "email", nullable = false, length = 120)
    private String email;

    @Column(name = "Pan_Or_Id", nullable = false, length = 40)
    private String panOrId;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "pin_hash", nullable = false, length = 128)
    private String pinHash;

    @Column(name = "otp_code", nullable = false, length = 10)
    private String otpCode;

    @Column(name = "verified", nullable = false)
    private boolean verified;

    @Column(name = "frozen", nullable = false)
    private boolean frozen;

    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "locked_for_goals", nullable = false, precision = 15, scale = 2)
    private BigDecimal lockedForGoals = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public abstract String getAccontType();

    public Long getId() {
        return id;
    }

    public String getFormNo() {
        return formNo;
    }

    public void setFormNo(String formNo) {
        this.formNo = formNo;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPanOrId() {
        return panOrId;
    }

    public void setPanOrId(String panOrId) {
        this.panOrId = panOrId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPinHash() {
        return pinHash;
    }

    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }

    public String getOtpCode() {
        return otpCode;
    }

    public void setOtpCode(String otpCode) {
        this.otpCode = otpCode;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getLockedForGoals() {
        return lockedForGoals;
    }

    public void setLockedForGoals(BigDecimal lockedForGoals) {
        this.lockedForGoals = lockedForGoals;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public BigDecimal availableBalance(){
        return balance.subtract(lockedForGoals);
    }
}
