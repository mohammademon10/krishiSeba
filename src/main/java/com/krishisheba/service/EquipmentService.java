package com.krishisheba.service;

import com.krishisheba.dto.EquipmentDto;
import com.krishisheba.model.Equipment;
import com.krishisheba.model.EquipmentType;
import com.krishisheba.model.User;
import com.krishisheba.repository.EquipmentRepository;
import com.krishisheba.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for Equipment entity operations.
 * Handles equipment management, approval workflow, and business logic.
 */
@Service
@Transactional
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;

    @Autowired
    public EquipmentService(EquipmentRepository equipmentRepository, UserRepository userRepository) {
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create new equipment listing
     */
    public EquipmentDto createEquipment(EquipmentDto equipmentDto, Long retailerId) {
        User retailer = userRepository.findById(retailerId)
                .orElseThrow(() -> new IllegalArgumentException("Retailer not found"));

        Equipment equipment = new Equipment();
        mapDtoToEntity(equipmentDto, equipment);
        equipment.setRetailer(retailer);
        equipment.setApproved(false); // Requires admin approval
        equipment.setAvailable(true);
        equipment.setAvailableQuantity(equipment.getQuantity());

        Equipment savedEquipment = equipmentRepository.save(equipment);
        return convertToDto(savedEquipment);
    }

    /**
     * Update equipment listing
     */
    public EquipmentDto updateEquipment(Long equipmentId, EquipmentDto equipmentDto, Long userId) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));

        // Check if user owns this equipment
        if (!equipment.getRetailer().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only update your own equipment");
        }

        mapDtoToEntity(equipmentDto, equipment);
        
        // If equipment was modified, it needs re-approval
        if (equipment.getApproved()) {
            equipment.setApproved(false);
            equipment.setApprovedBy(null);
            equipment.setApprovedAt(null);
            equipment.setApprovalNotes("Equipment modified - requires re-approval");
        }

        Equipment savedEquipment = equipmentRepository.save(equipment);
        return convertToDto(savedEquipment);
    }

    /**
     * Get equipment by ID
     */
    @Transactional(readOnly = true)
    public Optional<EquipmentDto> findById(Long id) {
        return equipmentRepository.findById(id).map(this::convertToDto);
    }

    /**
     * Get all approved and available equipment
     */
        @Transactional(readOnly = true)
    public Page<EquipmentDto> getAllAvailableEquipment(Pageable pageable) {
        return equipmentRepository.findByApprovedTrueAndAvailableTrue(pageable)
                .map(this::convertToDto);
    }

    /**
     * Get equipment by type
     */
    @Transactional(readOnly = true)
    public Page<EquipmentDto> getEquipmentByType(EquipmentType type, Pageable pageable) {
        return equipmentRepository.findByTypeAndApprovedTrueAndAvailableTrue(type, pageable)
                .map(this::convertToDto);
    }

    /**
     * Get equipment by retailer
     */
    @Transactional(readOnly = true)
    public Page<EquipmentDto> getEquipmentByRetailer(Long retailerId, Pageable pageable) {
        User retailer = userRepository.findById(retailerId)
                .orElseThrow(() -> new IllegalArgumentException("Retailer not found"));
        
        return equipmentRepository.findByRetailer(retailer, pageable)
                .map(this::convertToDto);
    }

    /**
     * Search equipment with filters
     */
    @Transactional(readOnly = true)
    public Page<EquipmentDto> searchEquipment(EquipmentType type, String city, String district,
                                            BigDecimal minPrice, BigDecimal maxPrice,
                                            String searchTerm, Pageable pageable) {
        return equipmentRepository.findWithFilters(type, city, district, minPrice, maxPrice, searchTerm, pageable)
                .map(this::convertToDto);
    }

    /**
     * Get equipment by location
     */
    @Transactional(readOnly = true)
    public List<EquipmentDto> getEquipmentByLocation(String city, String district) {
        List<Equipment> equipment;
        if (city != null && district != null) {
            equipment = equipmentRepository.findByCityIgnoreCaseAndDistrictIgnoreCaseAndApprovedTrueAndAvailableTrue(city, district);
        } else if (city != null) {
            equipment = equipmentRepository.findByCityIgnoreCaseAndApprovedTrueAndAvailableTrue(city);
        } else if (district != null) {
            equipment = equipmentRepository.findByDistrictIgnoreCaseAndApprovedTrueAndAvailableTrue(district);
        } else {
            equipment = equipmentRepository.findByApprovedTrueAndAvailableTrue();
        }
        
        return equipment.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    /**
     * Get pending equipment (for admin approval)
     */
    @Transactional(readOnly = true)
    public Page<EquipmentDto> getPendingEquipment(Pageable pageable) {
        return equipmentRepository.findByApprovedFalse(pageable)
                .map(this::convertToDto);
    }

    /**
     * Approve equipment
     */
    public void approveEquipment(Long equipmentId, Long adminId, String notes) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));
        
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));

        equipment.approve(admin, notes);
        equipmentRepository.save(equipment);
    }

    /**
     * Reject equipment
     */
    public void rejectEquipment(Long equipmentId, Long adminId, String notes) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));
        
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));

        equipment.reject(admin, notes);
        equipmentRepository.save(equipment);
    }

    /**
     * Update equipment availability
     */
    public void updateAvailability(Long equipmentId, Boolean available, Long userId) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));

        // Check if user owns this equipment
        if (!equipment.getRetailer().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only update your own equipment");
        }

        equipment.setAvailable(available);
        equipmentRepository.save(equipment);
    }

    /**
     * Reserve equipment quantity
     */
    public boolean reserveEquipment(Long equipmentId, Integer quantity) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));

        if (!equipment.canRentQuantity(quantity)) {
            return false;
        }

        equipment.reserveQuantity(quantity);
        equipmentRepository.save(equipment);
        return true;
    }

    /**
     * Release equipment quantity
     */
    public void releaseEquipment(Long equipmentId, Integer quantity) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));

        equipment.releaseQuantity(quantity);
        equipmentRepository.save(equipment);
    }

    /**
     * Check equipment availability for specific dates and quantity
     */
    @Transactional(readOnly = true)
    public boolean isEquipmentAvailable(Long equipmentId, Integer requestedQuantity) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));

        return equipment.canRentQuantity(requestedQuantity);
    }

    /**
     * Get equipment statistics
     */
    @Transactional(readOnly = true)
    public EquipmentStatistics getEquipmentStatistics() {
        long totalEquipment = equipmentRepository.count();
        long approvedEquipment = equipmentRepository.countByApprovedTrue();
        long pendingEquipment = equipmentRepository.countByApprovedFalse();
        
        long tractors = equipmentRepository.countByTypeAndApprovedTrue(EquipmentType.TRACTOR);
        long harvesters = equipmentRepository.countByTypeAndApprovedTrue(EquipmentType.HARVESTER);
        long plows = equipmentRepository.countByTypeAndApprovedTrue(EquipmentType.PLOW);
        
        return new EquipmentStatistics(totalEquipment, approvedEquipment, pendingEquipment,
                                     tractors, harvesters, plows);
    }

    /**
     * Get most popular equipment
     */
    @Transactional(readOnly = true)
    public Page<EquipmentDto> getMostPopularEquipment(Pageable pageable) {
        return equipmentRepository.findMostPopularEquipment(pageable)
                .map(this::convertToDto);
    }

    /**
     * Get equipment with low availability
     */
    @Transactional(readOnly = true)
    public List<EquipmentDto> getLowAvailabilityEquipment() {
        return equipmentRepository.findLowAvailabilityEquipment().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Delete equipment
     */
    public void deleteEquipment(Long equipmentId, Long userId) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));

        // Check if user owns this equipment
        if (!equipment.getRetailer().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only delete your own equipment");
        }

        // Check if equipment has active rentals
        // This should be implemented based on business rules

        equipmentRepository.delete(equipment);
    }

    /**
     * Convert Equipment entity to EquipmentDto
     */
    private EquipmentDto convertToDto(Equipment equipment) {
        EquipmentDto dto = new EquipmentDto();
        dto.setId(equipment.getId());
        dto.setName(equipment.getName());
        dto.setDescription(equipment.getDescription());
        dto.setType(equipment.getType());
        dto.setBrand(equipment.getBrand());
        dto.setModel(equipment.getModel());
        dto.setManufactureYear(equipment.getManufactureYear());
        dto.setPricePerDay(equipment.getPricePerDay());
        dto.setQuantity(equipment.getQuantity());
        dto.setAvailableQuantity(equipment.getAvailableQuantity());
        
        if (equipment.getRetailer() != null) {
            dto.setRetailerId(equipment.getRetailer().getId());
            dto.setRetailerName(equipment.getRetailer().getFullName() != null ? 
                               equipment.getRetailer().getFullName() : equipment.getRetailer().getUsername());
            dto.setRetailerContact(equipment.getRetailer().getPhoneNumber());
        }
        
        dto.setApproved(equipment.getApproved());
        dto.setApprovalNotes(equipment.getApprovalNotes());
        dto.setApprovedAt(equipment.getApprovedAt());
        dto.setAvailable(equipment.getAvailable());
        dto.setCity(equipment.getCity());
        dto.setDistrict(equipment.getDistrict());
        dto.setAddress(equipment.getAddress());
        dto.setContactNumber(equipment.getContactNumber());
        dto.setImageUrls(equipment.getImageUrls() != null ? new java.util.ArrayList<>(equipment.getImageUrls()) : new java.util.ArrayList<>());
        dto.setSpecifications(equipment.getSpecifications());
        dto.setTermsAndConditions(equipment.getTermsAndConditions());
        dto.setRequiresOperator(equipment.getRequiresOperator());
        dto.setOperatorCostPerDay(equipment.getOperatorCostPerDay());
        dto.setRequiresDeposit(equipment.getRequiresDeposit());
        dto.setDepositAmount(equipment.getDepositAmount());
        dto.setMinimumRentalDays(equipment.getMinimumRentalDays());
        dto.setMaximumRentalDays(equipment.getMaximumRentalDays());
        dto.setCreatedAt(equipment.getCreatedAt());
        dto.setUpdatedAt(equipment.getUpdatedAt());
        
        return dto;
    }

    /**
     * Map EquipmentDto to Equipment entity
     */
    private void mapDtoToEntity(EquipmentDto dto, Equipment equipment) {
        equipment.setName(dto.getName());
        equipment.setDescription(dto.getDescription());
        equipment.setType(dto.getType());
        equipment.setBrand(dto.getBrand());
        equipment.setModel(dto.getModel());
        equipment.setManufactureYear(dto.getManufactureYear());
        equipment.setPricePerDay(dto.getPricePerDay());
        equipment.setQuantity(dto.getQuantity());
        equipment.setCity(dto.getCity());
        equipment.setDistrict(dto.getDistrict());
        equipment.setAddress(dto.getAddress());
        equipment.setContactNumber(dto.getContactNumber());
        equipment.setImageUrls(dto.getImageUrls());
        equipment.setSpecifications(dto.getSpecifications());
        equipment.setTermsAndConditions(dto.getTermsAndConditions());
        equipment.setRequiresOperator(dto.getRequiresOperator());
        equipment.setOperatorCostPerDay(dto.getOperatorCostPerDay());
        equipment.setRequiresDeposit(dto.getRequiresDeposit());
        equipment.setDepositAmount(dto.getDepositAmount());
        equipment.setMinimumRentalDays(dto.getMinimumRentalDays());
        equipment.setMaximumRentalDays(dto.getMaximumRentalDays());
        
        // Update available quantity if total quantity changed
        if (equipment.getAvailableQuantity() == null || 
            equipment.getAvailableQuantity().equals(equipment.getQuantity())) {
            equipment.setAvailableQuantity(dto.getQuantity());
        }
    }

    /**
     * Inner class for equipment statistics
     */
    public static class EquipmentStatistics {
        private final long totalEquipment;
        private final long approvedEquipment;
        private final long pendingEquipment;
        private final long tractors;
        private final long harvesters;
        private final long plows;

        public EquipmentStatistics(long totalEquipment, long approvedEquipment, long pendingEquipment,
                                 long tractors, long harvesters, long plows) {
            this.totalEquipment = totalEquipment;
            this.approvedEquipment = approvedEquipment;
            this.pendingEquipment = pendingEquipment;
            this.tractors = tractors;
            this.harvesters = harvesters;
            this.plows = plows;
        }

        // Getters
        public long getTotalEquipment() { return totalEquipment; }
        public long getApprovedEquipment() { return approvedEquipment; }
        public long getPendingEquipment() { return pendingEquipment; }
        public long getTractors() { return tractors; }
        public long getHarvesters() { return harvesters; }
        public long getPlows() { return plows; }
    }
}

