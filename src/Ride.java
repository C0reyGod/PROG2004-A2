/*
 * File: Ride.java
 * Models a mechanical park ride that extends Attraction and implements
 * Inspectable. Requires an operator, waiting visitors, and open status to run.
 */
import java.util.Objects;

/**
 * Concrete attraction representing a mechanical ride (e.g., roller coaster).
 * Must pass safety inspections through Inspectable and only runs when staffed,
 * open, and at least one visitor is waiting.
 */
public class Ride extends Attraction implements Inspectable {

    public static final int MIN_RIDE_HEIGHT_CM = 0;
    public static final int MAX_RIDE_HEIGHT_CM = 220;
    public static final int DEFAULT_MIN_HEIGHT_CM = 120;
    public static final String DEFAULT_OUTCOME = "Not yet inspected";

    private String rideCategory;
    private int minHeightCm;
    private boolean closedForInspection;
    private String lastInspectionOutcome;

    /**
     * Creates a Ride with full technical and safety parameters.
     *
     * @param attractionId    unique ride identifier
     * @param name            ride name
     * @param zone            park zone
     * @param maxCapacity     maximum visitors per cycle
     * @param durationMinutes ride duration in minutes
     * @param rideCategory    category (e.g., "Roller Coaster", "Water Ride")
     * @param minHeightCm     minimum rider height in cm (0-220)
     */
    public Ride(String attractionId, String name, String zone, int maxCapacity, int durationMinutes,
                String rideCategory, int minHeightCm) {
        super(attractionId, name, zone, maxCapacity, durationMinutes);
        this.rideCategory = Display.requireSafeText(rideCategory, "Ride category");
        this.minHeightCm = Display.requireRange(
                minHeightCm, MIN_RIDE_HEIGHT_CM, MAX_RIDE_HEIGHT_CM, "Minimum height (cm)");
        this.closedForInspection = false;
        this.lastInspectionOutcome = DEFAULT_OUTCOME;
    }

    /**
     * Overloaded constructor using default zone, duration, and 120 cm height limit.
     *
     * @param attractionId unique ride identifier
     * @param name         ride name
     * @param maxCapacity  maximum visitors per cycle
     * @param rideCategory category label
     */
    public Ride(String attractionId, String name, int maxCapacity, String rideCategory) {
        this(attractionId, name, DEFAULT_ZONE, maxCapacity, DEFAULT_DURATION_MINUTES,
                rideCategory, DEFAULT_MIN_HEIGHT_CM);
    }

    @Override
    public String getAttractionType() {
        return "Ride";
    }

    // Returns the ride category
    public String getRideCategory() {
        return this.rideCategory;
    }

    // Updates the ride category after validation
    public void setRideCategory(String rideCategory) {
        this.rideCategory = Display.requireSafeText(rideCategory, "Ride category");
    }

    // Returns minimum rider height in cm
    public int getMinHeightCm() {
        return this.minHeightCm;
    }

    // Updates minimum rider height within valid range
    public void setMinHeightCm(int minHeightCm) {
        this.minHeightCm = Display.requireRange(
                minHeightCm, MIN_RIDE_HEIGHT_CM, MAX_RIDE_HEIGHT_CM, "Minimum height (cm)");
    }

    // Checks whether a visitor meets this ride's height advisory
    public boolean meetsHeightRequirement(Visitor visitor) {
        Objects.requireNonNull(visitor, "Visitor must not be null.");
        return visitor.getHeightCm() >= this.minHeightCm;
    }

    // ------------------------------------------------------------------
    // Inspectable Implementation
    // ------------------------------------------------------------------

    @Override
    public String getInspectableLabel() {
        return "Ride [" + getAttractionId() + "] " + getName();
    }

    @Override
    public synchronized boolean isClosedForInspection() {
        return this.closedForInspection;
    }

    @Override
    public synchronized void beginInspection(Staff inspector) {
        Objects.requireNonNull(inspector, "Inspector must not be null.");
        this.closedForInspection = true;
        System.out.println("[NOTICE] " + getInspectableLabel()
                + " is now CLOSED for safety inspection by " + inspector.getName() + ".");
    }

    @Override
    public synchronized void completeInspection(Staff inspector, String outcome, boolean passed) {
        Objects.requireNonNull(inspector, "Inspector must not be null.");
        String cleanedOutcome = Display.requireSafeText(outcome, "Inspection outcome");
        this.lastInspectionOutcome = (passed ? "PASS: " : "FAIL: ")
                + cleanedOutcome + " (Inspector: " + inspector.getName() + ")";
        this.closedForInspection = !passed;
        System.out.println((passed ? "[SUCCESS] " : "[WARNING] ") + getInspectableLabel()
                + " inspection recorded -> " + this.lastInspectionOutcome
                + ". Status: " + (this.closedForInspection ? "CLOSED" : "OPEN") + ".");
    }

    @Override
    public synchronized String getLastInspectionOutcome() {
        return this.lastInspectionOutcome;
    }

    @Override
    public synchronized String getInspectionStatus() {
        return (this.closedForInspection ? "CLOSED" : "OPEN")
                + " | Last outcome: " + this.lastInspectionOutcome;
    }

    // Package-private restore helper used by ParkIO
    synchronized void restoreInspectionState(boolean closed, String outcome) {
        this.closedForInspection = closed;
        this.lastInspectionOutcome = Display.requireSafeText(outcome, "Inspection outcome");
    }

    // ------------------------------------------------------------------
    // Part 5: Operating a Ride Cycle
    // ------------------------------------------------------------------

    /**
     * Runs one ride cycle only if an operator is assigned, the ride is open,
     * and at least one visitor is waiting in the queue.
     *
     * @return true if the cycle ran, false if refused
     */
    @Override
    public synchronized boolean runOneCycle() {
        if (getOperator() == null) {
            System.out.println("[WARNING] Ride '" + getName() + "' refused to run: no operator assigned.");
            return false;
        }
        if (this.closedForInspection) {
            System.out.println("[WARNING] Ride '" + getName()
                    + "' refused to run: currently closed for inspection.");
            return false;
        }
        if (getQueueSize() == 0) {
            System.out.println("[WARNING] Ride '" + getName()
                    + "' refused to run: no visitors waiting in the line.");
            return false;
        }

        System.out.println("[CYCLE] Ride '" + getName() + "' starting cycle #"
                + (getNumOfCycles() + 1) + " (Operator: " + getOperator().getName() + ")...");
        int served = serveNextBatch();
        incrementCycles();
        System.out.println("[SUCCESS] Ride '" + getName() + "' completed cycle #"
                + getNumOfCycles() + ", serving " + served + " visitor(s).");
        return true;
    }

    @Override
    public String toString() {
        return super.toString()
                + Display.field("Ride Category", this.rideCategory)
                + Display.field("Min Height (cm)", this.minHeightCm)
                + Display.field("Inspection Status", getInspectionStatus());
    }
}
