package com.bnpl.metier;

import java.time.LocalDateTime;

public class Notification {
    private Long id;
    private Long userId;
    private NotificationType type;
    private String title;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;

    public enum NotificationType {
        WELCOME,
        PAYMENT_DUE,
        PAYMENT_COMPLETED,
        PAYMENT_OVERDUE,
        ELIGIBILITY_APPROVED,
        ELIGIBILITY_REJECTED,
        ORDER_CREATED,
        CREDIT_LIMIT_UPDATED,
        ACCOUNT_SUSPENDED
    }

    // Constructeurs
    public Notification() {
        this.read = false;
        this.createdAt = LocalDateTime.now();
    }

    public Notification(Long userId, NotificationType type, String title, String message) {
        this();
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.message = message;
    }

    // Méthodes métier
    public void markAsRead() {
        this.read = true;
        this.readAt = LocalDateTime.now();
    }

    public boolean isUnread() {
        return !read;
    }

    // Factory methods pour créer des notifications types
    public static Notification createWelcomeNotification(Long userId, String userName) {
        return new Notification(
                userId,
                NotificationType.WELCOME,
                "Bienvenue sur Buy Now Pay Later",
                "Bonjour " + userName + ", votre compte a été créé avec succès!"
        );
    }

    public static Notification createEligibilityApprovedNotification(Long userId, double creditLimit) {
        return new Notification(
                userId,
                NotificationType.ELIGIBILITY_APPROVED,
                "Éligibilité approuvée",
                "Félicitations! Vous êtes éligible avec une limite de crédit de " + creditLimit + "€"
        );
    }

    public static Notification createPaymentDueNotification(Long userId, double amount, LocalDateTime dueDate) {
        return new Notification(
                userId,
                NotificationType.PAYMENT_DUE,
                "Paiement à venir",
                "Un paiement de " + amount + "€ est dû le " + dueDate.toLocalDate()
        );
    }

    public static Notification createPaymentCompletedNotification(Long userId, double amount) {
        return new Notification(
                userId,
                NotificationType.PAYMENT_COMPLETED,
                "Paiement effectué",
                "Votre paiement de " + amount + "€ a été traité avec succès"
        );
    }

    public static Notification createOrderCreatedNotification(Long userId, Long orderId, double totalAmount) {
        return new Notification(
                userId,
                NotificationType.ORDER_CREATED,
                "Commande créée",
                "Votre commande #" + orderId + " d'un montant de " + totalAmount + "€ a été créée"
        );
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

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", userId=" + userId +
                ", type=" + type +
                ", title='" + title + '\'' +
                ", read=" + read +
                ", createdAt=" + createdAt +
                '}';
    }
}
