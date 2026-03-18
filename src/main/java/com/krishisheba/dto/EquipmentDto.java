package com.krishisheba.dto;

import com.krishisheba.model.EquipmentType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Transfer Object for Equipment entity.
 */
public class EquipmentDto {
    // Placeholder for retailer review/rating (to be made dynamic)
    private Double retailerReview;
    
    private Long id;
    
    @NotBlank(message = "Equipment name is required")
    @Size(max = 100, message = "Equipment name must not exceed 100 characters")
    private String name;
    
    @NotBlank(message = "Equipment description is required")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
    
    @NotNull(message = "Equipment type is required")
    private EquipmentType type;
    
    @Size(max = 100, message = "Brand must not exceed 100 characters")
    private String brand;
    
    @Size(max = 100, message = "Model must not exceed 100 characters")
    private String model;
    
    @Pattern(regexp = "^\\d{4}$", message = "Year must be a 4-digit number")
    private String manufactureYear;
    
    @NotNull(message = "Price per day is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @DecimalMax(value = "99999.99", message = "Price must not exceed 99,999.99")
    private BigDecimal pricePerDay;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 1000, message = "Quantity must not exceed 1000")
    private Integer quantity;
    
    private Integer availableQuantity;
    
    private Long retailerId;
    private String retailerName;
    private String retailerContact;
    
    private Boolean approved;
    private String approvalNotes;
    private LocalDateTime approvedAt;
    
    private Boolean available;
    
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;
    
    @Size(max = 100, message = "District must not exceed 100 characters")
    private String district;
    
    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;
    
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Please provide a valid contact number")
    private String contactNumber;
    
    private List<String> imageUrls;
    
    @Size(max = 1000, message = "Specifications must not exceed 1000 characters")
    private String specifications;
    
    @Size(max = 500, message = "Terms and conditions must not exceed 500 characters")
    private String termsAndConditions;
    
    private Boolean requiresOperator;
    
    @DecimalMin(value = "0.00", message = "Operator cost cannot be negative")
    @DecimalMax(value = "9999.99", message = "Operator cost must not exceed 9,999.99")
    private BigDecimal operatorCostPerDay;
    
    private Boolean requiresDeposit;
    
    @DecimalMin(value = "0.00", message = "Deposit amount cannot be negative")
    @DecimalMax(value = "99999.99", message = "Deposit amount must not exceed 99,999.99")
    private BigDecimal depositAmount;
    
    @Min(value = 1, message = "Minimum rental days must be at least 1")
    @Max(value = 365, message = "Minimum rental days must not exceed 365")
    private Integer minimumRentalDays;
    
    @Min(value = 1, message = "Maximum rental days must be at least 1")
    @Max(value = 365, message = "Maximum rental days must not exceed 365")
    private Integer maximumRentalDays;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public EquipmentDto() {}

    public EquipmentDto(String name, String description, EquipmentType type, BigDecimal pricePerDay, Integer quantity) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.pricePerDay = pricePerDay;
        this.quantity = quantity;
    }

    // Business methods
    public boolean isAvailableForRental() {
        return approved != null && approved && available != null && available && availableQuantity != null && availableQuantity > 0;
    }

    public String getFullLocation() {
        StringBuilder location = new StringBuilder();
        if (city != null && !city.trim().isEmpty()) {
            location.append(city);
        }
        if (district != null && !district.trim().isEmpty()) {
            if (location.length() > 0) {
                location.append(", ");
            }
            location.append(district);
        }
        return location.toString();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EquipmentType getType() {
        return type;
    }

    public void setType(EquipmentType type) {
        this.type = type;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getManufactureYear() {
        return manufactureYear;
    }

    public void setManufactureYear(String manufactureYear) {
        this.manufactureYear = manufactureYear;
    }

    public BigDecimal getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(BigDecimal pricePerDay) {
        this.pricePerDay = pricePerDay;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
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

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public String getApprovalNotes() {
        return approvalNotes;
    }

    public void setApprovalNotes(String approvalNotes) {
        this.approvalNotes = approvalNotes;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public String getSpecifications() {
        return specifications;
    }

    public void setSpecifications(String specifications) {
        this.specifications = specifications;
    }

    public String getTermsAndConditions() {
        return termsAndConditions;
    }

    public void setTermsAndConditions(String termsAndConditions) {
        this.termsAndConditions = termsAndConditions;
    }

    public Boolean getRequiresOperator() {
        return requiresOperator;
    }

    public void setRequiresOperator(Boolean requiresOperator) {
        this.requiresOperator = requiresOperator;
    }

    public BigDecimal getOperatorCostPerDay() {
        return operatorCostPerDay;
    }

    public void setOperatorCostPerDay(BigDecimal operatorCostPerDay) {
        this.operatorCostPerDay = operatorCostPerDay;
    }

    public Boolean getRequiresDeposit() {
        return requiresDeposit;
    }

    public void setRequiresDeposit(Boolean requiresDeposit) {
        this.requiresDeposit = requiresDeposit;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public Integer getMinimumRentalDays() {
        return minimumRentalDays;
    }

    public void setMinimumRentalDays(Integer minimumRentalDays) {
        this.minimumRentalDays = minimumRentalDays;
    }

    public Integer getMaximumRentalDays() {
        return maximumRentalDays;
    }

    public void setMaximumRentalDays(Integer maximumRentalDays) {
        this.maximumRentalDays = maximumRentalDays;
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

