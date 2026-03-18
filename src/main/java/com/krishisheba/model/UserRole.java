package com.krishisheba.model;

/**
 * Enumeration of user roles in the KrishiSheba system.
 * 
 * Each role has specific permissions and capabilities:
 * - FARMER: Can browse and rent equipment
 * - RETAILER: Can list and manage equipment for rental
 * - ADMIN: Can approve equipment and manage the entire system
 */
public enum UserRole {
    /**
     * Farmer role - Can rent equipment from retailers
     */
    FARMER("Farmer", "Can browse and rent agricultural equipment"),
    
    /**
     * Retailer role - Can list equipment for rental
     */
    RETAILER("Retailer", "Can list and manage equipment for rental"),
    
    /**
     * Admin role - Can manage the entire system
     */
    ADMIN("Admin", "Can approve equipment and manage the system");

    private final String displayName;
    private final String description;

    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Get role by display name (case-insensitive)
     */
    public static UserRole fromDisplayName(String displayName) {
        for (UserRole role : values()) {
            if (role.displayName.equalsIgnoreCase(displayName)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + displayName);
    }
}

