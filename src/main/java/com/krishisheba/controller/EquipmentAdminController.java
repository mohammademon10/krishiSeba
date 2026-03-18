package com.krishisheba.controller;

import com.krishisheba.dto.EquipmentDto;
import com.krishisheba.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/equipment")
@PreAuthorize("hasRole('ADMIN')")
public class EquipmentAdminController {
    private final EquipmentService equipmentService;

    @Autowired
    public EquipmentAdminController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    // Show pending equipment approval page
    @GetMapping("/pending")
    public String showPendingEquipment(Model model,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        Page<EquipmentDto> pending = equipmentService.getPendingEquipment(PageRequest.of(page, size));
        model.addAttribute("pendingEquipment", pending.getContent());
        return "equipment/pending";
    }

    // Approve equipment
    @PostMapping("/{id}/approve")
    public String approveEquipment(@PathVariable Long id,
                                   @RequestParam(required = false) String notes) {
        // For now, use adminId = 1L (should use logged-in admin's ID in real app)
        equipmentService.approveEquipment(id, 1L, notes);
        return "redirect:/admin/equipment/pending";
    }

    // Reject equipment
    @PostMapping("/{id}/reject")
    public String rejectEquipment(@PathVariable Long id,
                                  @RequestParam(required = false) String notes) {
        // For now, use adminId = 1L (should use logged-in admin's ID in real app)
        equipmentService.rejectEquipment(id, 1L, notes);
        return "redirect:/admin/equipment/pending";
    }
}
