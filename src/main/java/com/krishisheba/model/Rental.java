package com.krishisheba.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Rental entity representing a rental transaction between a farmer and retailer.
 * 
 * This entity tracks the complete lifecycle of equipment rental from booking
 * to completion, including payment, delivery, and return processes.
 */
@Entity
@Table(name = "rentals", indexes = {
    @Index(name = "idx_rental_farmer", columnList = "farmer_id"),
    @Index(name = "idx_rental_equipment", columnList = "equipment_id"),
    @Index(name = "idx_rental_status", columnList = "status"),
    @Index(name = "idx_rental_dates", columnList = "start_date, end_date"),
    @Index(name = "idx_rental_created", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    @NotNull(message = "Farmer is required")
    private User farmer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    @NotNull(message = "Equipment is required")
    private Equipment equipment;

    @Column(nullable = false)
    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date must be today or in the future")
    private LocalDate startDate;

    @Column(nullable = false)
    @NotNull(message = "End date is required")
    @Future(message = "End date must be in the future")
    private LocalDate endDate;

    @Column(nullable = false)
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 100, message = "Quantity must not exceed 100")
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @NotNull(message = "Rental status is required")
    private RentalStatus status = RentalStatus.PENDING;

    @Column(nullable = false, precision = 12, scale = 2)
    @NotNull(message = "Total cost is required")
    @DecimalMin(value = "0.01", message = "Total cost must be greater than 0")
    private BigDecimal totalCost;

    @Column(precision = 12, scale = 2)
    @DecimalMin(value = "0.00", message = "Deposit amount cannot be negative")
    private BigDecimal depositAmount;

    @Column(precision = 12, scale = 2)
    @DecimalMin(value = "0.00", message = "Paid amount cannot be negative")
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(length = 100)
    @Size(max = 100, message = "Payment method must not exceed 100 characters")
    private String paymentMethod;

    @Column(length = 100)
    @Size(max = 100, message = "Payment reference must not exceed 100 characters")
    private String paymentReference;

    @Column
    private LocalDateTime paymentDate;

    @Column(length = 500)
    @Size(max = 500, message = "Delivery address must not exceed 500 characters")
    private String deliveryAddress;

    @Column(length = 100)
    @Size(max = 100, message = "Delivery city must not exceed 100 characters")
    private String deliveryCity;

    @Column(length = 100)
    @Size(max = 100, message = "Delivery district must not exceed 100 characters")
    private String deliveryDistrict;

    @Column(length = 20)
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Please provide a valid contact number")
    private String contactNumber;

    @Column(nullable = false)
    private Boolean requiresDelivery = false;

    @Column(precision = 8, scale = 2)
    @DecimalMin(value = "0.00", message = "Delivery cost cannot be negative")
    private BigDecimal deliveryCost = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean requiresOperator = false;

    @Column(precision = 8, scale = 2)
    @DecimalMin(value = "0.00", message = "Operator cost cannot be negative")
    private BigDecimal operatorCost = BigDecimal.ZERO;

    @Column
    private LocalDateTime deliveredAt;

    @Column
    private LocalDateTime returnedAt;

    @Column(length = 1000)
    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;

    @Column(length = 1000)
    @Size(max = 1000, message = "Cancellation reason must not exceed 1000 characters")
    private String cancellationReason;

    @Column
    private LocalDateTime cancelledAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelled_by")
    private User cancelledBy;

    @Column(length = 1000)
    @Size(max = 1000, message = "Return notes must not exceed 1000 characters")
    private String returnNotes;

    @Column(length = 1000)
    @Size(max = 1000, message = "Damage report must not exceed 1000 characters")
    private String damageReport;

    @Column(precision = 10, scale = 2)
    @DecimalMin(value = "0.00", message = "Damage cost cannot be negative")
    private BigDecimal damageCost = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean depositRefunded = false;

    @Column(precision = 10, scale = 2)
    @DecimalMin(value = "0.00", message = "Refunded amount cannot be negative")
    private BigDecimal refundedAmount = BigDecimal.ZERO;

    @Column
    private LocalDateTime refundedAt;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public Rental() {}

    public Rental(User farmer, Equipment equipment, LocalDate startDate, LocalDate endDate, Integer quantity) {
        this.farmer = farmer;
        this.equipment = equipment;
        this.startDate = startDate;
        this.endDate = endDate;
        this.quantity = quantity;
        this.totalCost = calculateTotalCost();
    }

    // Business methods
    public long getRentalDays() {
        return ChronoUnit.DAYS.between(startDate, endDate) + 1; // Include both start and end dates
    }

    public BigDecimal calculateTotalCost() {
        if (equipment == null || startDate == null || endDate == null || quantity == null) {
            return BigDecimal.ZERO;
        }

        long days = getRentalDays();
        BigDecimal equipmentCost = equipment.getPricePerDay()
                .multiply(BigDecimal.valueOf(days))
                .multiply(BigDecimal.valueOf(quantity));

        BigDecimal total = equipmentCost;

        if (requiresOperator && operatorCost != null) {
            total = total.add(operatorCost);
        }

        if (requiresDelivery && deliveryCost != null) {
            total = total.add(deliveryCost);
        }

        return total;
    }

    public boolean canBeCancelled() {
        return status == RentalStatus.PENDING || status == RentalStatus.CONFIRMED;
    }

    public boolean canBeConfirmed() {
        return status == RentalStatus.PENDING && paymentStatus == PaymentStatus.COMPLETED;
    }

    public boolean canBeDelivered() {
        return status == RentalStatus.CONFIRMED;
    }

    public boolean canBeReturned() {
        return status == RentalStatus.ACTIVE || status == RentalStatus.DELIVERED;
    }

    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return status == RentalStatus.ACTIVE && 
               !today.isBefore(startDate) && 
               !today.isAfter(endDate);
    }

    public boolean isOverdue() {
        return status == RentalStatus.ACTIVE && LocalDate.now().isAfter(endDate);
    }

    public void confirm() {
        if (!canBeConfirmed()) {
            throw new IllegalStateException("Rental cannot be confirmed in current state");
        }
        this.status = RentalStatus.CONFIRMED;
    }

    public void deliver() {
        if (!canBeDelivered()) {
            throw new IllegalStateException("Rental cannot be delivered in current state");
        }
        this.status = RentalStatus.DELIVERED;
        this.deliveredAt = LocalDateTime.now();
    }

    public void activate() {
        if (status != RentalStatus.CONFIRMED && status != RentalStatus.DELIVERED) {
            throw new IllegalStateException("Rental cannot be activated in current state");
        }
        this.status = RentalStatus.ACTIVE;
    }

    public void complete() {
        if (!canBeReturned()) {
            throw new IllegalStateException("Rental cannot be completed in current state");
        }
        this.status = RentalStatus.COMPLETED;
        this.returnedAt = LocalDateTime.now();
    }

    public void cancel(User cancelledBy, String reason) {
        if (!canBeCancelled()) {
            throw new IllegalStateException("Rental cannot be cancelled in current state");
        }
        this.status = RentalStatus.CANCELLED;
        this.cancelledBy = cancelledBy;
        this.cancellationReason = reason;
        this.cancelledAt = LocalDateTime.now();
    }

    public void processPayment(String method, String reference, BigDecimal amount) {
        this.paymentMethod = method;
        this.paymentReference = reference;
        this.paidAmount = amount;
        this.paymentDate = LocalDateTime.now();
        
        if (amount.compareTo(totalCost) >= 0) {
            this.paymentStatus = PaymentStatus.COMPLETED;
        } else {
            this.paymentStatus = PaymentStatus.PARTIAL;
        }
    }

    public void processRefund(BigDecimal amount) {
        this.refundedAmount = amount;
        this.refundedAt = LocalDateTime.now();
        this.depositRefunded = true;
    }

    public void reportDamage(String damageReport, BigDecimal cost) {
        this.damageReport = damageReport;
        this.damageCost = cost;
    }

    public BigDecimal getOutstandingAmount() {
        return totalCost.subtract(paidAmount);
    }

    public boolean isFullyPaid() {
        return paymentStatus == PaymentStatus.COMPLETED;
    }

    public boolean belongsToFarmer(User user) {
        return farmer != null && farmer.equals(user);
    }

    public boolean belongsToRetailer(User user) {
        return equipment != null && equipment.getRetailer() != null && equipment.getRetailer().equals(user);
    }

    public String getFullDeliveryAddress() {
        StringBuilder address = new StringBuilder();
        if (deliveryAddress != null && !deliveryAddress.trim().isEmpty()) {
            address.append(deliveryAddress);
        }
        if (deliveryCity != null && !deliveryCity.trim().isEmpty()) {
            if (address.length() > 0) {
                address.append(", ");
            }
            address.append(deliveryCity);
        }
        if (deliveryDistrict != null && !deliveryDistrict.trim().isEmpty()) {
            if (address.length() > 0) {
                address.append(", ");
            }
            address.append(deliveryDistrict);
        }
        return address.toString();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getFarmer() {
        return farmer;
    }

    public void setFarmer(User farmer) {
        this.farmer = farmer;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public void setEquipment(Equipment equipment) {
        this.equipment = equipment;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public RentalStatus getStatus() {
        return status;
    }

    public void setStatus(RentalStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getDeliveryCity() {
        return deliveryCity;
    }

    public void setDeliveryCity(String deliveryCity) {
        this.deliveryCity = deliveryCity;
    }

    public String getDeliveryDistrict() {
        return deliveryDistrict;
    }

    public void setDeliveryDistrict(String deliveryDistrict) {
        this.deliveryDistrict = deliveryDistrict;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public Boolean getRequiresDelivery() {
        return requiresDelivery;
    }

    public void setRequiresDelivery(Boolean requiresDelivery) {
        this.requiresDelivery = requiresDelivery;
    }

    public BigDecimal getDeliveryCost() {
        return deliveryCost;
    }

    public void setDeliveryCost(BigDecimal deliveryCost) {
        this.deliveryCost = deliveryCost;
    }

    public Boolean getRequiresOperator() {
        return requiresOperator;
    }

    public void setRequiresOperator(Boolean requiresOperator) {
        this.requiresOperator = requiresOperator;
    }

    public BigDecimal getOperatorCost() {
        return operatorCost;
    }

    public void setOperatorCost(BigDecimal operatorCost) {
        this.operatorCost = operatorCost;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(LocalDateTime returnedAt) {
        this.returnedAt = returnedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public User getCancelledBy() {
        return cancelledBy;
    }

    public void setCancelledBy(User cancelledBy) {
        this.cancelledBy = cancelledBy;
    }

    public String getReturnNotes() {
        return returnNotes;
    }

    public void setReturnNotes(String returnNotes) {
        this.returnNotes = returnNotes;
    }

    public String getDamageReport() {
        return damageReport;
    }

    public void setDamageReport(String damageReport) {
        this.damageReport = damageReport;
    }

    public BigDecimal getDamageCost() {
        return damageCost;
    }

    public void setDamageCost(BigDecimal damageCost) {
        this.damageCost = damageCost;
    }

    public Boolean getDepositRefunded() {
        return depositRefunded;
    }

    public void setDepositRefunded(Boolean depositRefunded) {
        this.depositRefunded = depositRefunded;
    }

    public BigDecimal getRefundedAmount() {
        return refundedAmount;
    }

    public void setRefundedAmount(BigDecimal refundedAmount) {
        this.refundedAmount = refundedAmount;
    }

    public LocalDateTime getRefundedAt() {
        return refundedAt;
    }

    public void setRefundedAt(LocalDateTime refundedAt) {
        this.refundedAt = refundedAt;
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

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Rental rental = (Rental) o;
        return Objects.equals(id, rental.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Rental{" +
                "id=" + id +
                ", farmer=" + (farmer != null ? farmer.getUsername() : null) +
                ", equipment=" + (equipment != null ? equipment.getName() : null) +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", quantity=" + quantity +
                ", status=" + status +
                ", totalCost=" + totalCost +
                '}';
    }
}

