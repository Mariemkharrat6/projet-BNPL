package com.bnpl.metier;

import java.time.LocalDateTime;

public class User {
    private Long id;
    private String email;
    private String passwordHash;
    private String fullName;
    private String phoneNumber;
    private double creditLimit;
    private double usedCredit;
    private UserStatus status;
    private boolean eligible;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum UserStatus {
        ACTIVE, SUSPENDED, CLOSED
    }

    // Constructeurs
    public User() {
        this.status = UserStatus.ACTIVE;
        this.eligible = false;
        this.creditLimit = 0.0;
        this.usedCredit = 0.0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public User(String email, String passwordHash, String fullName, String phoneNumber) {
        this();
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
    }

    // Méthodes métier
    public double getAvailableCredit() {
        return creditLimit - usedCredit;
    }

    public boolean canBorrow(double amount) {
        return eligible && getAvailableCredit() >= amount;
    }

    public void updateCreditUsage(double amount) {
        this.usedCredit += amount;
        this.updatedAt = LocalDateTime.now();
    }

    public void releaseCreditUsage(double amount) {
        this.usedCredit = Math.max(0, this.usedCredit - amount);
        this.updatedAt = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public double getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(double creditLimit) {
        this.creditLimit = creditLimit;
        this.updatedAt = LocalDateTime.now();
    }

    public double getUsedCredit() {
        return usedCredit;
    }

    public void setUsedCredit(double usedCredit) {
        this.usedCredit = usedCredit;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", creditLimit=" + creditLimit +
                ", usedCredit=" + usedCredit +
                ", availableCredit=" + getAvailableCredit() +
                ", eligible=" + eligible +
                ", status=" + status +
                '}';
    }
}
