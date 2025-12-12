/**
 * Trainer.java
 * Model class representing gym trainers/instructors
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Trainer entity class - represents personal trainers and instructors
 * employed by the gym
 */
public class Trainer {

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
    private String specialization;            // Area of expertise
    private String certification;             // Professional certifications
    private LocalDate hireDate;               // Date hired
    private double salary;                    // Monthly salary
    private String status;                    // Status: active/inactive/on_leave
    private String notes;                     // Additional notes
    private LocalDateTime createdAt;          // Creation timestamp
    private LocalDateTime updatedAt;          // Last update timestamp

    // =========================================================================
    // CONSTRUCTORS
    // =========================================================================

    /**
     * Default constructor
     */
    public Trainer() {
        this.status = "active";
        this.salary = 0.0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Parameterized constructor for creating new trainers
     *
     * @param firstName      First name
     * @param lastName       Last name
     * @param email          Email address
     * @param phone          Phone number
     * @param specialization Area of expertise
     */
    public Trainer(String firstName, String lastName, String email,
                   String phone, String specialization) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.specialization = specialization;
    }

    /**
     * Full constructor with all fields
     */
    public Trainer(int id, String firstName, String lastName, String email,
                   String phone, String address, LocalDate dateOfBirth,
                   String gender, String specialization, String certification,
                   LocalDate hireDate, double salary, String status, String notes,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.specialization = specialization;
        this.certification = certification;
        this.hireDate = hireDate;
        this.salary = salary;
        this.status = status;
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

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getCertification() {
        return certification;
    }

    public void setCertification(String certification) {
        this.certification = certification;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Get full name of the trainer
     * @return full name (first + last)
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Check if trainer is currently active
     * @return true if status is active
     */
    public boolean isActive() {
        return "active".equalsIgnoreCase(this.status);
    }

    /**
     * Check if trainer is on leave
     * @return true if status is on_leave
     */
    public boolean isOnLeave() {
        return "on_leave".equalsIgnoreCase(this.status);
    }

    /**
     * Get formatted salary string
     * @return formatted salary with currency symbol
     */
    public String getFormattedSalary() {
        return String.format("$%.2f", salary);
    }

    /**
     * Get certifications as array
     * @return array of certification strings
     */
    public String[] getCertificationsArray() {
        if (certification != null && !certification.isEmpty()) {
            return certification.split(",\\s*");
        }
        return new String[0];
    }

    /**
     * Calculate age based on date of birth
     * @return age in years, or -1 if DOB not set
     */
    public int getAge() {
        if (dateOfBirth != null) {
            return LocalDate.now().getYear() - dateOfBirth.getYear();
        }
        return -1;
    }

    @Override
    public String toString() {
        return getFullName() + " (" + specialization + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Trainer trainer = (Trainer) o;
        return id == trainer.id;
    }

    @Override
    public int hashCode() {
        return 31 * id;
    }
}
