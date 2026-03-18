
package com.krishisheba.controller;

import com.krishisheba.model.UserRole;

import com.krishisheba.model.User;
import com.krishisheba.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthPageController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, Model model) {
        // Use findByUsernameIgnoreCase from repository
        var userOpt = userRepository.findByUsernameIgnoreCase(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(password, user.getPasswordHash())) {
                model.addAttribute("user", user);
                return "redirect:/dashboard?username=" + user.getUsername();
            }
        }
        model.addAttribute("error", "Invalid username or password");
        return "login";
    }

    @GetMapping("/signup")
    public String signupPage(@RequestParam(value = "role", required = false) String role, Model model) {
        if (role != null) {
            model.addAttribute("selectedRole", role.toUpperCase());
        }
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String username, @RequestParam String password, @RequestParam String email, @RequestParam String role, Model model) {
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            model.addAttribute("error", "Username already exists");
            return "signup";
        }
        UserRole userRole;
        try {
            userRole = UserRole.valueOf(role.toUpperCase());
        } catch (Exception e) {
            model.addAttribute("error", "Invalid role selected");
            return "signup";
        }
        try {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setRole(userRole);
            userRepository.save(user);
            model.asMap().remove("error");
            model.addAttribute("success", "Signup successful! Please log in.");
            return "login";
        } catch (Exception ex) {
            ex.printStackTrace(); // Log the error to the server console
            model.addAttribute("error", "Signup failed: " + ex.getMessage());
            return "signup";
        }
    }
}
