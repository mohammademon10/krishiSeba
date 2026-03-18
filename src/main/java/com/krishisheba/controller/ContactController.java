package com.krishisheba.controller;

import com.krishisheba.dto.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for contact form operations.
 * Handles contact form submissions and inquiries.
 */
@RestController
@RequestMapping("/api/contact")

public class ContactController {

    /**
     * Submit contact form
     */
    @PostMapping
    public ResponseEntity<ApiResponse<String>> submitContactForm(@Valid @RequestBody ContactRequest contactRequest) {
        try {
            // In a real implementation, you would:
            // 1. Save the contact message to database
            // 2. Send email notification to admin
            // 3. Send confirmation email to user
            
            // For now, we'll just log the message and return success
            System.out.println("Contact form submitted:");
            System.out.println("Name: " + contactRequest.getName());
            System.out.println("Email: " + contactRequest.getEmail());
            System.out.println("Subject: " + contactRequest.getSubject());
            System.out.println("Message: " + contactRequest.getMessage());
            
            return ResponseEntity.ok(ApiResponse.success("Thank you for your message! We'll get back to you soon."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to submit contact form: " + e.getMessage()));
        }
    }

    /**
     * Inner class for contact form request
     */
    public static class ContactRequest {
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email address")
        private String email;

        @NotBlank(message = "Subject is required")
        @Size(min = 5, max = 200, message = "Subject must be between 5 and 200 characters")
        private String subject;

        @NotBlank(message = "Message is required")
        @Size(min = 10, max = 1000, message = "Message must be between 10 and 1000 characters")
        private String message;

        // Getters and setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}

