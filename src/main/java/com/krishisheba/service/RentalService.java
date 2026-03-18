package com.krishisheba.service;

import com.krishisheba.dto.RentalDto;
import com.krishisheba.dto.RentalRequest;
import com.krishisheba.model.*;
import com.krishisheba.repository.EquipmentRepository;
import com.krishisheba.repository.RentalRepository;
import com.krishisheba.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for Rental entity operations.
 * Handles rental booking, status management, and business logic.
 */
@Service
@Transactional
public class RentalService {

    private final RentalRepository rentalRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;
    private final EquipmentService equipmentService;

    @Autowired
    public RentalService(RentalRepository rentalRepository, 
                        EquipmentRepository equipmentRepository,
                        UserRepository userRepository,
                        EquipmentService equipmentService) {
        this.rentalRepository = rentalRepository;
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
        this.equipmentService = equipmentService;
    }

    /**
     * Create a new rental booking
     */
    public RentalDto createRental(RentalRequest rentalRequest, Long farmerId) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found"));

        Equipment equipment = equipmentRepository.findById(rentalRequest.getEquipmentId())
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));

        // Validate equipment availability
        if (!equipment.isAvailableForRental()) {
            throw new IllegalArgumentException("Equipment is not available for rental");
        }

        // Check if requested quantity is available
        if (!equipment.canRentQuantity(rentalRequest.getQuantity())) {
            throw new IllegalArgumentException("Requested quantity is not available");
        }

        // Check for conflicting rentals
        List<Rental> conflictingRentals = rentalRepository.findConflictingRentals(
                equipment, rentalRequest.getStartDate().atStartOfDay(), rentalRequest.getEndDate().atTime(23, 59, 59));
        
        Integer bookedQuantity = rentalRepository.getBookedQuantityForPeriod(
                equipment, rentalRequest.getStartDate().atStartOfDay(), rentalRequest.getEndDate().atTime(23, 59, 59));
        
        if (bookedQuantity == null) bookedQuantity = 0;
        
        if (equipment.getAvailableQuantity() - bookedQuantity < rentalRequest.getQuantity()) {
            throw new IllegalArgumentException("Equipment is not available for the requested dates");
        }

        // Validate rental duration
        long rentalDays = java.time.temporal.ChronoUnit.DAYS.between(
                rentalRequest.getStartDate(), rentalRequest.getEndDate()) + 1;
        
        if (rentalDays < equipment.getMinimumRentalDays()) {
            throw new IllegalArgumentException("Rental duration must be at least " + 
                                             equipment.getMinimumRentalDays() + " days");
        }
        
        if (rentalDays > equipment.getMaximumRentalDays()) {
            throw new IllegalArgumentException("Rental duration cannot exceed " + 
                                             equipment.getMaximumRentalDays() + " days");
        }

        // Create rental
        Rental rental = new Rental();
        rental.setFarmer(farmer);
        rental.setEquipment(equipment);
        rental.setStartDate(rentalRequest.getStartDate());
        rental.setEndDate(rentalRequest.getEndDate());
        rental.setQuantity(rentalRequest.getQuantity());
        rental.setStatus(RentalStatus.PENDING);
        
        // Set delivery information
        rental.setRequiresDelivery(rentalRequest.getRequiresDelivery());
        if (Boolean.TRUE.equals(rentalRequest.getRequiresDelivery())) {
            rental.setDeliveryAddress(rentalRequest.getDeliveryAddress());
            rental.setDeliveryCity(rentalRequest.getDeliveryCity());
            rental.setDeliveryDistrict(rentalRequest.getDeliveryDistrict());
            rental.setContactNumber(rentalRequest.getContactNumber());
            // Calculate delivery cost (this could be based on distance, etc.)
            rental.setDeliveryCost(calculateDeliveryCost(equipment, rentalRequest));
        }
        
        // Set operator information
        rental.setRequiresOperator(rentalRequest.getRequiresOperator());
        if (Boolean.TRUE.equals(rentalRequest.getRequiresOperator()) && equipment.getOperatorCostPerDay() != null) {
            rental.setOperatorCost(equipment.getOperatorCostPerDay()
                    .multiply(BigDecimal.valueOf(rentalDays))
                    .multiply(BigDecimal.valueOf(rentalRequest.getQuantity())));
        }
        
        // Set deposit information
        if (equipment.getRequiresDeposit() && equipment.getDepositAmount() != null) {
            rental.setDepositAmount(equipment.getDepositAmount()
                    .multiply(BigDecimal.valueOf(rentalRequest.getQuantity())));
        }
        
        rental.setNotes(rentalRequest.getNotes());
        
        // Calculate total cost
        rental.setTotalCost(rental.calculateTotalCost());
        
        // Set payment status
        rental.setPaymentStatus(PaymentStatus.PENDING);
        rental.setPaidAmount(BigDecimal.ZERO);

        Rental savedRental = rentalRepository.save(rental);
        return convertToDto(savedRental);
    }

    /**
     * Get rental by ID
     */
    @Transactional(readOnly = true)
    public Optional<RentalDto> findById(Long id) {
        return rentalRepository.findById(id).map(this::convertToDto);
    }

    /**
     * Get rentals by farmer
     */
    @Transactional(readOnly = true)
    public Page<RentalDto> getRentalsByFarmer(Long farmerId, Pageable pageable) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found"));
        
        return rentalRepository.findByFarmer(farmer, pageable).map(this::convertToDto);
    }

    /**
     * Get rentals by retailer
     */
    @Transactional(readOnly = true)
    public Page<RentalDto> getRentalsByRetailer(Long retailerId, Pageable pageable) {
        User retailer = userRepository.findById(retailerId)
                .orElseThrow(() -> new IllegalArgumentException("Retailer not found"));
        
        return rentalRepository.findByRetailer(retailer, pageable).map(this::convertToDto);
    }

    /**
     * Get rentals by status
     */
    @Transactional(readOnly = true)
    public Page<RentalDto> getRentalsByStatus(RentalStatus status, Pageable pageable) {
        return rentalRepository.findByStatus(status, pageable).map(this::convertToDto);
    }

    /**
     * Get active rentals
     */
    @Transactional(readOnly = true)
    public List<RentalDto> getActiveRentals() {
        List<RentalStatus> activeStatuses = Arrays.asList(
                RentalStatus.CONFIRMED, RentalStatus.DELIVERED, RentalStatus.ACTIVE);
        
        return rentalRepository.findByStatusIn(activeStatuses).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get overdue rentals
     */
    @Transactional(readOnly = true)
    public List<RentalDto> getOverdueRentals() {
        List<RentalStatus> activeStatuses = Arrays.asList(
                RentalStatus.CONFIRMED, RentalStatus.DELIVERED, RentalStatus.ACTIVE);
        
        return rentalRepository.findOverdueRentals(LocalDate.now(), activeStatuses).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Confirm rental (after payment)
     */
    public void confirmRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));

        if (!rental.canBeConfirmed()) {
            throw new IllegalStateException("Rental cannot be confirmed in current state");
        }

        rental.confirm();
        rentalRepository.save(rental);
    }

    /**
     * Deliver equipment
     */
    public void deliverEquipment(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));

        if (!rental.canBeDelivered()) {
            throw new IllegalStateException("Equipment cannot be delivered in current state");
        }

        rental.deliver();
        rentalRepository.save(rental);
    }

    /**
     * Activate rental (equipment in use)
     */
    public void activateRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));

        rental.activate();
        rentalRepository.save(rental);
    }

    /**
     * Complete rental (equipment returned)
     */
    public void completeRental(Long rentalId, String returnNotes) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));

        if (!rental.canBeReturned()) {
            throw new IllegalStateException("Rental cannot be completed in current state");
        }

        rental.complete();
        rental.setReturnNotes(returnNotes);
        
        // Release equipment quantity
        equipmentService.releaseEquipment(rental.getEquipment().getId(), rental.getQuantity());
        
        rentalRepository.save(rental);
    }

    /**
     * Cancel rental
     */
    public void cancelRental(Long rentalId, Long userId, String reason) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!rental.canBeCancelled()) {
            throw new IllegalStateException("Rental cannot be cancelled in current state");
        }

        // Check if user has permission to cancel
        if (!rental.belongsToFarmer(user) && !rental.belongsToRetailer(user)) {
            throw new IllegalArgumentException("You don't have permission to cancel this rental");
        }

        rental.cancel(user, reason);
        
        // Release equipment quantity if it was reserved
        if (rental.getStatus() == RentalStatus.CONFIRMED) {
            equipmentService.releaseEquipment(rental.getEquipment().getId(), rental.getQuantity());
        }
        
        rentalRepository.save(rental);
    }

    /**
     * Process payment
     */
    public void processPayment(Long rentalId, String paymentMethod, String paymentReference, BigDecimal amount) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));

        rental.processPayment(paymentMethod, paymentReference, amount);
        
        // Reserve equipment quantity if payment is complete
        if (rental.isFullyPaid()) {
            equipmentService.reserveEquipment(rental.getEquipment().getId(), rental.getQuantity());
        }
        
        rentalRepository.save(rental);
    }

    /**
     * Report damage
     */
    public void reportDamage(Long rentalId, String damageReport, BigDecimal damageCost) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));

        rental.reportDamage(damageReport, damageCost);
        rentalRepository.save(rental);
    }

    /**
     * Process refund
     */
    public void processRefund(Long rentalId, BigDecimal refundAmount) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));

        rental.processRefund(refundAmount);
        rentalRepository.save(rental);
    }

    /**
     * Get rental statistics
     */
    @Transactional(readOnly = true)
    public RentalStatistics getRentalStatistics() {
        long totalRentals = rentalRepository.count();
        long activeRentals = rentalRepository.countByStatus(RentalStatus.ACTIVE);
        long completedRentals = rentalRepository.countByStatus(RentalStatus.COMPLETED);
        long cancelledRentals = rentalRepository.countByStatus(RentalStatus.CANCELLED);
        
        BigDecimal totalRevenue = rentalRepository.getTotalRevenue();
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;
        
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
        BigDecimal monthlyRevenue = rentalRepository.getTotalRevenueForPeriod(lastMonth, LocalDateTime.now());
        if (monthlyRevenue == null) monthlyRevenue = BigDecimal.ZERO;
        
        Double averageDuration = rentalRepository.getAverageRentalDuration();
        if (averageDuration == null) averageDuration = 0.0;

        return new RentalStatistics(totalRentals, activeRentals, completedRentals, cancelledRentals,
                                  totalRevenue, monthlyRevenue, averageDuration);
    }

    /**
     * Calculate delivery cost
     */
    private BigDecimal calculateDeliveryCost(Equipment equipment, RentalRequest request) {
        // Simple calculation - in real implementation, this could be based on distance
        // For now, return a fixed amount
        return new BigDecimal("500.00"); // 500 BDT delivery cost
    }

    /**
     * Convert Rental entity to RentalDto
     */
    private RentalDto convertToDto(Rental rental) {
        RentalDto dto = new RentalDto();
        dto.setId(rental.getId());
        
        if (rental.getFarmer() != null) {
            dto.setFarmerId(rental.getFarmer().getId());
            dto.setFarmerName(rental.getFarmer().getFullName() != null ? 
                             rental.getFarmer().getFullName() : rental.getFarmer().getUsername());
            dto.setFarmerContact(rental.getFarmer().getPhoneNumber());
        }
        
        if (rental.getEquipment() != null) {
            dto.setEquipmentId(rental.getEquipment().getId());
            dto.setEquipmentName(rental.getEquipment().getName());
            dto.setEquipmentType(rental.getEquipment().getType().getDisplayName());
            
            if (rental.getEquipment().getRetailer() != null) {
                dto.setRetailerId(rental.getEquipment().getRetailer().getId());
                dto.setRetailerName(rental.getEquipment().getRetailer().getFullName() != null ? 
                                   rental.getEquipment().getRetailer().getFullName() : 
                                   rental.getEquipment().getRetailer().getUsername());
                dto.setRetailerContact(rental.getEquipment().getRetailer().getPhoneNumber());
            }
        }
        
        dto.setStartDate(rental.getStartDate());
        dto.setEndDate(rental.getEndDate());
        dto.setQuantity(rental.getQuantity());
        dto.setStatus(rental.getStatus());
        dto.setTotalCost(rental.getTotalCost());
        dto.setDepositAmount(rental.getDepositAmount());
        dto.setPaidAmount(rental.getPaidAmount());
        dto.setPaymentStatus(rental.getPaymentStatus());
        dto.setPaymentMethod(rental.getPaymentMethod());
        dto.setPaymentReference(rental.getPaymentReference());
        dto.setPaymentDate(rental.getPaymentDate());
        dto.setDeliveryAddress(rental.getDeliveryAddress());
        dto.setDeliveryCity(rental.getDeliveryCity());
        dto.setDeliveryDistrict(rental.getDeliveryDistrict());
        dto.setContactNumber(rental.getContactNumber());
        dto.setRequiresDelivery(rental.getRequiresDelivery());
        dto.setDeliveryCost(rental.getDeliveryCost());
        dto.setRequiresOperator(rental.getRequiresOperator());
        dto.setOperatorCost(rental.getOperatorCost());
        dto.setDeliveredAt(rental.getDeliveredAt());
        dto.setReturnedAt(rental.getReturnedAt());
        dto.setNotes(rental.getNotes());
        dto.setCancellationReason(rental.getCancellationReason());
        dto.setCancelledAt(rental.getCancelledAt());
        
        if (rental.getCancelledBy() != null) {
            dto.setCancelledByName(rental.getCancelledBy().getFullName() != null ? 
                                  rental.getCancelledBy().getFullName() : 
                                  rental.getCancelledBy().getUsername());
        }
        
        dto.setReturnNotes(rental.getReturnNotes());
        dto.setDamageReport(rental.getDamageReport());
        dto.setDamageCost(rental.getDamageCost());
        dto.setDepositRefunded(rental.getDepositRefunded());
        dto.setRefundedAmount(rental.getRefundedAmount());
        dto.setRefundedAt(rental.getRefundedAt());
        dto.setCreatedAt(rental.getCreatedAt());
        dto.setUpdatedAt(rental.getUpdatedAt());
        
        return dto;
    }

    /**
     * Inner class for rental statistics
     */
    public static class RentalStatistics {
        private final long totalRentals;
        private final long activeRentals;
        private final long completedRentals;
        private final long cancelledRentals;
        private final BigDecimal totalRevenue;
        private final BigDecimal monthlyRevenue;
        private final double averageDuration;

        public RentalStatistics(long totalRentals, long activeRentals, long completedRentals, 
                              long cancelledRentals, BigDecimal totalRevenue, BigDecimal monthlyRevenue,
                              double averageDuration) {
            this.totalRentals = totalRentals;
            this.activeRentals = activeRentals;
            this.completedRentals = completedRentals;
            this.cancelledRentals = cancelledRentals;
            this.totalRevenue = totalRevenue;
            this.monthlyRevenue = monthlyRevenue;
            this.averageDuration = averageDuration;
        }

        // Getters
        public long getTotalRentals() { return totalRentals; }
        public long getActiveRentals() { return activeRentals; }
        public long getCompletedRentals() { return completedRentals; }
        public long getCancelledRentals() { return cancelledRentals; }
        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public BigDecimal getMonthlyRevenue() { return monthlyRevenue; }
        public double getAverageDuration() { return averageDuration; }
    }
}

