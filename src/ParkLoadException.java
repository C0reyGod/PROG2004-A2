/*
 * File: ParkLoadException.java
 * Checked exception thrown when loading a theme park backup fails because the
 * file is missing, unreadable or has no usable PARK header.
 */
import java.util.ArrayList;
import java.util.List;

/**
 * Checked exception that forces callers of ParkIO.load(...) to deal with a
 * failed load explicitly. Can carry the line-level problems found while reading.
 */
public class ParkLoadException extends Exception {

    private final List<String> problems;

    /** Creates the exception with a message and an empty problem list */
    public ParkLoadException(String message) {
        super(message);
        this.problems = new ArrayList<>();
    }

    /** Default constructor: generic "load failed" message and an empty problem list */
    public ParkLoadException() {
        this("Park data could not be loaded.");
    }

    /** Creates the exception with a message and the underlying cause */
    public ParkLoadException(String message, Throwable cause) {
        super(message, cause);
        this.problems = new ArrayList<>();
    }

    /** Attaches the list of line-level problems recorded during loading */
    public ParkLoadException(String message, List<String> problems) {
        super(message);
        this.problems = new ArrayList<>(problems);
    }

    /** Returns the line-level problems recorded during loading */
    public List<String> getProblems() {
        return this.problems;
    }
}
