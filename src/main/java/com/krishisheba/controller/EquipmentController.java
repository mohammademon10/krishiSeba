package com.krishisheba.controller;

import com.krishisheba.dto.ApiResponse;
import com.krishisheba.dto.EquipmentDto;
import com.krishisheba.model.EquipmentType;
import com.krishisheba.service.AuthService;
import com.krishisheba.service.EquipmentService;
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
 * REST Controller for equipment operations.
 * Handles equipment listing, search, and management.
 */
@RestController
@RequestMapping("/api/equipment")

public class EquipmentController {

    private final EquipmentService equipmentService;
    private final AuthService authService;

    @Autowired
    public EquipmentController(EquipmentService equipmentService, AuthService authService) {
        this.equipmentService = equipmentService;
        this.authService = authService;
    }

    /**
     * Get all available equipment with pagination
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<EquipmentDto>>> getAllEquipment(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<EquipmentDto> equipment = equipmentService.getAllAvailableEquipment(pageable);
            return ResponseEntity.ok(ApiResponse.success("Equipment retrieved successfully", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve equipment: " + e.getMessage()));
        }
    }

    /**
     * Get equipment by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EquipmentDto>> getEquipmentById(@PathVariable Long id) {
        try {
            Optional<EquipmentDto> equipment = equipmentService.findById(id);
            if (equipment.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success("Equipment found", equipment.get()));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.notFound("Equipment"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve equipment: " + e.getMessage()));
        }
    }

    /**
     * Search equipment with filters
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<EquipmentDto>>> searchEquipment(
            @RequestParam(required = false) EquipmentType type,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<EquipmentDto> equipment = equipmentService.searchEquipment(
                    type, city, district, minPrice, maxPrice, searchTerm, pageable);
            return ResponseEntity.ok(ApiResponse.success("Equipment search completed", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Equipment search failed: " + e.getMessage()));
        }
    }

    /**
     * Get equipment by type
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<ApiResponse<Page<EquipmentDto>>> getEquipmentByType(
            @PathVariable EquipmentType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<EquipmentDto> equipment = equipmentService.getEquipmentByType(type, pageable);
            return ResponseEntity.ok(ApiResponse.success("Equipment by type retrieved", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve equipment by type: " + e.getMessage()));
        }
    }

    /**
     * Get equipment by location
     */
    @GetMapping("/location")
    public ResponseEntity<ApiResponse<List<EquipmentDto>>> getEquipmentByLocation(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district) {
        try {
            List<EquipmentDto> equipment = equipmentService.getEquipmentByLocation(city, district);
            return ResponseEntity.ok(ApiResponse.success("Equipment by location retrieved", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve equipment by location: " + e.getMessage()));
        }
    }

    /**
     * Get equipment types
     */
    @GetMapping("/types")
    public ResponseEntity<ApiResponse<EquipmentType[]>> getEquipmentTypes() {
        try {
            EquipmentType[] types = EquipmentType.values();
            return ResponseEntity.ok(ApiResponse.success("Equipment types retrieved", types));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve equipment types: " + e.getMessage()));
        }
    }

    /**
     * Create new equipment (Retailer only)
     */
    @PostMapping
    @PreAuthorize("hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<EquipmentDto>> createEquipment(@Valid @RequestBody EquipmentDto equipmentDto) {
        try {
            var currentUser = authService.getCurrentUser();
            if (currentUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.unauthorized());
            }

            EquipmentDto createdEquipment = equipmentService.createEquipment(equipmentDto, currentUser.get().getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Equipment created successfully", createdEquipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to create equipment: " + e.getMessage()));
        }
    }

    /**
     * Update equipment (Retailer only - own equipment)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<EquipmentDto>> updateEquipment(
            @PathVariable Long id, @Valid @RequestBody EquipmentDto equipmentDto) {
        try {
            var currentUser = authService.getCurrentUser();
            if (currentUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.unauthorized());
            }

            EquipmentDto updatedEquipment = equipmentService.updateEquipment(id, equipmentDto, currentUser.get().getId());
            return ResponseEntity.ok(ApiResponse.success("Equipment updated successfully", updatedEquipment));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to update equipment: " + e.getMessage()));
        }
    }

    /**
     * Update equipment availability (Retailer only - own equipment)
     */
    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<String>> updateEquipmentAvailability(
            @PathVariable Long id, @RequestParam Boolean available) {
        try {
            var currentUser = authService.getCurrentUser();
            if (currentUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.unauthorized());
            }

            equipmentService.updateAvailability(id, available, currentUser.get().getId());
            return ResponseEntity.ok(ApiResponse.success("Equipment availability updated"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to update equipment availability: " + e.getMessage()));
        }
    }

    /**
     * Delete equipment (Retailer only - own equipment)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<String>> deleteEquipment(@PathVariable Long id) {
        try {
            var currentUser = authService.getCurrentUser();
            if (currentUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.unauthorized());
            }

            equipmentService.deleteEquipment(id, currentUser.get().getId());
            return ResponseEntity.ok(ApiResponse.success("Equipment deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to delete equipment: " + e.getMessage()));
        }
    }

    /**
     * Get equipment by retailer
     */
    @GetMapping("/retailer/{retailerId}")
    public ResponseEntity<ApiResponse<Page<EquipmentDto>>> getEquipmentByRetailer(
            @PathVariable Long retailerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<EquipmentDto> equipment = equipmentService.getEquipmentByRetailer(retailerId, pageable);
            return ResponseEntity.ok(ApiResponse.success("Retailer equipment retrieved", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve retailer equipment: " + e.getMessage()));
        }
    }

    /**
     * Get my equipment (current retailer's equipment)
     */
    @GetMapping("/my-equipment")
    @PreAuthorize("hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<Page<EquipmentDto>>> getMyEquipment(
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
            
            Page<EquipmentDto> equipment = equipmentService.getEquipmentByRetailer(currentUser.get().getId(), pageable);
            return ResponseEntity.ok(ApiResponse.success("My equipment retrieved", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve my equipment: " + e.getMessage()));
        }
    }

    /**
     * Check equipment availability for rental
     */
    @GetMapping("/{id}/availability")
    public ResponseEntity<ApiResponse<Boolean>> checkEquipmentAvailability(
            @PathVariable Long id, @RequestParam Integer quantity) {
        try {
            boolean isAvailable = equipmentService.isEquipmentAvailable(id, quantity);
            return ResponseEntity.ok(ApiResponse.success("Equipment availability checked", isAvailable));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to check equipment availability: " + e.getMessage()));
        }
    }

    /**
     * Get most popular equipment
     */
    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<Page<EquipmentDto>>> getMostPopularEquipment(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<EquipmentDto> equipment = equipmentService.getMostPopularEquipment(pageable);
            return ResponseEntity.ok(ApiResponse.success("Popular equipment retrieved", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve popular equipment: " + e.getMessage()));
        }
    }

    /**
     * Get equipment statistics (Admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<EquipmentService.EquipmentStatistics>> getEquipmentStatistics() {
        try {
            EquipmentService.EquipmentStatistics stats = equipmentService.getEquipmentStatistics();
            return ResponseEntity.ok(ApiResponse.success("Equipment statistics retrieved", stats));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve equipment statistics: " + e.getMessage()));
        }
    }

    /**
     * Get equipment with low availability (Admin/Retailer only)
     */
    @GetMapping("/low-availability")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RETAILER')")
    public ResponseEntity<ApiResponse<List<EquipmentDto>>> getLowAvailabilityEquipment() {
        try {
            List<EquipmentDto> equipment = equipmentService.getLowAvailabilityEquipment();
            return ResponseEntity.ok(ApiResponse.success("Low availability equipment retrieved", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve low availability equipment: " + e.getMessage()));
        }
    }
}

