/**
 * Member.java
 * Model class representing gym members
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Member entity class - represents gym members with their personal
 * information and membership details
 */
public class Member {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    private int id;                           // Primary key
    private String firstName;                 // First name
    private String lastName;                  // Last name
    private String email;                     // Email address (unique)
    private String phone;                     // Phone number
    private String address;                   // Physical address
    private LocalDate dateOfBirth;            // Date of birth
    private String gender;                    // Gender: Male/Female/Other
    private String emergencyContact;          // Emergency contact name
    private String emergencyPhone;            // Emergency contact phone
    private int membershipPlanId;             // Foreign key to membership_plans
    private Integer trainerId;                // Foreign key to trainers (nullable)
    private LocalDate joinDate;               // Date joined the gym
    private LocalDate expiryDate;             // Membership expiry date
    private String status;                    // Status: active/inactive/expired/frozen
    private String photoPath;                 // Path to member photo
    private String notes;                     // Additional notes
    private LocalDateTime createdAt;          // Creation timestamp
    private LocalDateTime updatedAt;          // Last update timestamp

    // Transient fields for display purposes (not persisted)
    private String membershipPlanName;        // Name of the membership plan
    private String trainerName;               // Name of assigned trainer

    // =========================================================================
    // CONSTRUCTORS
    // =========================================================================

    /**
     * Default constructor
     */
    public Member() {
        this.status = "active";
        this.joinDate = LocalDate.now();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Parameterized constructor for creating new members
     *
     * @param firstName        First name
     * @param lastName         Last name
     * @param email            Email address
     * @param phone            Phone number
     * @param membershipPlanId Membership plan ID
     */
    public Member(String firstName, String lastName, String email,
                  String phone, int membershipPlanId) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.membershipPlanId = membershipPlanId;
    }

    /**
     * Full constructor with all fields
     */
    public Member(int id, String firstName, String lastName, String email,
                  String phone, String address, LocalDate dateOfBirth,
                  String gender, String emergencyContact, String emergencyPhone,
                  int membershipPlanId, Integer trainerId, LocalDate joinDate,
                  LocalDate expiryDate, String status, String photoPath,
                  String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.emergencyContact = emergencyContact;
        this.emergencyPhone = emergencyPhone;
        this.membershipPlanId = membershipPlanId;
        this.trainerId = trainerId;
        this.joinDate = joinDate;
        this.expiryDate = expiryDate;
        this.status = status;
        this.photoPath = photoPath;
        this.notes = notes;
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

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public String getEmergencyPhone() {
        return emergencyPhone;
    }

    public void setEmergencyPhone(String emergencyPhone) {
        this.emergencyPhone = emergencyPhone;
    }

    public int getMembershipPlanId() {
        return membershipPlanId;
    }

    public void setMembershipPlanId(int membershipPlanId) {
        this.membershipPlanId = membershipPlanId;
    }

    public Integer getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(Integer trainerId) {
        this.trainerId = trainerId;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    public String getMembershipPlanName() {
        return membershipPlanName;
    }

    public void setMembershipPlanName(String membershipPlanName) {
        this.membershipPlanName = membershipPlanName;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Get full name of the member
     * @return full name (first + last)
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Check if membership is currently active
     * @return true if status is active
     */
    public boolean isActive() {
        return "active".equalsIgnoreCase(this.status);
    }

    /**
     * Check if membership has expired
     * @return true if expiry date is in the past
     */
    public boolean isExpired() {
        if (expiryDate == null) {
            return false;
        }
        return LocalDate.now().isAfter(expiryDate);
    }

    /**
     * Check if membership is about to expire (within 7 days)
     * @return true if expiring within 7 days
     */
    public boolean isExpiringSoon() {
        if (expiryDate == null) {
            return false;
        }
        long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        return daysUntilExpiry >= 0 && daysUntilExpiry <= 7;
    }

    /**
     * Get days remaining until membership expires
     * @return number of days, or -1 if already expired
     */
    public long getDaysRemaining() {
        if (expiryDate == null) {
            return -1;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        return Math.max(days, -1);
    }

    /**
     * Calculate age based on date of birth
     * @return age in years, or -1 if DOB not set
     */
    public int getAge() {
        if (dateOfBirth != null) {
            return (int) ChronoUnit.YEARS.between(dateOfBirth, LocalDate.now());
        }
        return -1;
    }

    /**
     * Get membership status display string
     * @return formatted status with days remaining
     */
    public String getMembershipStatusDisplay() {
        if (isExpired()) {
            return "Expired";
        } else if (isExpiringSoon()) {
            return "Expiring in " + getDaysRemaining() + " days";
        } else if (isActive()) {
            return "Active (" + getDaysRemaining() + " days left)";
        }
        return status;
    }

    @Override
    public String toString() {
        return getFullName() + " (ID: " + id + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Member member = (Member) o;
        return id == member.id;
    }

    @Override
    public int hashCode() {
        return 31 * id;
    }
}
