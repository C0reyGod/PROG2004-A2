/*
 * File: ThemePark.java
 * Central park manager coordinating registered attractions (HashMap),
 * park-wide distinct visitor reporting (HashSet) and thread-safe visitor
 * tallying (ReentrantLock).
 */
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Manages the theme park's collection of attractions, O(1) lookup by ID,
 * seat counts, distinct park-wide visitor counts and a thread-safe tally.
 */
public class ThemePark {

    public static final String DEFAULT_PARK_NAME = "SCU Wonderland Park";

    private final String parkName;
    // HashMap gives O(1) direct attraction lookup by unique attractionId
    private final Map<String, Attraction> attractions = new HashMap<>();
    private final Lock tallyLock = new ReentrantLock();
    private int totalVisitorsServed;

    /**
     * Creates an empty ThemePark with a validated name.
     *
     * @param parkName park display name
     */
    public ThemePark(String parkName) {
        this.parkName = Display.requireSafeText(parkName, "Park name");
        this.totalVisitorsServed = 0;
    }

    /**
     * Creates an empty ThemePark using the default park name.
     */
    public ThemePark() {
        this(DEFAULT_PARK_NAME);
    }

    // Private snapshot constructor used exclusively after validation in restore()
    private ThemePark(String parkName, Collection<Attraction> loadedAttractions) {
        this.parkName = parkName;
        int seats = 0;
        for (Attraction attraction : loadedAttractions) {
            this.attractions.put(attraction.getAttractionId(), attraction);
            seats = seats + attraction.getHistorySize();
        }
        this.totalVisitorsServed = seats;
    }

    /**
     * Rebuilds a consistent ThemePark from a validated snapshot of attractions.
     * Prevents half-valid restored states by checking all invariants upfront.
     *
     * @param parkName          park display name
     * @param loadedAttractions restored attractions collection
     * @return consistent ThemePark instance
     */
    public static ThemePark restore(String parkName, Collection<Attraction> loadedAttractions) {
        String validName = Display.requireSafeText(parkName, "Park name");
        Objects.requireNonNull(loadedAttractions, "Attractions collection must not be null.");

        Set<String> seenIds = new HashSet<>();
        for (Attraction attraction : loadedAttractions) {
            Objects.requireNonNull(attraction, "Loaded attractions must not contain null.");
            if (!seenIds.add(attraction.getAttractionId())) {
                throw new IllegalArgumentException(
                        "Duplicate attraction ID in snapshot: " + attraction.getAttractionId());
            }
        }
        return new ThemePark(validName, loadedAttractions);
    }

    public String getParkName() {
        return this.parkName;
    }

    /**
     * Registers a new attraction if its ID is not already present.
     *
     * @param attraction attraction to register
     * @return true if registered, false if ID already exists
     */
    public boolean registerAttraction(Attraction attraction) {
        Objects.requireNonNull(attraction, "Attraction must not be null.");
        String id = attraction.getAttractionId();
        if (this.attractions.containsKey(id)) {
            System.out.println("[WARNING] Attraction ID '" + id + "' is already registered.");
            return false;
        }
        this.attractions.put(id, attraction);
        System.out.println("[SUCCESS] Registered " + attraction.getAttractionType()
                + " '" + attraction.getName() + "' (ID: " + id + ") in " + this.parkName + ".");
        return true;
    }

    /**
     * Directly retrieves an attraction by its unique ID in O(1) time.
     *
     * @param attractionId unique attraction identifier
     * @return matching Attraction, or null if not found
     */
    public Attraction findAttractionById(String attractionId) {
        String cleanedId = Display.requireText(attractionId, "Attraction ID");
        Attraction found = this.attractions.get(cleanedId);
        if (found == null) {
            System.out.println("[WARNING] Lookup failed: no attraction found with ID '" + cleanedId + "'.");
        } else {
            System.out.println("[SUCCESS] Found attraction '" + found.getName()
                    + "' (" + found.getAttractionType() + ") for ID '" + cleanedId + "'.");
        }
        return found;
    }

    /**
     * Reports the total seats served (including repeat visits) for every attraction.
     */
    public void reportAttractionSeatCounts() {
        Display.subHeader(this.parkName + " - Attraction Seat Counts ("
                + this.attractions.size() + " attractions)");
        if (this.attractions.isEmpty()) {
            System.out.println("  (no attractions registered)");
            return;
        }
        int totalSeats = 0;
        for (Attraction attraction : this.attractions.values()) {
            int seats = attraction.getHistorySize();
            totalSeats = totalSeats + seats;
            System.out.println("  [" + attraction.getAttractionId() + "] "
                    + attraction.getName() + " (" + attraction.getAttractionType() + ")"
                    + " -> Seats Served: " + seats
                    + " | Waiting: " + attraction.getQueueSize()
                    + " | Cycles: " + attraction.getNumOfCycles());
        }
        System.out.println("  Total Seats Across All Attractions: " + totalSeats);
    }

    /**
     * Collects all unique visitors served across every attraction in the park
     * into a HashSet, relying on Visitor.equals() and Visitor.hashCode().
     *
     * @return unmodifiable set of distinct served visitors
     */
    public Set<Visitor> getDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : this.attractions.values()) {
            distinct.addAll(attraction.getVisitHistorySnapshot());
        }
        return Collections.unmodifiableSet(distinct);
    }

    /**
     * Reports how many unique visitors have been served across the entire park.
     *
     * @return count of distinct visitors
     */
    public int reportDistinctVisitorCount() {
        int distinctCount = getDistinctVisitors().size();
        System.out.println("[INFO] Distinct visitors served across " + this.parkName
                + ": " + distinctCount + " unique person(s).");
        return distinctCount;
    }

    // Returns a read-only map view of registered attractions
    public Map<String, Attraction> getAttractions() {
        return Collections.unmodifiableMap(this.attractions);
    }

    // ------------------------------------------------------------------
    // Part 8: Thread-Safe Park-Wide Served Tally (ReentrantLock)
    // ------------------------------------------------------------------

    /**
     * Resets the park-wide concurrent visitor tally to zero.
     */
    public void resetParkTally() {
        this.tallyLock.lock();
        try {
            this.totalVisitorsServed = 0;
        } finally {
            this.tallyLock.unlock();
        }
    }

    /**
     * Safely increments the park-wide tally from concurrent attraction threads.
     *
     * @param servedCount visitors served in a completed cycle
     */
    public void addServedToTally(int servedCount) {
        if (servedCount <= 0) {
            return;
        }
        this.tallyLock.lock();
        try {
            this.totalVisitorsServed = this.totalVisitorsServed + servedCount;
        } finally {
            this.tallyLock.unlock();
        }
    }

    /**
     * Returns the current park-wide tally under lock protection.
     *
     * @return total visitors served
     */
    public int getTotalVisitorsServed() {
        this.tallyLock.lock();
        try {
            return this.totalVisitorsServed;
        } finally {
            this.tallyLock.unlock();
        }
    }
}
