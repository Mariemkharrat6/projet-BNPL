package com.bnpl.metier;

import java.time.LocalDateTime;

public class Order {
    private Long id;
    private Long userId;
    private double totalAmount;
    private OrderStatus status;
    private int installments;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public enum OrderStatus {
        PENDING, APPROVED, REJECTED, COMPLETED, CANCELLED
    }

    // Constructeurs
    public Order() {
        this.status = OrderStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Order(Long userId, double totalAmount, int installments) {
        this();
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.installments = installments;
    }

    // Méthodes métier
    public double getInstallmentAmount() {
        return totalAmount / installments;
    }

    public void approve() {
        this.status = OrderStatus.APPROVED;
    }

    public void reject() {
        this.status = OrderStatus.REJECTED;
    }

    public void complete() {
        this.status = OrderStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = OrderStatus.CANCELLED;
    }

    public boolean isActive() {
        return status == OrderStatus.APPROVED;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public int getInstallments() {
        return installments;
    }

    public void setInstallments(int installments) {
        this.installments = installments;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", userId=" + userId +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", installments=" + installments +
                ", installmentAmount=" + getInstallmentAmount() +
                ", createdAt=" + createdAt +
                '}';
    }
}
