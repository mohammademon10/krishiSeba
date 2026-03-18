package com.krishisheba.repository;

import com.krishisheba.model.Equipment;
import com.krishisheba.model.EquipmentType;
import com.krishisheba.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Equipment entity operations.
 * 
 * Provides data access methods for equipment management including
 * search, filtering, approval workflow, and availability tracking.
 */
@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    /**
     * Find all approved and available equipment
     */
    List<Equipment> findByApprovedTrueAndAvailableTrue();

    /**
     * Find all approved and available equipment with pagination
     */
    @Query("SELECT DISTINCT e FROM Equipment e LEFT JOIN FETCH e.imageUrls WHERE e.approved = true AND e.available = true")
    Page<Equipment> findByApprovedTrueAndAvailableTrue(Pageable pageable);

    /**
     * Find equipment by type
     */
    List<Equipment> findByType(EquipmentType type);

    /**
     * Find approved equipment by type
     */
    List<Equipment> findByTypeAndApprovedTrueAndAvailableTrue(EquipmentType type);

    /**
     * Find approved equipment by type with pagination
     */
    Page<Equipment> findByTypeAndApprovedTrueAndAvailableTrue(EquipmentType type, Pageable pageable);

    /**
     * Find equipment by retailer
     */
    List<Equipment> findByRetailer(User retailer);

    /**
     * Find equipment by retailer with pagination
     */
    Page<Equipment> findByRetailer(User retailer, Pageable pageable);

    /**
     * Find equipment by retailer and approval status
     */
    List<Equipment> findByRetailerAndApproved(User retailer, Boolean approved);

    /**
     * Find equipment by retailer and approval status with pagination
     */
    Page<Equipment> findByRetailerAndApproved(User retailer, Boolean approved, Pageable pageable);

    /**
     * Find pending equipment (not approved)
     */
    List<Equipment> findByApprovedFalse();

    /**
     * Find pending equipment with pagination
     */
    Page<Equipment> findByApprovedFalse(Pageable pageable);

    /**
     * Find approved equipment
     */
    List<Equipment> findByApprovedTrue();

    /**
     * Find approved equipment with pagination
     */
    Page<Equipment> findByApprovedTrue(Pageable pageable);

    /**
     * Find equipment by city (case-insensitive)
     */
    List<Equipment> findByCityIgnoreCaseAndApprovedTrueAndAvailableTrue(String city);

    /**
     * Find equipment by district (case-insensitive)
     */
    List<Equipment> findByDistrictIgnoreCaseAndApprovedTrueAndAvailableTrue(String district);

    /**
     * Find equipment by city and district (case-insensitive)
     */
    List<Equipment> findByCityIgnoreCaseAndDistrictIgnoreCaseAndApprovedTrueAndAvailableTrue(String city, String district);

    /**
     * Find equipment by price range
     */
    @Query("SELECT e FROM Equipment e WHERE e.pricePerDay BETWEEN :minPrice AND :maxPrice " +
           "AND e.approved = true AND e.available = true")
    List<Equipment> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);

    /**
     * Find equipment by price range with pagination
     */
    @Query("SELECT e FROM Equipment e WHERE e.pricePerDay BETWEEN :minPrice AND :maxPrice " +
           "AND e.approved = true AND e.available = true")
    Page<Equipment> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice, Pageable pageable);

    /**
     * Search equipment by name or description (case-insensitive)
     */
    @Query("SELECT e FROM Equipment e WHERE " +
           "(LOWER(e.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND e.approved = true AND e.available = true")
    Page<Equipment> searchEquipment(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Advanced search with multiple criteria
     */
    @Query("SELECT e FROM Equipment e WHERE " +
           "(:type IS NULL OR e.type = :type) AND " +
           "(:city IS NULL OR LOWER(e.city) = LOWER(:city)) AND " +
           "(:district IS NULL OR LOWER(e.district) = LOWER(:district)) AND " +
           "(:minPrice IS NULL OR e.pricePerDay >= :minPrice) AND " +
           "(:maxPrice IS NULL OR e.pricePerDay <= :maxPrice) AND " +
           "(:searchTerm IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "e.approved = true AND e.available = true")
    Page<Equipment> findWithFilters(@Param("type") EquipmentType type,
                                   @Param("city") String city,
                                   @Param("district") String district,
                                   @Param("minPrice") BigDecimal minPrice,
                                   @Param("maxPrice") BigDecimal maxPrice,
                                   @Param("searchTerm") String searchTerm,
                                   Pageable pageable);

    /**
     * Find equipment with available quantity greater than specified amount
     */
    @Query("SELECT e FROM Equipment e WHERE e.availableQuantity >= :minQuantity " +
           "AND e.approved = true AND e.available = true")
    List<Equipment> findByAvailableQuantityGreaterThanEqual(@Param("minQuantity") Integer minQuantity);

    /**
     * Find equipment by brand (case-insensitive)
     */
    List<Equipment> findByBrandIgnoreCaseAndApprovedTrueAndAvailableTrue(String brand);

    /**
     * Find equipment by model (case-insensitive)
     */
    List<Equipment> findByModelIgnoreCaseAndApprovedTrueAndAvailableTrue(String model);

    /**
     * Find equipment by year
     */
    List<Equipment> findByManufactureYearAndApprovedTrueAndAvailableTrue(String manufactureYear);

    /**
     * Find equipment requiring operator
     */
    List<Equipment> findByRequiresOperatorTrueAndApprovedTrueAndAvailableTrue();

    /**
     * Find equipment not requiring operator
     */
    List<Equipment> findByRequiresOperatorFalseAndApprovedTrueAndAvailableTrue();

    /**
     * Find equipment requiring deposit
     */
    List<Equipment> findByRequiresDepositTrueAndApprovedTrueAndAvailableTrue();

    /**
     * Find equipment not requiring deposit
     */
    List<Equipment> findByRequiresDepositFalseAndApprovedTrueAndAvailableTrue();

    /**
     * Count equipment by type
     */
    long countByType(EquipmentType type);

    /**
     * Count approved equipment by type
     */
    long countByTypeAndApprovedTrue(EquipmentType type);

    /**
     * Count equipment by retailer
     */
    long countByRetailer(User retailer);

    /**
     * Count approved equipment by retailer
     */
    long countByRetailerAndApprovedTrue(User retailer);

    /**
     * Count pending equipment
     */
    long countByApprovedFalse();

    /**
     * Count equipment by city
     */
    long countByCityIgnoreCaseAndApprovedTrueAndAvailableTrue(String city);

    /**
     * Count equipment by district
     */
    long countByDistrictIgnoreCaseAndApprovedTrueAndAvailableTrue(String district);

    /**
     * Update equipment approval status
     */
    @Modifying
    @Query("UPDATE Equipment e SET e.approved = :approved, e.approvedBy = :approvedBy, " +
           "e.approvedAt = :approvedAt, e.approvalNotes = :notes WHERE e.id = :equipmentId")
    void updateApprovalStatus(@Param("equipmentId") Long equipmentId,
                             @Param("approved") Boolean approved,
                             @Param("approvedBy") User approvedBy,
                             @Param("approvedAt") LocalDateTime approvedAt,
                             @Param("notes") String notes);

    /**
     * Update equipment availability
     */
    @Modifying
    @Query("UPDATE Equipment e SET e.available = :available WHERE e.id = :equipmentId")
    void updateAvailability(@Param("equipmentId") Long equipmentId, @Param("available") Boolean available);

    /**
     * Update available quantity
     */
    @Modifying
    @Query("UPDATE Equipment e SET e.availableQuantity = :quantity WHERE e.id = :equipmentId")
    void updateAvailableQuantity(@Param("equipmentId") Long equipmentId, @Param("quantity") Integer quantity);

    /**
     * Reserve equipment quantity
     */
    @Modifying
    @Query("UPDATE Equipment e SET e.availableQuantity = e.availableQuantity - :quantity " +
           "WHERE e.id = :equipmentId AND e.availableQuantity >= :quantity")
    int reserveQuantity(@Param("equipmentId") Long equipmentId, @Param("quantity") Integer quantity);

    /**
     * Release equipment quantity
     */
    @Modifying
    @Query("UPDATE Equipment e SET e.availableQuantity = LEAST(e.quantity, e.availableQuantity + :quantity) " +
           "WHERE e.id = :equipmentId")
    void releaseQuantity(@Param("equipmentId") Long equipmentId, @Param("quantity") Integer quantity);

    /**
     * Find equipment created after a specific date
     */
    List<Equipment> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Find recently approved equipment
     */
    List<Equipment> findByApprovedTrueAndApprovedAtAfter(LocalDateTime date);

    /**
     * Get equipment statistics by type
     */
    @Query("SELECT e.type, COUNT(e), AVG(e.pricePerDay) FROM Equipment e " +
           "WHERE e.approved = true GROUP BY e.type")
    List<Object[]> getEquipmentStatsByType();

    /**
     * Get equipment statistics by location
     */
    @Query("SELECT e.district, COUNT(e) FROM Equipment e " +
           "WHERE e.approved = true AND e.district IS NOT NULL " +
           "GROUP BY e.district ORDER BY COUNT(e) DESC")
    List<Object[]> getEquipmentStatsByDistrict();

    /**
     * Find top rated equipment (placeholder for future rating system)
     */
    @Query("SELECT e FROM Equipment e WHERE e.approved = true AND e.available = true " +
           "ORDER BY e.createdAt DESC")
    Page<Equipment> findTopRatedEquipment(Pageable pageable);

    /**
     * Find most popular equipment by rental count
     */
    @Query("SELECT e FROM Equipment e LEFT JOIN e.rentals r " +
           "WHERE e.approved = true AND e.available = true " +
           "GROUP BY e ORDER BY COUNT(r) DESC")
    Page<Equipment> findMostPopularEquipment(Pageable pageable);

    /**
     * Find equipment with low availability (less than 20% of total quantity)
     */
    @Query("SELECT e FROM Equipment e WHERE e.approved = true AND e.available = true " +
           "AND e.availableQuantity < (e.quantity * 0.2)")
    List<Equipment> findLowAvailabilityEquipment();

    /**
     * Find equipment by retailer location
     */
    @Query("SELECT e FROM Equipment e WHERE e.retailer.city = :city " +
           "AND e.approved = true AND e.available = true")
    List<Equipment> findByRetailerCity(@Param("city") String city);

    /**
     * Find equipment by retailer district
     */
    @Query("SELECT e FROM Equipment e WHERE e.retailer.district = :district " +
           "AND e.approved = true AND e.available = true")
    List<Equipment> findByRetailerDistrict(@Param("district") String district);

    /**
     * Find equipment within price range and location
     */
    @Query("SELECT e FROM Equipment e WHERE " +
           "e.pricePerDay BETWEEN :minPrice AND :maxPrice AND " +
           "(:city IS NULL OR LOWER(e.city) = LOWER(:city)) AND " +
           "(:district IS NULL OR LOWER(e.district) = LOWER(:district)) AND " +
           "e.approved = true AND e.available = true")
    Page<Equipment> findByPriceRangeAndLocation(@Param("minPrice") BigDecimal minPrice,
                                               @Param("maxPrice") BigDecimal maxPrice,
                                               @Param("city") String city,
                                               @Param("district") String district,
                                               Pageable pageable);
    long countByApprovedTrue();
}