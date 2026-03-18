package com.krishisheba.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.CrossOrigin;

/**
 * Controller for the How It Works page.
 * Serves the static page explaining KrishiSheba's process and functionality.
 */
@Controller

public class HowItWorksController {
    
    /**
     * Display the How It Works page
     */
    @GetMapping("/how-it-works")
    public String howItWorks() {
        return "how-it-works";
    }
}
