package com.krishisheba.model;

/**
 * Enumeration of rental statuses in the KrishiSheba system.
 * 
 * This enum tracks the complete lifecycle of a rental from initial booking
 * through completion or cancellation. Each status represents a specific
 * stage in the rental process with defined transitions.
 */
public enum RentalStatus {
    /**
     * Initial status when a rental is first created
     */
    PENDING("Pending", "Rental request has been submitted and is awaiting payment"),
    
    /**
     * Rental has been paid for and confirmed by the retailer
     */
    CONFIRMED("Confirmed", "Payment received and rental confirmed by retailer"),
    
    /**
     * Equipment has been delivered to the farmer (if delivery was requested)
     */
    DELIVERED("Delivered", "Equipment has been delivered to the farmer"),
    
    /**
     * Rental is currently active (equipment is in use)
     */
    ACTIVE("Active", "Equipment is currently being used by the farmer"),
    
    /**
     * Rental has been completed and equipment returned
     */
    COMPLETED("Completed", "Rental completed and equipment returned"),
    
    /**
     * Rental was cancelled before completion
     */
    CANCELLED("Cancelled", "Rental was cancelled before completion"),
    
    /**
     * Rental is overdue (past the return date)
     */
    OVERDUE("Overdue", "Equipment return is past the due date");

    private final String displayName;
    private final String description;

    RentalStatus(String displayName, String description) {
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
     * Get rental status by display name (case-insensitive)
     */
    public static RentalStatus fromDisplayName(String displayName) {
        for (RentalStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(displayName)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown rental status: " + displayName);
    }

    /**
     * Check if this status represents an active rental
     */
    public boolean isActive() {
        return this == ACTIVE || this == DELIVERED;
    }

    /**
     * Check if this status represents a completed rental (finished or cancelled)
     */
    public boolean isCompleted() {
        return this == COMPLETED || this == CANCELLED;
    }

    /**
     * Check if this status allows cancellation
     */
    public boolean canBeCancelled() {
        return this == PENDING || this == CONFIRMED;
    }

    /**
     * Check if this status allows confirmation
     */
    public boolean canBeConfirmed() {
        return this == PENDING;
    }

    /**
     * Check if this status allows delivery
     */
    public boolean canBeDelivered() {
        return this == CONFIRMED;
    }

    /**
     * Check if this status allows activation
     */
    public boolean canBeActivated() {
        return this == CONFIRMED || this == DELIVERED;
    }

    /**
     * Check if this status allows completion
     */
    public boolean canBeCompleted() {
        return this == ACTIVE || this == DELIVERED || this == OVERDUE;
    }

    /**
     * Check if this status requires payment
     */
    public boolean requiresPayment() {
        return this == PENDING;
    }

    /**
     * Check if this status indicates equipment is with the farmer
     */
    public boolean equipmentWithFarmer() {
        return this == DELIVERED || this == ACTIVE || this == OVERDUE;
    }

    /**
     * Get the next possible statuses from the current status
     */
    public RentalStatus[] getNextPossibleStatuses() {
        switch (this) {
            case PENDING:
                return new RentalStatus[]{CONFIRMED, CANCELLED};
            case CONFIRMED:
                return new RentalStatus[]{DELIVERED, ACTIVE, CANCELLED};
            case DELIVERED:
                return new RentalStatus[]{ACTIVE, COMPLETED};
            case ACTIVE:
                return new RentalStatus[]{COMPLETED, OVERDUE};
            case OVERDUE:
                return new RentalStatus[]{COMPLETED};
            case COMPLETED:
            case CANCELLED:
            default:
                return new RentalStatus[]{};
        }
    }

    /**
     * Get the CSS class for styling this status
     */
    public String getCssClass() {
        switch (this) {
            case PENDING:
                return "status-pending";
            case CONFIRMED:
                return "status-confirmed";
            case DELIVERED:
                return "status-delivered";
            case ACTIVE:
                return "status-active";
            case COMPLETED:
                return "status-completed";
            case CANCELLED:
                return "status-cancelled";
            case OVERDUE:
                return "status-overdue";
            default:
                return "status-unknown";
        }
    }

    /**
     * Get the color associated with this status for UI display
     */
    public String getColor() {
        switch (this) {
            case PENDING:
                return "#f59e0b"; // amber
            case CONFIRMED:
                return "#3b82f6"; // blue
            case DELIVERED:
                return "#8b5cf6"; // purple
            case ACTIVE:
                return "#10b981"; // green
            case COMPLETED:
                return "#059669"; // emerald
            case CANCELLED:
                return "#6b7280"; // gray
            case OVERDUE:
                return "#ef4444"; // red
            default:
                return "#6b7280"; // gray
        }
    }
}

