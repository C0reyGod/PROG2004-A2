/*
 * File: Display.java
 * Shared console formatting and basic input-validation helpers.
 */
import java.util.Objects;

/**
 * Utility class providing aligned console formatting and reusable validation
 * checks shared across the theme park management system.
 */
public final class Display {

    public static final String LINE =
            "--------------------------------------------------------------------------------";
    public static final String DOUBLE_LINE =
            "================================================================================";

    // Private constructor prevents instantiation of this utility class
    private Display() {
    }

    /**
     * Formats one labelled field row with consistent left padding.
     *
     * @param label field label
     * @param value field value
     * @return formatted single-line string
     */
    public static String field(String label, Object value) {
        return String.format("  %-22s: %s%n", label, value);
    }

    /**
     * Prints a major section header framed by double lines.
     *
     * @param title section title
     */
    public static void header(String title) {
        System.out.println(DOUBLE_LINE);
        System.out.println("  " + title);
        System.out.println(DOUBLE_LINE);
    }

    /**
     * Prints a subsection header framed by single lines.
     *
     * @param title subsection title
     */
    public static void subHeader(String title) {
        System.out.println(LINE);
        System.out.println("  " + title);
        System.out.println(LINE);
    }

    /**
     * Rejects null or whitespace-only text and returns the trimmed value.
     *
     * @param value     text to check
     * @param fieldName descriptive name for error messages
     * @return trimmed non-empty text
     * @throws NullPointerException     if value is null
     * @throws IllegalArgumentException if value is blank
     */
    public static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null.");
        String cleaned = value.trim();
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return cleaned;
    }

    /**
     * Validates text fields stored in comma/semicolon-delimited backups so
     * delimiter characters cannot corrupt saved records.
     *
     * @param value     text to check
     * @param fieldName descriptive name for error messages
     * @return trimmed safe text
     * @throws NullPointerException     if value is null
     * @throws IllegalArgumentException if blank or contains ',' or ';'
     */
    public static String requireSafeText(String value, String fieldName) {
        String cleaned = requireText(value, fieldName);
        if (cleaned.contains(",") || cleaned.contains(";")) {
            throw new IllegalArgumentException(
                    fieldName + " cannot contain ',' or ';': " + cleaned);
        }
        return cleaned;
    }

    /**
     * Validates that an identifier consists exclusively of digits (1-12 chars).
     *
     * @param id        identifier text
     * @param fieldName descriptive name for error messages
     * @return trimmed numeric identifier
     */
    public static String requireNumericId(String id, String fieldName) {
        String cleaned = requireText(id, fieldName);
        if (cleaned.length() > 12) {
            throw new IllegalArgumentException(fieldName + " must be 1 to 12 digits: " + id);
        }
        for (int i = 0; i < cleaned.length(); i++) {
            char ch = cleaned.charAt(i);
            if (ch < '0' || ch > '9') {
                throw new IllegalArgumentException(fieldName + " must contain digits only: " + id);
            }
        }
        return cleaned;
    }

    /**
     * Validates an 8 to 15 digit phone number string.
     *
     * @param phone     phone string
     * @param fieldName descriptive name for error messages
     * @return trimmed digit string
     */
    public static String requirePhone(String phone, String fieldName) {
        String cleaned = requireText(phone, fieldName);
        if (cleaned.length() < 8 || cleaned.length() > 15) {
            throw new IllegalArgumentException(fieldName + " must be 8-15 digits: " + phone);
        }
        for (int i = 0; i < cleaned.length(); i++) {
            char ch = cleaned.charAt(i);
            if (ch < '0' || ch > '9') {
                throw new IllegalArgumentException(fieldName + " must contain digits only: " + phone);
            }
        }
        return cleaned;
    }

    /**
     * Validates an integer within an inclusive range.
     *
     * @param value     value to validate
     * @param min       minimum allowed value
     * @param max       maximum allowed value
     * @param fieldName descriptive name for error messages
     * @return validated value
     */
    public static int requireRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                    fieldName + " must be between " + min + " and " + max + ": " + value);
        }
        return value;
    }
}
