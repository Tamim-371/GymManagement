/**
 * InputValidator.java
 * Utility class for validating user input
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * InputValidator - Provides validation methods for user input
 * Implements proper exception handling for input validation
 */
public class InputValidator {

    // =========================================================================
    // VALIDATION PATTERNS
    // =========================================================================

    // Email pattern (RFC 5322 simplified)
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    // Phone pattern (accepts various formats)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+]?[(]?[0-9]{1,4}[)]?[-\\s./0-9]*$"
    );

    // Name pattern (letters, spaces, hyphens, apostrophes)
    private static final Pattern NAME_PATTERN = Pattern.compile(
            "^[a-zA-Z][a-zA-Z\\s'-]*$"
    );

    // Username pattern (alphanumeric, underscores)
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
            "^[a-zA-Z][a-zA-Z0-9_]{2,29}$"
    );

    // =========================================================================
    // STRING VALIDATION
    // =========================================================================

    /**
     * Check if string is null or empty
     * @param value String to check
     * @return true if null or empty
     */
    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Check if string is not null and not empty
     * @param value String to check
     * @return true if valid (not null and not empty)
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validate string length
     * @param value String to check
     * @param minLength Minimum length
     * @param maxLength Maximum length
     * @return true if length is within range
     */
    public static boolean isValidLength(String value, int minLength, int maxLength) {
        if (value == null) {
            return minLength == 0;
        }
        int length = value.trim().length();
        return length >= minLength && length <= maxLength;
    }

    // =========================================================================
    // EMAIL VALIDATION
    // =========================================================================

    /**
     * Validate email address format
     * @param email Email to validate
     * @return true if valid email format
     */
    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validate email or allow empty
     * @param email Email to validate
     * @return true if valid email or empty
     */
    public static boolean isValidEmailOrEmpty(String email) {
        if (isNullOrEmpty(email)) {
            return true;
        }
        return isValidEmail(email);
    }

    // =========================================================================
    // PHONE VALIDATION
    // =========================================================================

    /**
     * Validate phone number format
     * @param phone Phone number to validate
     * @return true if valid phone format
     */
    public static boolean isValidPhone(String phone) {
        if (isNullOrEmpty(phone)) {
            return false;
        }
        String cleanPhone = phone.replaceAll("[\\s-()]", "");
        if (cleanPhone.length() < 7 || cleanPhone.length() > 15) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Validate phone or allow empty
     * @param phone Phone to validate
     * @return true if valid phone or empty
     */
    public static boolean isValidPhoneOrEmpty(String phone) {
        if (isNullOrEmpty(phone)) {
            return true;
        }
        return isValidPhone(phone);
    }

    // =========================================================================
    // NAME VALIDATION
    // =========================================================================

    /**
     * Validate name (first name or last name)
     * @param name Name to validate
     * @return true if valid name
     */
    public static boolean isValidName(String name) {
        if (isNullOrEmpty(name)) {
            return false;
        }
        String trimmed = name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 50) {
            return false;
        }
        return NAME_PATTERN.matcher(trimmed).matches();
    }

    // =========================================================================
    // USERNAME VALIDATION
    // =========================================================================

    /**
     * Validate username
     * @param username Username to validate
     * @return true if valid username
     */
    public static boolean isValidUsername(String username) {
        if (isNullOrEmpty(username)) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    // =========================================================================
    // PASSWORD VALIDATION
    // =========================================================================

    /**
     * Validate password strength
     * @param password Password to validate
     * @return true if password meets requirements
     */
    public static boolean isValidPassword(String password) {
        if (isNullOrEmpty(password)) {
            return false;
        }
        // Minimum 6 characters for simplicity in this demo
        return password.length() >= 6;
    }

    /**
     * Validate password with specific requirements
     * @param password Password to validate
     * @param minLength Minimum length
     * @param requireUppercase Require at least one uppercase
     * @param requireNumber Require at least one number
     * @param requireSpecial Require at least one special character
     * @return true if password meets all requirements
     */
    public static boolean isValidPassword(String password, int minLength,
                                          boolean requireUppercase, boolean requireNumber,
                                          boolean requireSpecial) {
        if (isNullOrEmpty(password) || password.length() < minLength) {
            return false;
        }

        if (requireUppercase && !password.matches(".*[A-Z].*")) {
            return false;
        }

        if (requireNumber && !password.matches(".*[0-9].*")) {
            return false;
        }

        if (requireSpecial && !password.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            return false;
        }

        return true;
    }

    // =========================================================================
    // NUMERIC VALIDATION
    // =========================================================================

    /**
     * Check if string is a valid integer
     * @param value String to check
     * @return true if valid integer
     */
    public static boolean isValidInteger(String value) {
        if (isNullOrEmpty(value)) {
            return false;
        }
        try {
            Integer.parseInt(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Check if string is a valid positive integer
     * @param value String to check
     * @return true if valid positive integer
     */
    public static boolean isValidPositiveInteger(String value) {
        if (!isValidInteger(value)) {
            return false;
        }
        return Integer.parseInt(value.trim()) > 0;
    }

    /**
     * Check if string is a valid double/decimal
     * @param value String to check
     * @return true if valid decimal
     */
    public static boolean isValidDouble(String value) {
        if (isNullOrEmpty(value)) {
            return false;
        }
        try {
            Double.parseDouble(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Check if string is a valid positive double
     * @param value String to check
     * @return true if valid positive double
     */
    public static boolean isValidPositiveDouble(String value) {
        if (!isValidDouble(value)) {
            return false;
        }
        return Double.parseDouble(value.trim()) > 0;
    }

    /**
     * Check if value is within range
     * @param value Value to check
     * @param min Minimum value
     * @param max Maximum value
     * @return true if within range
     */
    public static boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }

    // =========================================================================
    // DATE VALIDATION
    // =========================================================================

    /**
     * Validate date string
     * @param dateStr Date string in yyyy-MM-dd format
     * @return true if valid date
     */
    public static boolean isValidDate(String dateStr) {
        if (isNullOrEmpty(dateStr)) {
            return false;
        }
        try {
            LocalDate.parse(dateStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Validate date is not in the future
     * @param dateStr Date string
     * @return true if date is today or in the past
     */
    public static boolean isNotFutureDate(String dateStr) {
        if (!isValidDate(dateStr)) {
            return false;
        }
        LocalDate date = LocalDate.parse(dateStr.trim());
        return !date.isAfter(LocalDate.now());
    }

    /**
     * Validate date is not in the past
     * @param dateStr Date string
     * @return true if date is today or in the future
     */
    public static boolean isNotPastDate(String dateStr) {
        if (!isValidDate(dateStr)) {
            return false;
        }
        LocalDate date = LocalDate.parse(dateStr.trim());
        return !date.isBefore(LocalDate.now());
    }

    /**
     * Validate date of birth (must be at least minAge years old)
     * @param dateStr Date of birth string
     * @param minAge Minimum age required
     * @return true if valid date of birth
     */
    public static boolean isValidDateOfBirth(String dateStr, int minAge) {
        if (!isValidDate(dateStr)) {
            return false;
        }
        LocalDate dob = LocalDate.parse(dateStr.trim());
        LocalDate minDate = LocalDate.now().minusYears(minAge);
        return !dob.isAfter(minDate);
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Sanitize input string (remove potentially harmful characters)
     * @param input Input string
     * @return Sanitized string
     */
    public static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        // Remove HTML tags and trim
        return input.replaceAll("<[^>]*>", "").trim();
    }

    /**
     * Format phone number to standard format
     * @param phone Phone number
     * @return Formatted phone number
     */
    public static String formatPhone(String phone) {
        if (isNullOrEmpty(phone)) {
            return "";
        }
        // Remove all non-digits
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() == 10) {
            return String.format("(%s) %s-%s",
                    digits.substring(0, 3),
                    digits.substring(3, 6),
                    digits.substring(6));
        }
        return phone;
    }

    /**
     * Get validation error message for a field
     * @param fieldName Field name
     * @param validationType Type of validation that failed
     * @return Error message
     */
    public static String getErrorMessage(String fieldName, String validationType) {
        switch (validationType.toLowerCase()) {
            case "required":
                return fieldName + " is required.";
            case "email":
                return "Please enter a valid email address.";
            case "phone":
                return "Please enter a valid phone number.";
            case "name":
                return fieldName + " must contain only letters and be 2-50 characters.";
            case "username":
                return "Username must be 3-30 characters and start with a letter.";
            case "password":
                return "Password must be at least 6 characters.";
            case "date":
                return "Please enter a valid date (YYYY-MM-DD).";
            case "number":
                return fieldName + " must be a valid number.";
            case "positive":
                return fieldName + " must be a positive number.";
            default:
                return "Invalid " + fieldName + ".";
        }
    }
}
