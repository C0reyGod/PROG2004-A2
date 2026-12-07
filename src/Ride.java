/*
 * File: Ride.java
 * Models a mechanical park ride that extends Attraction and implements
 * Inspectable. Needs an operator, waiting visitors and open status to run.
 */

/**
 * Concrete attraction representing a mechanical ride such as a roller coaster.
 * Enforces a minimum rider height, must pass safety inspections, and only runs
 * when staffed, open and with at least one visitor waiting.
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

    /** Creates a Ride with full technical and safety parameters */
    public Ride(String attractionId, String name, String zone, int maxCapacity, int durationMinutes,
                String rideCategory, int minHeightCm) {
        super(attractionId, name, zone, maxCapacity, durationMinutes);
        this.rideCategory = Display.requireSafeText(rideCategory, "Ride category");
        this.minHeightCm = Display.requireRange(
                minHeightCm, MIN_RIDE_HEIGHT_CM, MAX_RIDE_HEIGHT_CM, "Minimum height (cm)");
        this.closedForInspection = false;
        this.lastInspectionOutcome = DEFAULT_OUTCOME;
    }

    /** Convenience constructor using the default zone, duration and 120 cm height limit */
    public Ride(String attractionId, String name, int maxCapacity, String rideCategory) {
        this(attractionId, name, DEFAULT_ZONE, maxCapacity, DEFAULT_DURATION_MINUTES,
                rideCategory, DEFAULT_MIN_HEIGHT_CM);
    }

    /** Default constructor: auto ID, 20-seat family ride with the default zone, duration and height rule */
    public Ride() {
        this(nextDefaultAttractionId(), "New Ride", 20, "Family");
    }

    /** Returns 'Ride' as the attraction type label */
    @Override
    public String getAttractionType() {
        return "Ride";
    }

    /** A Ride implements Inspectable, so it offers itself as the inspection target */
    @Override
    public Inspectable asInspectable() {
        return this;
    }

    /** Returns the ride category (e.g. "Roller Coaster", "Water Ride") */
    public String getRideCategory() {
        return this.rideCategory;
    }

    /** Updates the ride category after blank and length checks */
    public void setRideCategory(String rideCategory) {
        this.rideCategory = Display.requireSafeText(rideCategory, "Ride category");
    }

    /** Returns the minimum rider height in centimetres */
    public int getMinHeightCm() {
        return this.minHeightCm;
    }

    /** Updates the minimum height rule after range validation */
    public void setMinHeightCm(int minHeightCm) {
        this.minHeightCm = Display.requireRange(
                minHeightCm, MIN_RIDE_HEIGHT_CM, MAX_RIDE_HEIGHT_CM, "Minimum height (cm)");
    }

    /** Checks whether a visitor meets this ride's height requirement */
    public boolean meetsHeightRequirement(Visitor visitor) {
        return visitor.getHeightCm() >= this.minHeightCm;
    }

    /** Rides refuse visitors below the minimum height; shows have no such rule */
    @Override
    public synchronized boolean addVisitorToQueue(Visitor visitor) {
        if (visitor != null && !meetsHeightRequirement(visitor)) {
            Display.log("WARNING", visitor.getLabel() + " does not meet the " + this.minHeightCm
                    + " cm minimum height for " + getName() + " and cannot join the line.");
            return false;
        }
        return super.addVisitorToQueue(visitor);
    }

    // ---- Inspectable implementation ----

    /** Returns the label shown in inspection log messages */
    @Override
    public String getInspectableLabel() {
        return "Ride [" + getAttractionId() + "] " + getName();
    }

    /** Returns true while the ride is closed for inspection */
    @Override
    public synchronized boolean isClosedForInspection() {
        return this.closedForInspection;
    }

    /** Closes the ride and records which staff member is inspecting it */
    @Override
    public synchronized void beginInspection(Staff inspector) {
        this.closedForInspection = true;
        Display.log("NOTICE", getInspectableLabel() + " is now CLOSED for safety inspection by "
                + inspector.getLabel() + ".");
    }

    /** Records the outcome and reopens the ride when the inspection passed */
    @Override
    public synchronized void completeInspection(Staff inspector, String outcome, boolean passed) {
        this.lastInspectionOutcome = (passed ? "PASS: " : "FAIL: ")
                + Display.requireSafeText(outcome, "Inspection outcome")
                + " (Inspector: " + inspector.getName() + ")";
        this.closedForInspection = !passed;
        Display.log(passed ? "SUCCESS" : "WARNING", getInspectableLabel() + " inspection recorded -> "
                + this.lastInspectionOutcome + ". Status: "
                + (this.closedForInspection ? "CLOSED" : "OPEN") + ".");
    }

    /** Returns the outcome recorded by the most recent inspection */
    @Override
    public synchronized String getLastInspectionOutcome() {
        return this.lastInspectionOutcome;
    }

    /** Returns 'OPEN' or 'CLOSED' together with the last inspection outcome */
    @Override
    public synchronized String getInspectionStatus() {
        return (this.closedForInspection ? "CLOSED" : "OPEN")
                + " | Last outcome: " + this.lastInspectionOutcome;
    }

    /** Package-private restore helper used by ParkIO */
    synchronized void restoreInspectionState(boolean closed, String outcome) {
        this.closedForInspection = closed;
        this.lastInspectionOutcome = Display.requireSafeText(outcome, "Inspection outcome");
    }

    // ---- Part 5: operating a ride cycle ----

    /**
     * Runs one ride cycle only when an operator is assigned, the ride is open
     * and at least one visitor is waiting; otherwise reports why it refused.
     */
    @Override
    public synchronized boolean runOneCycle() {
        if (getOperator() == null) {
            Display.log("WARNING", "Ride '" + getName() + "' refused to run: no operator assigned.");
            return false;
        }
        if (this.closedForInspection) {
            Display.log("WARNING", "Ride '" + getName() + "' refused to run: closed for inspection.");
            return false;
        }
        if (getQueueSize() == 0) {
            Display.log("WARNING", "Ride '" + getName() + "' refused to run: no visitors waiting.");
            return false;
        }
        Display.log("CYCLE", "Ride '" + getName() + "' starting cycle #" + (getNumOfCycles() + 1)
                + " (Operator: " + getOperator().getName() + ")...");
        int served = serveNextBatch();
        incrementCycles();
        Display.log("SUCCESS", "Ride '" + getName() + "' completed cycle #" + getNumOfCycles()
                + ", serving " + served + " visitor(s).");
        return true;
    }

    /** Appends the ride-specific fields to the shared Attraction summary */
    @Override
    public String toString() {
        return super.toString()
                + Display.field("Ride Category", this.rideCategory)
                + Display.field("Min Height (cm)", this.minHeightCm)
                + Display.field("Inspection Status", getInspectionStatus());
    }

    /** Builds the RIDE backup record: shared columns, ride columns, then the common trailing columns */
    @Override
    public synchronized String toCsv() {
        return "RIDE," + getAttractionId() + "," + getName() + "," + getZone() + "," + getMaxCapacity()
                + "," + getDurationMinutes() + "," + this.rideCategory + "," + this.minHeightCm + ","
                + this.closedForInspection + "," + this.lastInspectionOutcome + "," + commonCsv();
    }
}
