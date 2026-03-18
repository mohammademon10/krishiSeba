package com.krishisheba.controller;

import com.krishisheba.dto.ApiResponse;
import com.krishisheba.dto.RentalDto;
import com.krishisheba.dto.RentalRequest;
import com.krishisheba.model.RentalStatus;
import com.krishisheba.service.AuthService;
import com.krishisheba.service.RentalService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for rental operations.
 * Handles rental booking, management, and status updates.
 */
@RestController
@RequestMapping("/api/rentals")

public class RentalController {

    private final RentalService rentalService;
    private final AuthService authService;

    @Autowired
    public RentalController(RentalService rentalService, AuthService authService) {
        this.rentalService = rentalService;
        this.authService = authService;
    }

    /**
     * Create new rental booking (Farmer only)
     */
    @PostMapping
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<RentalDto>> createRental(@Valid @RequestBody RentalRequest rentalRequest) {
        try {
            var currentUser = authService.getCurrentUser();
            if (currentUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.unauthorized());
            }

            RentalDto rental = rentalService.createRental(rentalRequest, currentUser.get().getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Rental created successfully", rental));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to create rental: " + e.getMessage()));
        }
    }

    /**
     * Get rental by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('FARMER') or hasRole('RETAILER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RentalDto>> getRentalById(@PathVariable Long id) {
        try {
            Optional<RentalDto> rental = rentalService.findById(id);
            if (rental.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success("Rental found", rental.get()));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.notFound("Rental"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve rental: " + e.getMessage()));
        }
    }

    /**
     * Get my rentals (current farmer's rentals)
     */
    @GetMapping("/my-rentals")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<Page<RentalDto>>> getMyRentals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            var currentUser = authService.getCurrentUser();
            if (currentUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.unauthorized());
            }

            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<RentalDto> rentals = rentalService.getRentalsByFarmer(currentUser.get().getId(), pageable);
            return ResponseEntity.ok(ApiResponse.success("My rentals retrieved", rentals));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve my rentals: " + e.getMessage()));
        }
    }

    /**
     * Get rentals for my equipment (current retailer's rentals)
     */
    @GetMapping("/my-equipment-rentals")
    @PreAuthorize("hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<Page<RentalDto>>> getMyEquipmentRentals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            var currentUser = authService.getCurrentUser();
            if (currentUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.unauthorized());
            }

            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<RentalDto> rentals = rentalService.getRentalsByRetailer(currentUser.get().getId(), pageable);
            return ResponseEntity.ok(ApiResponse.success("Equipment rentals retrieved", rentals));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve equipment rentals: " + e.getMessage()));
        }
    }

    /**
     * Get rentals by farmer (Admin only)
     */
    @GetMapping("/farmer/{farmerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<RentalDto>>> getRentalsByFarmer(
            @PathVariable Long farmerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<RentalDto> rentals = rentalService.getRentalsByFarmer(farmerId, pageable);
            return ResponseEntity.ok(ApiResponse.success("Farmer rentals retrieved", rentals));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve farmer rentals: " + e.getMessage()));
        }
    }

    /**
     * Get rentals by retailer (Admin only)
     */
    @GetMapping("/retailer/{retailerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<RentalDto>>> getRentalsByRetailer(
            @PathVariable Long retailerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<RentalDto> rentals = rentalService.getRentalsByRetailer(retailerId, pageable);
            return ResponseEntity.ok(ApiResponse.success("Retailer rentals retrieved", rentals));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve retailer rentals: " + e.getMessage()));
        }
    }

    /**
     * Get rentals by status (Admin only)
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<RentalDto>>> getRentalsByStatus(
            @PathVariable RentalStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<RentalDto> rentals = rentalService.getRentalsByStatus(status, pageable);
            return ResponseEntity.ok(ApiResponse.success("Rentals by status retrieved", rentals));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve rentals by status: " + e.getMessage()));
        }
    }

    /**
     * Get active rentals (Admin only)
     */
    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<RentalDto>>> getActiveRentals() {
        try {
            List<RentalDto> rentals = rentalService.getActiveRentals();
            return ResponseEntity.ok(ApiResponse.success("Active rentals retrieved", rentals));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve active rentals: " + e.getMessage()));
        }
    }

    /**
     * Get overdue rentals (Admin only)
     */
    @GetMapping("/overdue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<RentalDto>>> getOverdueRentals() {
        try {
            List<RentalDto> rentals = rentalService.getOverdueRentals();
            return ResponseEntity.ok(ApiResponse.success("Overdue rentals retrieved", rentals));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve overdue rentals: " + e.getMessage()));
        }
    }

    /**
     * Confirm rental (Retailer only - for their equipment)
     */
    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<String>> confirmRental(@PathVariable Long id) {
        try {
            rentalService.confirmRental(id);
            return ResponseEntity.ok(ApiResponse.success("Rental confirmed successfully"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to confirm rental: " + e.getMessage()));
        }
    }

    /**
     * Deliver equipment (Retailer only - for their equipment)
     */
    @PatchMapping("/{id}/deliver")
    @PreAuthorize("hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<String>> deliverEquipment(@PathVariable Long id) {
        try {
            rentalService.deliverEquipment(id);
            return ResponseEntity.ok(ApiResponse.success("Equipment delivered successfully"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to deliver equipment: " + e.getMessage()));
        }
    }

    /**
     * Activate rental (Farmer/Retailer)
     */
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('FARMER') or hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<String>> activateRental(@PathVariable Long id) {
        try {
            rentalService.activateRental(id);
            return ResponseEntity.ok(ApiResponse.success("Rental activated successfully"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to activate rental: " + e.getMessage()));
        }
    }

    /**
     * Complete rental (Farmer/Retailer)
     */
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('FARMER') or hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<String>> completeRental(
            @PathVariable Long id, @RequestParam(required = false) String returnNotes) {
        try {
            rentalService.completeRental(id, returnNotes);
            return ResponseEntity.ok(ApiResponse.success("Rental completed successfully"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to complete rental: " + e.getMessage()));
        }
    }

    /**
     * Cancel rental (Farmer/Retailer)
     */
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('FARMER') or hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<String>> cancelRental(
            @PathVariable Long id, @RequestParam String reason) {
        try {
            var currentUser = authService.getCurrentUser();
            if (currentUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.unauthorized());
            }

            rentalService.cancelRental(id, currentUser.get().getId(), reason);
            return ResponseEntity.ok(ApiResponse.success("Rental cancelled successfully"));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to cancel rental: " + e.getMessage()));
        }
    }

    /**
     * Process payment (Farmer only - for their rentals)
     */
    @PostMapping("/{id}/payment")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<String>> processPayment(
            @PathVariable Long id, @RequestBody PaymentRequest paymentRequest) {
        try {
            rentalService.processPayment(id, paymentRequest.getPaymentMethod(), 
                                       paymentRequest.getPaymentReference(), paymentRequest.getAmount());
            return ResponseEntity.ok(ApiResponse.success("Payment processed successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Payment processing failed: " + e.getMessage()));
        }
    }

    /**
     * Report damage (Retailer only - for their equipment)
     */
    @PostMapping("/{id}/damage")
    @PreAuthorize("hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<String>> reportDamage(
            @PathVariable Long id, @RequestBody DamageReportRequest damageRequest) {
        try {
            rentalService.reportDamage(id, damageRequest.getDamageReport(), damageRequest.getDamageCost());
            return ResponseEntity.ok(ApiResponse.success("Damage reported successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to report damage: " + e.getMessage()));
        }
    }

    /**
     * Process refund (Retailer only - for their equipment)
     */
    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<String>> processRefund(
            @PathVariable Long id, @RequestParam BigDecimal refundAmount) {
        try {
            rentalService.processRefund(id, refundAmount);
            return ResponseEntity.ok(ApiResponse.success("Refund processed successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to process refund: " + e.getMessage()));
        }
    }

    /**
     * Get rental statistics (Admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RentalService.RentalStatistics>> getRentalStatistics() {
        try {
            RentalService.RentalStatistics stats = rentalService.getRentalStatistics();
            return ResponseEntity.ok(ApiResponse.success("Rental statistics retrieved", stats));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve rental statistics: " + e.getMessage()));
        }
    }

    /**
     * Inner class for payment request
     */
    public static class PaymentRequest {
        private String paymentMethod;
        private String paymentReference;
        private BigDecimal amount;

        // Getters and setters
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

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }

    /**
     * Inner class for damage report request
     */
    public static class DamageReportRequest {
        private String damageReport;
        private BigDecimal damageCost;

        // Getters and setters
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
    }
}

