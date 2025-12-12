/**
 * User.java
 * Model class representing system users (admin, staff, manager)
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.model;

import java.time.LocalDateTime;

/**
 * User entity class - represents staff and administrators in the system
 * Implements proper encapsulation with getters and setters
 */
public class User {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    private int id;                          // Primary key
    private String username;                  // Unique username for login
    private String password;                  // Password (should be hashed in production)
    private String fullName;                  // Full name of the user
    private String role;                      // Role: admin, manager, staff
    private String email;                     // Email address
    private String phone;                     // Phone number
    private boolean isActive;                 // Account status
    private LocalDateTime createdAt;          // Creation timestamp
    private LocalDateTime updatedAt;          // Last update timestamp

    // =========================================================================
    // CONSTRUCTORS
    // =========================================================================

    /**
     * Default constructor
     */
    public User() {
        this.isActive = true;
        this.role = "staff";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Parameterized constructor for creating new users
     *
     * @param username  The unique username
     * @param password  The password
     * @param fullName  The full name
     * @param role      The role (admin/manager/staff)
     */
    public User(String username, String password, String fullName, String role) {
        this();
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    /**
     * Full constructor with all fields
     */
    public User(int id, String username, String password, String fullName,
                String role, String email, String phone, boolean isActive,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.isActive = isActive;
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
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
     * Check if user has admin privileges
     * @return true if user is an admin
     */
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(this.role);
    }

    /**
     * Check if user has manager privileges
     * @return true if user is a manager or admin
     */
    public boolean isManager() {
        return "manager".equalsIgnoreCase(this.role) || isAdmin();
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role='" + role + '\'' +
                ", isActive=" + isActive +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id && username.equals(user.username);
    }

    @Override
    public int hashCode() {
        return 31 * id + (username != null ? username.hashCode() : 0);
    }
}
