/*
 * File: ParkLoadException.java
 * Checked exception thrown when loading a theme park backup fails due to I/O
 * problems or unusable file contents.
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Checked exception forcing callers of ParkIO.load(...) to handle missing,
 * unreadable, or severely corrupted backup files explicitly.
 */
public class ParkLoadException extends Exception {

    private static final long serialVersionUID = 1L;

    private final ArrayList<String> problems;

    public ParkLoadException(String message) {
        super(message);
        this.problems = new ArrayList<>();
    }

    public ParkLoadException(String message, Throwable cause) {
        super(message, cause);
        this.problems = new ArrayList<>();
    }

    public ParkLoadException(String message, List<String> problems) {
        super(message);
        this.problems = (problems == null) ? new ArrayList<>() : new ArrayList<>(problems);
    }

    /**
     * Returns an unmodifiable view of line-level problems recorded during loading.
     *
     * @return list of problem descriptions
     */
    public List<String> getProblems() {
        return Collections.unmodifiableList(this.problems);
    }
}
