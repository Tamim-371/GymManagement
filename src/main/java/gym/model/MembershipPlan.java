/**
 * MembershipPlan.java
 * Model class representing gym membership plans
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.model;

import java.time.LocalDateTime;

/**
 * MembershipPlan entity class - represents different membership options
 * offered by the gym with pricing and duration information
 */
public class MembershipPlan {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    private int id;                           // Primary key
    private String name;                      // Plan name (e.g., "Premium Monthly")
    private String description;               // Detailed description
    private int durationMonths;               // Duration in months
    private double price;                     // Price in currency
    private String features;                  // Comma-separated features
    private int maxFreezeDays;                // Max days membership can be frozen
    private int guestPasses;                  // Number of guest passes included
    private String status;                    // Status: active/inactive
    private LocalDateTime createdAt;          // Creation timestamp
    private LocalDateTime updatedAt;          // Last update timestamp

    // =========================================================================
    // CONSTRUCTORS
    // =========================================================================

    /**
     * Default constructor
     */
    public MembershipPlan() {
        this.status = "active";
        this.maxFreezeDays = 0;
        this.guestPasses = 0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Parameterized constructor for creating new plans
     *
     * @param name           Plan name
     * @param description    Plan description
     * @param durationMonths Duration in months
     * @param price          Price
     * @param features       Features list
     */
    public MembershipPlan(String name, String description, int durationMonths,
                          double price, String features) {
        this();
        this.name = name;
        this.description = description;
        this.durationMonths = durationMonths;
        this.price = price;
        this.features = features;
    }

    /**
     * Full constructor with all fields
     */
    public MembershipPlan(int id, String name, String description, int durationMonths,
                          double price, String features, int maxFreezeDays,
                          int guestPasses, String status, LocalDateTime createdAt,
                          LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.durationMonths = durationMonths;
        this.price = price;
        this.features = features;
        this.maxFreezeDays = maxFreezeDays;
        this.guestPasses = guestPasses;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // =========================================================================
    // GETTERS AND SETTERS
    // =========================================================================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(int durationMonths) {
        this.durationMonths = durationMonths;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getFeatures() {
        return features;
    }

    public void setFeatures(String features) {
        this.features = features;
    }

    public int getMaxFreezeDays() {
        return maxFreezeDays;
    }

    public void setMaxFreezeDays(int maxFreezeDays) {
        this.maxFreezeDays = maxFreezeDays;
    }

    public int getGuestPasses() {
        return guestPasses;
    }

    public void setGuestPasses(int guestPasses) {
        this.guestPasses = guestPasses;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Check if plan is currently active
     * @return true if status is active
     */
    public boolean isActive() {
        return "active".equalsIgnoreCase(this.status);
    }

    /**
     * Calculate monthly price (for comparison)
     * @return price per month
     */
    public double getMonthlyPrice() {
        if (durationMonths > 0) {
            return price / durationMonths;
        }
        return price;
    }

    /**
     * Get features as array
     * @return array of feature strings
     */
    public String[] getFeaturesArray() {
        if (features != null && !features.isEmpty()) {
            return features.split(",\\s*");
        }
        return new String[0];
    }

    /**
     * Get formatted price string
     * @return formatted price with currency symbol
     */
    public String getFormattedPrice() {
        return String.format("$%.2f", price);
    }

    /**
     * Get duration display string
     * @return formatted duration string
     */
    public String getDurationDisplay() {
        if (durationMonths == 1) {
            return "1 Month";
        } else if (durationMonths == 12) {
            return "1 Year";
        } else {
            return durationMonths + " Months";
        }
    }

    @Override
    public String toString() {
        return name + " - " + getFormattedPrice() + " (" + getDurationDisplay() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MembershipPlan that = (MembershipPlan) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return 31 * id;
    }
}
