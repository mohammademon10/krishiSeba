package com.krishisheba.controller;

import com.krishisheba.dto.ApiResponse;
import com.krishisheba.dto.EquipmentDto;
import com.krishisheba.model.EquipmentType;
import com.krishisheba.service.EquipmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/public/equipment")

public class PublicEquipmentController {

    private final EquipmentService equipmentService;

    public PublicEquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<EquipmentDto>>> getAvailableEquipment(
            @RequestParam(required = false) EquipmentType type,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {
            
        String[] sortParams = sort.split(",");
        String sortField = sortParams[0];
        Sort.Direction sortDirection = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc") ? 
                Sort.Direction.ASC : Sort.Direction.DESC;
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(sortDirection, sortField));
        
        Page<EquipmentDto> result;
        if (type != null || city != null || district != null || minPrice != null || maxPrice != null || search != null) {
            result = equipmentService.searchEquipment(type, city, district, minPrice, maxPrice, search, pageRequest);
        } else {
            result = equipmentService.getAllAvailableEquipment(pageRequest);
        }
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EquipmentDto>> getEquipmentById(@PathVariable Long id) {
        return equipmentService.findById(id)
                .map(dto -> ResponseEntity.ok(ApiResponse.success(dto)))
                .orElse(ResponseEntity.status(404).body(ApiResponse.notFound("Equipment")));
    }
}
