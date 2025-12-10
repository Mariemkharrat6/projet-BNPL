package com.bnpl.metier;

import java.time.LocalDateTime;

public class Payment {
    private Long id;
    private Long userId;
    private Long orderId;
    private double amount;
    private PaymentStatus status;
    private PaymentMethod paymentMethod;
    private LocalDateTime dueDate;
    private LocalDateTime paidDate;
    private LocalDateTime createdAt;
    private String transactionId;

    public enum PaymentStatus {
        PENDING, COMPLETED, FAILED, CANCELLED, OVERDUE
    }

    public enum PaymentMethod {
        BNPL, CREDIT_CARD, BANK_TRANSFER, PAYPAL
    }

    // Constructeurs
    public Payment() {
        this.status = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Payment(Long userId, Long orderId, double amount, PaymentMethod paymentMethod, LocalDateTime dueDate) {
        this();
        this.userId = userId;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.dueDate = dueDate;
    }

    // Méthodes métier
    public boolean isOverdue() {
        return status == PaymentStatus.PENDING &&
                dueDate != null &&
                LocalDateTime.now().isAfter(dueDate);
    }

    public void markAsCompleted(String transactionId) {
        this.status = PaymentStatus.COMPLETED;
        this.paidDate = LocalDateTime.now();
        this.transactionId = transactionId;
    }

    public void markAsFailed() {
        this.status = PaymentStatus.FAILED;
    }

    public void markAsCancelled() {
        this.status = PaymentStatus.CANCELLED;
    }

    public void checkAndUpdateOverdue() {
        if (isOverdue()) {
            this.status = PaymentStatus.OVERDUE;
        }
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

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getPaidDate() {
        return paidDate;
    }

    public void setPaidDate(LocalDateTime paidDate) {
        this.paidDate = paidDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", userId=" + userId +
                ", orderId=" + orderId +
                ", amount=" + amount +
                ", status=" + status +
                ", paymentMethod=" + paymentMethod +
                ", dueDate=" + dueDate +
                ", paidDate=" + paidDate +
                '}';
    }
}
