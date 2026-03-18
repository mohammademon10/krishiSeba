package com.krishisheba.model;

/**
 * Enumeration of agricultural equipment types available in the KrishiSheba system.
 * 
 * This enum categorizes different types of agricultural equipment that can be
 * rented through the platform. Each type has a display name and description
 * to help users understand the equipment category.
 */
public enum EquipmentType {
    /**
     * Tractors - Primary farming vehicles for various agricultural operations
     */
    TRACTOR("Tractor", "Primary farming vehicles for plowing, tilling, and other field operations"),
    
    /**
     * Harvesters - Equipment for harvesting crops
     */
    HARVESTER("Harvester", "Machines for harvesting various crops including rice, wheat, and corn"),
    
    /**
     * Plows - Equipment for breaking and turning over soil
     */
    PLOW("Plow", "Equipment for breaking up soil and preparing fields for planting"),
    
    /**
     * Cultivators - Equipment for soil preparation and weed control
     */
    CULTIVATOR("Cultivator", "Tools for soil preparation, weed control, and crop cultivation"),
    
    /**
     * Seeders - Equipment for planting seeds
     */
    SEEDER("Seeder", "Machines for precise seed placement and planting operations"),
    
    /**
     * Sprayers - Equipment for applying pesticides, herbicides, and fertilizers
     */
    SPRAYER("Sprayer", "Equipment for applying pesticides, herbicides, and liquid fertilizers"),
    
    /**
     * Threshers - Equipment for separating grain from crops
     */
    THRESHER("Thresher", "Machines for separating grain from harvested crops"),
    
    /**
     * Tillers - Equipment for soil preparation and cultivation
     */
    TILLER("Tiller", "Equipment for breaking up soil and preparing seedbeds"),
    
    /**
     * Mowers - Equipment for cutting grass and crops
     */
    MOWER("Mower", "Equipment for cutting grass, hay, and other crops"),
    
    /**
     * Irrigation equipment - Systems for watering crops
     */
    IRRIGATION("Irrigation Equipment", "Systems and equipment for crop irrigation and water management"),
    
    /**
     * Power tools - Various powered agricultural tools
     */
    POWER_TOOLS("Power Tools", "Various powered tools for agricultural operations"),
    
    /**
     * Transport equipment - Vehicles and equipment for transportation
     */
    TRANSPORT("Transport Equipment", "Vehicles and equipment for transporting crops and materials"),
    
    /**
     * Processing equipment - Equipment for post-harvest processing
     */
    PROCESSING("Processing Equipment", "Equipment for cleaning, sorting, and processing agricultural products"),
    
    /**
     * Other equipment types not covered by specific categories
     */
    OTHER("Other", "Other agricultural equipment not covered by specific categories");

    private final String displayName;
    private final String description;

    EquipmentType(String displayName, String description) {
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
     * Get equipment type by display name (case-insensitive)
     */
    public static EquipmentType fromDisplayName(String displayName) {
        for (EquipmentType type : values()) {
            if (type.displayName.equalsIgnoreCase(displayName)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown equipment type: " + displayName);
    }

    /**
     * Check if this equipment type is a vehicle (requires operator)
     */
    public boolean isVehicle() {
        return this == TRACTOR || this == HARVESTER || this == TRANSPORT;
    }

    /**
     * Check if this equipment type typically requires special training
     */
    public boolean requiresTraining() {
        return this == TRACTOR || this == HARVESTER || this == SPRAYER || this == THRESHER;
    }

    /**
     * Get the typical rental duration category for this equipment type
     */
    public RentalDurationCategory getTypicalRentalDuration() {
        switch (this) {
            case TRACTOR:
            case HARVESTER:
                return RentalDurationCategory.DAILY_TO_WEEKLY;
            case PLOW:
            case CULTIVATOR:
            case SEEDER:
                return RentalDurationCategory.DAILY;
            case IRRIGATION:
            case PROCESSING:
                return RentalDurationCategory.SEASONAL;
            default:
                return RentalDurationCategory.DAILY_TO_WEEKLY;
        }
    }

    /**
     * Enumeration for typical rental duration categories
     */
    public enum RentalDurationCategory {
        HOURLY("Hourly", "Typically rented by the hour"),
        DAILY("Daily", "Typically rented by the day"),
        DAILY_TO_WEEKLY("Daily to Weekly", "Typically rented for days to weeks"),
        SEASONAL("Seasonal", "Typically rented for entire seasons");

        private final String displayName;
        private final String description;

        RentalDurationCategory(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getDescription() {
            return description;
        }
    }
}

