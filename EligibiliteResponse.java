package com.bnpl.soap.service;

public class EligibiliteResponse {
    private Long userId;
    private boolean eligible;
    private double approvedCreditLimit;
    private String status; // APPROVED, REJECTED, PENDING
    private String message;
    private boolean success;

    public enum EligibiliteStatus {
        APPROVED, REJECTED, PENDING, ERROR
    }

    // Constructeurs
    public EligibiliteResponse() {}

    public EligibiliteResponse(Long userId, boolean eligible, double approvedCreditLimit,
                               String status, String message, boolean success) {
        this.userId = userId;
        this.eligible = eligible;
        this.approvedCreditLimit = approvedCreditLimit;
        this.status = status;
        this.message = message;
        this.success = success;
    }

    // Factory methods
    public static EligibiliteResponse approved(Long userId, double creditLimit) {
        return new EligibiliteResponse(
                userId,
                true,
                creditLimit,
                "APPROVED",
                "Éligibilité approuvée avec succès",
                true
        );
    }

    public static EligibiliteResponse rejected(Long userId, String reason) {
        return new EligibiliteResponse(
                userId,
                false,
                0.0,
                "REJECTED",
                "Éligibilité rejetée: " + reason,
                false
        );
    }

    public static EligibiliteResponse error(String message) {
        return new EligibiliteResponse(
                null,
                false,
                0.0,
                "ERROR",
                message,
                false
        );
    }

    // Getters et Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
    }

    public double getApprovedCreditLimit() {
        return approvedCreditLimit;
    }

    public void setApprovedCreditLimit(double approvedCreditLimit) {
        this.approvedCreditLimit = approvedCreditLimit;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    @Override
    public String toString() {
        return "EligibiliteResponse{" +
                "userId=" + userId +
                ", eligible=" + eligible +
                ", approvedCreditLimit=" + approvedCreditLimit +
                ", status='" + status + '\'' +
                ", message='" + message + '\'' +
                ", success=" + success +
                '}';
    }
}
