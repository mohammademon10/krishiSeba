package com.krishisheba.dto;

import com.krishisheba.model.PaymentStatus;
import com.krishisheba.model.RentalStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Rental entity.
 */
public class RentalDto {
    
    private Long id;
    
    private Long farmerId;
    private String farmerName;
    private String farmerContact;
    
    private Long equipmentId;
    private String equipmentName;
    private String equipmentType;
    
    private Long retailerId;
    private String retailerName;
    private String retailerContact;
    
    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date must be today or in the future")
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    @Future(message = "End date must be in the future")
    private LocalDate endDate;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 100, message = "Quantity must not exceed 100")
    private Integer quantity;
    
    private RentalStatus status;
    
    private BigDecimal totalCost;
    private BigDecimal depositAmount;
    private BigDecimal paidAmount;
    private PaymentStatus paymentStatus;
    private String paymentMethod;
    private String paymentReference;
    private LocalDateTime paymentDate;
    
    @Size(max = 500, message = "Delivery address must not exceed 500 characters")
    private String deliveryAddress;
    
    @Size(max = 100, message = "Delivery city must not exceed 100 characters")
    private String deliveryCity;
    
    @Size(max = 100, message = "Delivery district must not exceed 100 characters")
    private String deliveryDistrict;
    
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Please provide a valid contact number")
    private String contactNumber;
    
    private Boolean requiresDelivery;
    private BigDecimal deliveryCost;
    
    private Boolean requiresOperator;
    private BigDecimal operatorCost;
    
    private LocalDateTime deliveredAt;
    private LocalDateTime returnedAt;
    
    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
    
    @Size(max = 1000, message = "Cancellation reason must not exceed 1000 characters")
    private String cancellationReason;
    
    private LocalDateTime cancelledAt;
    private String cancelledByName;
    
    @Size(max = 1000, message = "Return notes must not exceed 1000 characters")
    private String returnNotes;
    
    @Size(max = 1000, message = "Damage report must not exceed 1000 characters")
    private String damageReport;
    
    private BigDecimal damageCost;
    
    private Boolean depositRefunded;
    private BigDecimal refundedAmount;
    private LocalDateTime refundedAt;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public RentalDto() {}

    public RentalDto(Long equipmentId, LocalDate startDate, LocalDate endDate, Integer quantity) {
        this.equipmentId = equipmentId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.quantity = quantity;
    }

    // Business methods
    public long getRentalDays() {
        if (startDate != null && endDate != null) {
            return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        }
        return 0;
    }

    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return status == RentalStatus.ACTIVE && 
               startDate != null && endDate != null &&
               !today.isBefore(startDate) && 
               !today.isAfter(endDate);
    }

    public boolean isOverdue() {
        return status == RentalStatus.ACTIVE && endDate != null && LocalDate.now().isAfter(endDate);
    }

    public BigDecimal getOutstandingAmount() {
        if (totalCost != null && paidAmount != null) {
            return totalCost.subtract(paidAmount);
        }
        return totalCost != null ? totalCost : BigDecimal.ZERO;
    }

    public boolean isFullyPaid() {
        return paymentStatus == PaymentStatus.COMPLETED;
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

    public Long getFarmerId() {
        return farmerId;
    }

    public void setFarmerId(Long farmerId) {
        this.farmerId = farmerId;
    }

    public String getFarmerName() {
        return farmerName;
    }

    public void setFarmerName(String farmerName) {
        this.farmerName = farmerName;
    }

    public String getFarmerContact() {
        return farmerContact;
    }

    public void setFarmerContact(String farmerContact) {
        this.farmerContact = farmerContact;
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getEquipmentType() {
        return equipmentType;
    }

    public void setEquipmentType(String equipmentType) {
        this.equipmentType = equipmentType;
    }

    public Long getRetailerId() {
        return retailerId;
    }

    public void setRetailerId(Long retailerId) {
        this.retailerId = retailerId;
    }

    public String getRetailerName() {
        return retailerName;
    }

    public void setRetailerName(String retailerName) {
        this.retailerName = retailerName;
    }

    public String getRetailerContact() {
        return retailerContact;
    }

    public void setRetailerContact(String retailerContact) {
        this.retailerContact = retailerContact;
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

    public String getCancelledByName() {
        return cancelledByName;
    }

    public void setCancelledByName(String cancelledByName) {
        this.cancelledByName = cancelledByName;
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
}

