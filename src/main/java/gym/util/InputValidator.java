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


public class InputValidator {


    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+]?[(]?[0-9]{1,4}[)]?[-\\s./0-9]*$"
    );

    private static final Pattern NAME_PATTERN = Pattern.compile(
            "^[a-zA-Z][a-zA-Z\\s'-]*$"
    );

    private static final Pattern USERNAME_PATTERN = Pattern.compile(
            "^[a-zA-Z][a-zA-Z0-9_]{2,29}$"
    );


    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }


    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }


    public static boolean isValidLength(String value, int minLength, int maxLength) {
        if (value == null) {
            return minLength == 0;
        }
        int length = value.trim().length();
        return length >= minLength && length <= maxLength;
    }


    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }


    public static boolean isValidEmailOrEmpty(String email) {
        if (isNullOrEmpty(email)) {
            return true;
        }
        return isValidEmail(email);
    }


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


    public static boolean isValidPhoneOrEmpty(String phone) {
        if (isNullOrEmpty(phone)) {
            return true;
        }
        return isValidPhone(phone);
    }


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


    public static boolean isValidUsername(String username) {
        if (isNullOrEmpty(username)) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username.trim()).matches();
    }


    public static boolean isValidPassword(String password) {
        if (isNullOrEmpty(password)) {
            return false;
        }
        // Minimum 6 characters for simplicity in this demo
        return password.length() >= 6;
    }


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


    public static boolean isValidPositiveInteger(String value) {
        if (!isValidInteger(value)) {
            return false;
        }
        return Integer.parseInt(value.trim()) > 0;
    }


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


    public static boolean isValidPositiveDouble(String value) {
        if (!isValidDouble(value)) {
            return false;
        }
        return Double.parseDouble(value.trim()) > 0;
    }


    public static boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }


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


    public static boolean isNotFutureDate(String dateStr) {
        if (!isValidDate(dateStr)) {
            return false;
        }
        LocalDate date = LocalDate.parse(dateStr.trim());
        return !date.isAfter(LocalDate.now());
    }


    public static boolean isNotPastDate(String dateStr) {
        if (!isValidDate(dateStr)) {
            return false;
        }
        LocalDate date = LocalDate.parse(dateStr.trim());
        return !date.isBefore(LocalDate.now());
    }


    public static boolean isValidDateOfBirth(String dateStr, int minAge) {
        if (!isValidDate(dateStr)) {
            return false;
        }
        LocalDate dob = LocalDate.parse(dateStr.trim());
        LocalDate minDate = LocalDate.now().minusYears(minAge);
        return !dob.isAfter(minDate);
    }


    public static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        // Remove HTML tags and trim
        return input.replaceAll("<[^>]*>", "").trim();
    }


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
