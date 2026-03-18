package com.krishisheba.model;

/**
 * Enumeration of payment statuses in the KrishiSheba system.
 * 
 * This enum tracks the payment status of rentals, from initial
 * pending state through completion or failure.
 */
public enum PaymentStatus {
    /**
     * Payment has not been initiated yet
     */
    PENDING("Pending", "Payment has not been initiated"),
    
    /**
     * Payment is being processed
     */
    PROCESSING("Processing", "Payment is currently being processed"),
    
    /**
     * Partial payment has been received
     */
    PARTIAL("Partial", "Partial payment has been received"),
    
    /**
     * Full payment has been completed successfully
     */
    COMPLETED("Completed", "Payment has been completed successfully"),
    
    /**
     * Payment failed or was declined
     */
    FAILED("Failed", "Payment failed or was declined"),
    
    /**
     * Payment was refunded
     */
    REFUNDED("Refunded", "Payment has been refunded"),
    
    /**
     * Payment was cancelled before completion
     */
    CANCELLED("Cancelled", "Payment was cancelled");

    private final String displayName;
    private final String description;

    PaymentStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Get payment status by display name (case-insensitive)
     */
    public static PaymentStatus fromDisplayName(String displayName) {
        for (PaymentStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(displayName)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown payment status: " + displayName);
    }

    /**
     * Check if payment is successful (completed or partial)
     */
    public boolean isSuccessful() {
        return this == COMPLETED || this == PARTIAL;
    }

    /**
     * Check if payment is in progress
     */
    public boolean isInProgress() {
        return this == PENDING || this == PROCESSING;
    }

    /**
     * Check if payment has failed
     */
    public boolean isFailed() {
        return this == FAILED || this == CANCELLED;
    }

    /**
     * Check if payment can be retried
     */
    public boolean canRetry() {
        return this == FAILED || this == CANCELLED || this == PENDING;
    }

    /**
     * Check if payment can be refunded
     */
    public boolean canRefund() {
        return this == COMPLETED || this == PARTIAL;
    }

    /**
     * Get the CSS class for styling this payment status
     */
    public String getCssClass() {
        switch (this) {
            case PENDING:
                return "payment-pending";
            case PROCESSING:
                return "payment-processing";
            case PARTIAL:
                return "payment-partial";
            case COMPLETED:
                return "payment-completed";
            case FAILED:
                return "payment-failed";
            case REFUNDED:
                return "payment-refunded";
            case CANCELLED:
                return "payment-cancelled";
            default:
                return "payment-unknown";
        }
    }

    /**
     * Get the color associated with this payment status for UI display
     */
    public String getColor() {
        switch (this) {
            case PENDING:
                return "#f59e0b"; // amber
            case PROCESSING:
                return "#3b82f6"; // blue
            case PARTIAL:
                return "#f97316"; // orange
            case COMPLETED:
                return "#10b981"; // green
            case FAILED:
                return "#ef4444"; // red
            case REFUNDED:
                return "#8b5cf6"; // purple
            case CANCELLED:
                return "#6b7280"; // gray
            default:
                return "#6b7280"; // gray
        }
    }
}

