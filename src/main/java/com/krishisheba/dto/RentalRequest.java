package com.krishisheba.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Data Transfer Object for rental booking requests.
 */
public class RentalRequest {
    
    @NotNull(message = "Equipment ID is required")
    private Long equipmentId;
    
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
    
    private Boolean requiresDelivery = false;
    
    @Size(max = 500, message = "Delivery address must not exceed 500 characters")
    private String deliveryAddress;
    
    @Size(max = 100, message = "Delivery city must not exceed 100 characters")
    private String deliveryCity;
    
    @Size(max = 100, message = "Delivery district must not exceed 100 characters")
    private String deliveryDistrict;
    
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Please provide a valid contact number")
    private String contactNumber;
    
    private Boolean requiresOperator = false;
    
    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;

    // Constructors
    public RentalRequest() {}

    public RentalRequest(Long equipmentId, LocalDate startDate, LocalDate endDate, Integer quantity) {
        this.equipmentId = equipmentId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.quantity = quantity;
    }

    // Validation methods
    @AssertTrue(message = "End date must be after start date")
    public boolean isEndDateAfterStartDate() {
        return startDate == null || endDate == null || endDate.isAfter(startDate);
    }

    @AssertTrue(message = "Delivery address is required when delivery is requested")
    public boolean isDeliveryAddressValidWhenRequired() {
        return !Boolean.TRUE.equals(requiresDelivery) || 
               (deliveryAddress != null && !deliveryAddress.trim().isEmpty());
    }

    @AssertTrue(message = "Contact number is required when delivery is requested")
    public boolean isContactNumberValidWhenRequired() {
        return !Boolean.TRUE.equals(requiresDelivery) || 
               (contactNumber != null && !contactNumber.trim().isEmpty());
    }

    // Business methods
    public long getRentalDays() {
        if (startDate != null && endDate != null) {
            return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        }
        return 0;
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
    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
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

    public Boolean getRequiresDelivery() {
        return requiresDelivery;
    }

    public void setRequiresDelivery(Boolean requiresDelivery) {
        this.requiresDelivery = requiresDelivery;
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

    public Boolean getRequiresOperator() {
        return requiresOperator;
    }

    public void setRequiresOperator(Boolean requiresOperator) {
        this.requiresOperator = requiresOperator;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

