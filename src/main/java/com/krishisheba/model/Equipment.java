package com.krishisheba.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Equipment entity representing agricultural equipment available for rental.
 * 
 * This entity stores information about equipment that retailers can list
 * for farmers to rent. Each equipment item must be approved by an admin
 * before it becomes available for rental.
 */
@Entity
@Table(name = "equipment", indexes = {
    @Index(name = "idx_equipment_type", columnList = "type"),
    @Index(name = "idx_equipment_retailer", columnList = "retailer_id"),
    @Index(name = "idx_equipment_approved", columnList = "approved"),
    @Index(name = "idx_equipment_available", columnList = "available"),
    @Index(name = "idx_equipment_location", columnList = "district, city")
})
@EntityListeners(AuditingEntityListener.class)
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Equipment name is required")
    @Size(max = 100, message = "Equipment name must not exceed 100 characters")
    private String name;

    @Column(nullable = false, length = 500)
    @NotBlank(message = "Equipment description is required")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @NotNull(message = "Equipment type is required")
    private EquipmentType type;

    @Column(length = 100)
    @Size(max = 100, message = "Brand must not exceed 100 characters")
    private String brand;

    @Column(length = 100)
    @Size(max = 100, message = "Model must not exceed 100 characters")
    private String model;

    @Column(name = "manufacture_year", length = 20)
    @Pattern(regexp = "^\\d{4}$", message = "Manufacture year must be a 4-digit number")
    private String manufactureYear;

    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Price per day is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @DecimalMax(value = "99999.99", message = "Price must not exceed 99,999.99")
    private BigDecimal pricePerDay;

    @Column(nullable = false)
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 1000, message = "Quantity must not exceed 1000")
    private Integer quantity;

    @Column(nullable = false)
    @NotNull(message = "Available quantity is required")
    @Min(value = 0, message = "Available quantity cannot be negative")
    private Integer availableQuantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "retailer_id", nullable = false)
    @NotNull(message = "Retailer is required")
    private User retailer;

    @Column(nullable = false)
    private Boolean approved = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column
    private LocalDateTime approvedAt;

    @Column(length = 500)
    @Size(max = 500, message = "Approval notes must not exceed 500 characters")
    private String approvalNotes;

    @Column(nullable = false)
    private Boolean available = true;

    @Column(length = 100)
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Column(length = 100)
    @Size(max = 100, message = "District must not exceed 100 characters")
    private String district;

    @Column(length = 500)
    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;

    @Column(length = 20)
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Please provide a valid contact number")
    private String contactNumber;

    @ElementCollection
    @CollectionTable(name = "equipment_images", joinColumns = @JoinColumn(name = "equipment_id"))
    @Column(name = "image_url", length = 500)
    private List<String> imageUrls = new ArrayList<>();

    @Column(length = 1000)
    @Size(max = 1000, message = "Specifications must not exceed 1000 characters")
    private String specifications;

    @Column(length = 500)
    @Size(max = 500, message = "Terms and conditions must not exceed 500 characters")
    private String termsAndConditions;

    @Column(nullable = false)
    private Boolean requiresOperator = false;

    @Column(precision = 8, scale = 2)
    @DecimalMin(value = "0.00", message = "Operator cost cannot be negative")
    @DecimalMax(value = "9999.99", message = "Operator cost must not exceed 9,999.99")
    private BigDecimal operatorCostPerDay;

    @Column(nullable = false)
    private Boolean requiresDeposit = false;

    @Column(precision = 10, scale = 2)
    @DecimalMin(value = "0.00", message = "Deposit amount cannot be negative")
    @DecimalMax(value = "99999.99", message = "Deposit amount must not exceed 99,999.99")
    private BigDecimal depositAmount;

    @Column(nullable = false)
    @Min(value = 1, message = "Minimum rental days must be at least 1")
    @Max(value = 365, message = "Minimum rental days must not exceed 365")
    private Integer minimumRentalDays = 1;

    @Column(nullable = false)
    @Min(value = 1, message = "Maximum rental days must be at least 1")
    @Max(value = 365, message = "Maximum rental days must not exceed 365")
    private Integer maximumRentalDays = 30;

    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Rental> rentals = new ArrayList<>();

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public Equipment() {}

    public Equipment(String name, String description, EquipmentType type, BigDecimal pricePerDay, Integer quantity, User retailer) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.pricePerDay = pricePerDay;
        this.quantity = quantity;
        this.availableQuantity = quantity;
        this.retailer = retailer;
    }

    // Business methods
    public boolean isAvailableForRental() {
        return approved && available && availableQuantity > 0;
    }

    public boolean canRentQuantity(int requestedQuantity) {
        return isAvailableForRental() && availableQuantity >= requestedQuantity;
    }

    public void reserveQuantity(int quantity) {
        if (!canRentQuantity(quantity)) {
            throw new IllegalStateException("Cannot reserve " + quantity + " units. Available: " + availableQuantity);
        }
        this.availableQuantity -= quantity;
    }

    public void releaseQuantity(int quantity) {
        this.availableQuantity = Math.min(this.quantity, this.availableQuantity + quantity);
    }

    public void approve(User admin, String notes) {
        this.approved = true;
        this.approvedBy = admin;
        this.approvedAt = LocalDateTime.now();
        this.approvalNotes = notes;
    }

    public void reject(User admin, String notes) {
        this.approved = false;
        this.approvedBy = admin;
        this.approvedAt = LocalDateTime.now();
        this.approvalNotes = notes;
    }

    public BigDecimal calculateTotalCost(int days, int quantity) {
        BigDecimal equipmentCost = pricePerDay.multiply(BigDecimal.valueOf(days)).multiply(BigDecimal.valueOf(quantity));
        
        if (requiresOperator && operatorCostPerDay != null) {
            BigDecimal operatorCost = operatorCostPerDay.multiply(BigDecimal.valueOf(days)).multiply(BigDecimal.valueOf(quantity));
            equipmentCost = equipmentCost.add(operatorCost);
        }
        
        return equipmentCost;
    }

    public boolean isOwnedBy(User user) {
        return retailer != null && retailer.equals(user);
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

    public User getRetailer() {
        return retailer;
    }

    public void setRetailer(User retailer) {
        this.retailer = retailer;
    }

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public User getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(User approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public String getApprovalNotes() {
        return approvalNotes;
    }

    public void setApprovalNotes(String approvalNotes) {
        this.approvalNotes = approvalNotes;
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

    public List<Rental> getRentals() {
        return rentals;
    }

    public void setRentals(List<Rental> rentals) {
        this.rentals = rentals;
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
        Equipment equipment = (Equipment) o;
        return Objects.equals(id, equipment.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Equipment{" +
                "id=" + id +
                ", name=\'" + name + "\'" +
                ", type=" + type +
                ", pricePerDay=" + pricePerDay +
                ", quantity=" + quantity +
                ", availableQuantity=" + availableQuantity +
                ", approved=" + approved +
                ", available=" + available +
                "}";
    }
}


