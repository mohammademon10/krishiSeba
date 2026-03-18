package com.krishisheba.controller;

import com.krishisheba.model.User;
import com.krishisheba.model.UserRole;
import com.krishisheba.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DashboardController {
    @Autowired
    private UserRepository userRepository;

    /** Direct admin panel URL */
    @GetMapping("/admin")
    public String adminDashboard(Model model) {
        model.addAttribute("username", "admin");
        model.addAttribute("role", UserRole.ADMIN);
        return "admin-dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String username, Model model) {
        model.addAttribute("username", username);
        UserRole role = UserRole.FARMER;
        if (username != null) {
            var userOpt = userRepository.findByUsernameIgnoreCase(username);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                role = user.getRole();
            }
        }
        model.addAttribute("role", role);
        // Admin check: by role OR by username (handles edge cases)
        if (role == UserRole.ADMIN || "admin".equalsIgnoreCase(username)) {
            return "admin-dashboard";
        } else if (role == UserRole.RETAILER) {
            return "retailer-dashboard";
        } else {
            return "farmer-dashboard";
        }
    }
}
