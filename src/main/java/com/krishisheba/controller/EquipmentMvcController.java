package com.krishisheba.controller;

import com.krishisheba.dto.EquipmentDto;
import com.krishisheba.model.EquipmentType;
import com.krishisheba.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
public class EquipmentMvcController {

    private final EquipmentService equipmentService;

    @Autowired
    public EquipmentMvcController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping("/equipment")
    public String listEquipment(
            @RequestParam(required = false) EquipmentType type,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            Model model) {

        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<EquipmentDto> equipmentPage;
        if (type != null || city != null || district != null || minPrice != null || maxPrice != null || searchTerm != null) {
            equipmentPage = equipmentService.searchEquipment(type, city, district, minPrice, maxPrice, searchTerm, pageRequest);
        } else {
            equipmentPage = equipmentService.getAllAvailableEquipment(pageRequest);
        }

        // Add filter values to model
        model.addAttribute("equipment", equipmentPage.getContent());
        model.addAttribute("equipmentList", equipmentPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", equipmentPage.getTotalPages());
        model.addAttribute("totalItems", equipmentPage.getTotalElements());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        
        // Add filter options
        model.addAttribute("types", EquipmentType.values());
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedCity", city);
        model.addAttribute("selectedDistrict", district);
        model.addAttribute("selectedMinPrice", minPrice);
        model.addAttribute("selectedMaxPrice", maxPrice);
        model.addAttribute("searchTerm", searchTerm);

        // Add equipment statistics
        model.addAttribute("stats", equipmentService.getEquipmentStatistics());

        return "equipment/list";
    }

    @GetMapping("/equipment/{id}")
    public String viewEquipment(@PathVariable Long id, Model model) {
        return equipmentService.findById(id)
                .map(equipment -> {
                    model.addAttribute("equipment", equipment);
                    model.addAttribute("similarEquipment",
                        equipmentService.getEquipmentByType(equipment.getType(), PageRequest.of(0, 4))
                            .getContent().stream()
                            .filter(e -> !e.getId().equals(id))
                            .toList()
                    );
                    return "equipment/view";
                })
                .orElse("error");
    }

    @GetMapping("/equipment/by-type/{type}")
    public String listByType(@PathVariable EquipmentType type,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "12") int size,
                           Model model) {
        Page<EquipmentDto> equipmentPage = equipmentService.getEquipmentByType(type, PageRequest.of(page, size));
        model.addAttribute("equipment", equipmentPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", equipmentPage.getTotalPages());
        model.addAttribute("type", type);
        return "equipment/by-type";
    }

    @GetMapping("/equipment/popular")
    public String listPopularEquipment(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {
        Page<EquipmentDto> popularEquipment = equipmentService.getMostPopularEquipment(PageRequest.of(page, size));
        model.addAttribute("equipment", popularEquipment.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", popularEquipment.getTotalPages());
        return "equipment/popular";
    }
}
