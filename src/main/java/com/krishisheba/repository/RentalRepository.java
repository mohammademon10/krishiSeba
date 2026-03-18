package com.krishisheba.repository;

import com.krishisheba.model.Equipment;
import com.krishisheba.model.Rental;
import com.krishisheba.model.RentalStatus;
import com.krishisheba.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Rental entity operations.
 * 
 * Provides data access methods for rental management including
 * booking, status tracking, payment processing, and reporting.
 */
@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    /**
     * Find rentals by farmer
     */
    List<Rental> findByFarmer(User farmer);

    /**
     * Find rentals by farmer with pagination
     */
    Page<Rental> findByFarmer(User farmer, Pageable pageable);

    /**
     * Find rentals by farmer and status
     */
    List<Rental> findByFarmerAndStatus(User farmer, RentalStatus status);

    /**
     * Find rentals by farmer and status with pagination
     */
    Page<Rental> findByFarmerAndStatus(User farmer, RentalStatus status, Pageable pageable);

    /**
     * Find rentals by equipment
     */
    List<Rental> findByEquipment(Equipment equipment);

    /**
     * Find rentals by equipment with pagination
     */
    Page<Rental> findByEquipment(Equipment equipment, Pageable pageable);

    /**
     * Find rentals by equipment and status
     */
    List<Rental> findByEquipmentAndStatus(Equipment equipment, RentalStatus status);

    /**
     * Find rentals by equipment retailer
     */
    @Query("SELECT r FROM Rental r WHERE r.equipment.retailer = :retailer")
    List<Rental> findByRetailer(@Param("retailer") User retailer);

    /**
     * Find rentals by equipment retailer with pagination
     */
    @Query("SELECT r FROM Rental r WHERE r.equipment.retailer = :retailer")
    Page<Rental> findByRetailer(@Param("retailer") User retailer, Pageable pageable);

    /**
     * Find rentals by equipment retailer and status
     */
    @Query("SELECT r FROM Rental r WHERE r.equipment.retailer = :retailer AND r.status = :status")
    List<Rental> findByRetailerAndStatus(@Param("retailer") User retailer, @Param("status") RentalStatus status);

    /**
     * Find rentals by equipment retailer and status with pagination
     */
    @Query("SELECT r FROM Rental r WHERE r.equipment.retailer = :retailer AND r.status = :status")
    Page<Rental> findByRetailerAndStatus(@Param("retailer") User retailer, @Param("status") RentalStatus status, Pageable pageable);

    /**
     * Find rentals by status
     */
    List<Rental> findByStatus(RentalStatus status);

    /**
     * Find rentals by status with pagination
     */
    Page<Rental> findByStatus(RentalStatus status, Pageable pageable);

    /**
     * Find active rentals (status = ACTIVE)
     */
    List<Rental> findByStatusIn(List<RentalStatus> statuses);

    /**
     * Find rentals by date range
     */
    List<Rental> findByStartDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Find rentals by date range with pagination
     */
    Page<Rental> findByStartDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    /**
     * Find rentals ending on or before a specific date
     */
    List<Rental> findByEndDateLessThanEqual(LocalDate endDate);

    /**
     * Find overdue rentals (end date passed but not completed)
     */
    @Query("SELECT r FROM Rental r WHERE r.endDate < :currentDate AND r.status IN :activeStatuses")
    List<Rental> findOverdueRentals(@Param("currentDate") LocalDate currentDate, 
                                   @Param("activeStatuses") List<RentalStatus> activeStatuses);

    /**
     * Find rentals created after a specific date
     */
    List<Rental> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Find rentals created between dates
     */
    List<Rental> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Check for conflicting rentals (same equipment, overlapping dates)
     */
    @Query("SELECT r FROM Rental r WHERE r.equipment = :equipment AND " +
           "r.status NOT IN ('CANCELLED', 'COMPLETED') AND " +
           "((r.startDate <= :endDate AND r.endDate >= :startDate))")
    List<Rental> findConflictingRentals(@Param("equipment") Equipment equipment,
                                       @Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);

    /**
     * Check equipment availability for specific dates and quantity
     */
    @Query("SELECT COALESCE(SUM(r.quantity), 0) FROM Rental r WHERE r.equipment = :equipment AND " +
           "r.status NOT IN ('CANCELLED', 'COMPLETED') AND " +
           "((r.startDate <= :endDate AND r.endDate >= :startDate))")
    Integer getBookedQuantityForPeriod(@Param("equipment") Equipment equipment,
                                      @Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);

    /**
     * Find rentals by total cost range
     */
    List<Rental> findByTotalCostBetween(BigDecimal minCost, BigDecimal maxCost);

    /**
     * Find unpaid rentals
     */
    @Query("SELECT r FROM Rental r WHERE r.paidAmount < r.totalCost")
    List<Rental> findUnpaidRentals();

    /**
     * Find fully paid rentals
     */
    @Query("SELECT r FROM Rental r WHERE r.paidAmount >= r.totalCost")
    List<Rental> findFullyPaidRentals();

    /**
     * Find rentals requiring delivery
     */
    List<Rental> findByRequiresDeliveryTrue();

    /**
     * Find rentals requiring operator
     */
    List<Rental> findByRequiresOperatorTrue();

    /**
     * Find rentals with damage reports
     */
    @Query("SELECT r FROM Rental r WHERE r.damageReport IS NOT NULL AND r.damageReport != ''")
    List<Rental> findRentalsWithDamage();

    /**
     * Find rentals with outstanding damage costs
     */
    @Query("SELECT r FROM Rental r WHERE r.damageCost > 0")
    List<Rental> findRentalsWithDamageCost();

    /**
     * Find rentals with unrefunded deposits
     */
    @Query("SELECT r FROM Rental r WHERE r.depositAmount > 0 AND r.depositRefunded = false " +
           "AND r.status = 'COMPLETED'")
    List<Rental> findRentalsWithUnrefundedDeposits();

    /**
     * Count rentals by farmer
     */
    long countByFarmer(User farmer);

    /**
     * Count rentals by equipment retailer
     */
    @Query("SELECT COUNT(r) FROM Rental r WHERE r.equipment.retailer = :retailer")
    long countByRetailer(@Param("retailer") User retailer);

    /**
     * Count rentals by status
     */
    long countByStatus(RentalStatus status);

    /**
     * Count rentals created after a specific date
     */
    long countByCreatedAtAfter(LocalDateTime date);

    /**
     * Count rentals by date range
     */
    long countByStartDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Update rental status
     */
    @Modifying
    @Query("UPDATE Rental r SET r.status = :status WHERE r.id = :rentalId")
    void updateStatus(@Param("rentalId") Long rentalId, @Param("status") RentalStatus status);

    /**
     * Update rental payment information
     */
    @Modifying
    @Query("UPDATE Rental r SET r.paidAmount = :paidAmount, r.paymentMethod = :paymentMethod, " +
           "r.paymentReference = :paymentReference, r.paymentDate = :paymentDate WHERE r.id = :rentalId")
    void updatePaymentInfo(@Param("rentalId") Long rentalId,
                          @Param("paidAmount") BigDecimal paidAmount,
                          @Param("paymentMethod") String paymentMethod,
                          @Param("paymentReference") String paymentReference,
                          @Param("paymentDate") LocalDateTime paymentDate);

    /**
     * Update delivery information
     */
    @Modifying
    @Query("UPDATE Rental r SET r.deliveredAt = :deliveredAt WHERE r.id = :rentalId")
    void updateDeliveryInfo(@Param("rentalId") Long rentalId, @Param("deliveredAt") LocalDateTime deliveredAt);

    /**
     * Update return information
     */
    @Modifying
    @Query("UPDATE Rental r SET r.returnedAt = :returnedAt, r.returnNotes = :returnNotes WHERE r.id = :rentalId")
    void updateReturnInfo(@Param("rentalId") Long rentalId,
                         @Param("returnedAt") LocalDateTime returnedAt,
                         @Param("returnNotes") String returnNotes);

    /**
     * Update damage information
     */
    @Modifying
    @Query("UPDATE Rental r SET r.damageReport = :damageReport, r.damageCost = :damageCost WHERE r.id = :rentalId")
    void updateDamageInfo(@Param("rentalId") Long rentalId,
                         @Param("damageReport") String damageReport,
                         @Param("damageCost") BigDecimal damageCost);

    /**
     * Update refund information
     */
    @Modifying
    @Query("UPDATE Rental r SET r.refundedAmount = :refundedAmount, r.refundedAt = :refundedAt, " +
           "r.depositRefunded = true WHERE r.id = :rentalId")
    void updateRefundInfo(@Param("rentalId") Long rentalId,
                         @Param("refundedAmount") BigDecimal refundedAmount,
                         @Param("refundedAt") LocalDateTime refundedAt);

    /**
     * Get rental statistics by status
     */
    @Query("SELECT r.status, COUNT(r) FROM Rental r GROUP BY r.status")
    List<Object[]> getRentalStatsByStatus();

    /**
     * Get rental revenue by month
     */
    @Query("SELECT YEAR(r.createdAt), MONTH(r.createdAt), SUM(r.totalCost) FROM Rental r " +
           "WHERE r.createdAt >= :startDate AND r.status != 'CANCELLED' " +
           "GROUP BY YEAR(r.createdAt), MONTH(r.createdAt) " +
           "ORDER BY YEAR(r.createdAt), MONTH(r.createdAt)")
    List<Object[]> getRentalRevenueByMonth(@Param("startDate") LocalDateTime startDate);

    /**
     * Get top farmers by rental count
     */
    @Query("SELECT r.farmer, COUNT(r) FROM Rental r GROUP BY r.farmer ORDER BY COUNT(r) DESC")
    Page<Object[]> getTopFarmersByRentalCount(Pageable pageable);

    /**
     * Get top equipment by rental count
     */
    @Query("SELECT r.equipment, COUNT(r) FROM Rental r GROUP BY r.equipment ORDER BY COUNT(r) DESC")
    Page<Object[]> getTopEquipmentByRentalCount(Pageable pageable);

    /**
     * Get average rental duration
     */
    @Query("SELECT AVG(TIMESTAMPDIFF(DAY, r.startDate, r.endDate) + 1) FROM Rental r WHERE r.status != 'CANCELLED'")
    Double getAverageRentalDuration();

    /**
     * Get total revenue
     */
    @Query("SELECT SUM(r.totalCost) FROM Rental r WHERE r.status != 'CANCELLED'")
    BigDecimal getTotalRevenue();

    /**
     * Get total revenue for a specific period
     */
    @Query("SELECT SUM(r.totalCost) FROM Rental r WHERE r.createdAt BETWEEN :startDate AND :endDate " +
           "AND r.status != 'CANCELLED'")
    BigDecimal getTotalRevenueForPeriod(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);

    /**
     * Get farmer's rental history with pagination
     */
    @Query("SELECT r FROM Rental r WHERE r.farmer = :farmer ORDER BY r.createdAt DESC")
    Page<Rental> getFarmerRentalHistory(@Param("farmer") User farmer, Pageable pageable);

    /**
     * Get retailer's rental history with pagination
     */
    @Query("SELECT r FROM Rental r WHERE r.equipment.retailer = :retailer ORDER BY r.createdAt DESC")
    Page<Rental> getRetailerRentalHistory(@Param("retailer") User retailer, Pageable pageable);

    /**
     * Find rentals by farmer and date range
     */
    @Query("SELECT r FROM Rental r WHERE r.farmer = :farmer AND r.startDate BETWEEN :startDate AND :endDate")
    List<Rental> findByFarmerAndDateRange(@Param("farmer") User farmer,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    /**
     * Find rentals by retailer and date range
     */
    @Query("SELECT r FROM Rental r WHERE r.equipment.retailer = :retailer AND r.startDate BETWEEN :startDate AND :endDate")
    List<Rental> findByRetailerAndDateRange(@Param("retailer") User retailer,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);
}

