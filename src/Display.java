/*
 * File: Display.java
 * Shared console formatting, tagged logging and input-validation helpers
 * used by every class in the theme park system.
 */
import java.util.Collection;

/**
 * Utility class for aligned console output, tagged log lines, numbered visitor
 * lists and reusable validation checks. Cannot be instantiated.
 */
public final class Display {

    public static final String LINE =
            "--------------------------------------------------------------------------------";
    public static final String DOUBLE_LINE =
            "================================================================================";

    /** Private constructor prevents instantiation of this utility class */
    private Display() {
    }

    /** Formats one labelled field as an aligned "label : value" row */
    public static String field(String label, Object value) {
        String padded = "  " + label;
        while (padded.length() < 24) {
            padded = padded + " ";
        }
        return padded + ": " + value + "\n";
    }

    /** Prints a tagged log line such as "[SUCCESS] message" */
    public static void log(String tag, String message) {
        System.out.println("[" + tag + "] " + message);
    }

    /** Prints a major section header framed by double lines */
    public static void header(String title) {
        System.out.println(DOUBLE_LINE);
        System.out.println("  " + title);
        System.out.println(DOUBLE_LINE);
    }

    /** Prints a subsection header framed by single lines */
    public static void subHeader(String title) {
        System.out.println(LINE);
        System.out.println("  " + title);
        System.out.println(LINE);
    }

    /** Prints a titled, numbered list of visitors in the order they are kept in */
    public static void printVisitors(String title, Collection<Visitor> visitors) {
        System.out.println("  " + title + " (" + visitors.size() + "):");
        if (visitors.isEmpty()) {
            System.out.println("    (none)");
            return;
        }
        int number = 1;
        for (Visitor v : visitors) {
            System.out.println("    " + number + ". ID " + v.getId() + " | " + v.getName()
                    + " | Age " + v.getAge() + " | " + v.getTicketType());
            number++;
        }
    }

    /** Rejects null or whitespace-only text and returns the trimmed value */
    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    /** Additionally rejects the ',' and ';' delimiters used by backup files */
    public static String requireSafeText(String value, String fieldName) {
        String cleaned = requireText(value, fieldName);
        if (cleaned.contains(",") || cleaned.contains(";")) {
            throw new IllegalArgumentException(fieldName + " cannot contain ',' or ';': " + cleaned);
        }
        return cleaned;
    }

    /** Validates that text is digits only and its length is within range */
    public static String requireDigits(String value, int minLength, int maxLength, String fieldName) {
        String cleaned = requireText(value, fieldName);
        if (cleaned.length() < minLength || cleaned.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " must be " + minLength + " to " + maxLength + " digits: " + value);
        }
        for (int i = 0; i < cleaned.length(); i++) {
            if (cleaned.charAt(i) < '0' || cleaned.charAt(i) > '9') {
                throw new IllegalArgumentException(fieldName + " must contain digits only: " + value);
            }
        }
        return cleaned;
    }

    /** Validates a numeric identifier (1 to 12 digits) */
    public static String requireNumericId(String id, String fieldName) {
        return requireDigits(id, 1, 12, fieldName);
    }

    /** Validates a phone number (8 to 15 digits) */
    public static String requirePhone(String phone, String fieldName) {
        return requireDigits(phone, 8, 15, fieldName);
    }

    /** Validates that an integer lies within an inclusive range */
    public static int requireRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                    fieldName + " must be between " + min + " and " + max + ": " + value);
        }
        return value;
    }

    /** Matches text case-insensitively against fixed options; returns the canonical spelling */
    public static String requireOption(String value, String[] options, String fieldName) {
        String cleaned = requireText(value, fieldName);
        String allowed = "";
        for (String option : options) {
            if (option.compareToIgnoreCase(cleaned) == 0) {
                return option;
            }
            allowed = allowed + (allowed.isEmpty() ? "" : ", ") + option;
        }
        throw new IllegalArgumentException(fieldName + " must be one of [" + allowed + "]: " + value);
    }
}
