/*
 * File: Toilet.java
 * Models a park amenity that is unrelated to Attraction yet implements the
 * same Inspectable contract, demonstrating cross-hierarchy capabilities.
 */
import java.util.Objects;

/**
 * Represents a park toilet facility. Shares no superclass with Ride but honours
 * the same Inspectable contract, so staff can inspect and close it for safety.
 */
public class Toilet implements Inspectable {

    public static final int MIN_STALLS = 1;
    public static final int MAX_STALLS = 50;
    public static final String DEFAULT_OUTCOME = "Not yet inspected";

    private final String facilityId;
    private String location;
    private int stallCount;
    private boolean wheelchairAccessible;
    private boolean closedForInspection;
    private String lastInspectionOutcome;

    /** Creates a toilet facility with location and accessibility details */
    public Toilet(String facilityId, String location, int stallCount, boolean wheelchairAccessible) {
        this.facilityId = Display.requireSafeText(facilityId, "Facility ID");
        this.location = Display.requireSafeText(location, "Location");
        this.stallCount = Display.requireRange(stallCount, MIN_STALLS, MAX_STALLS, "Stall count");
        this.wheelchairAccessible = wheelchairAccessible;
        this.closedForInspection = false;
        this.lastInspectionOutcome = DEFAULT_OUTCOME;
    }

    // Counter for placeholder IDs handed out by the default constructor
    private static int nextDefaultToilet = 0;

    /** Default constructor: auto ID, main entrance location, 4 stalls, wheelchair accessible */
    public Toilet() {
        this(nextDefaultFacilityId(), "Main Entrance", 4, true);
    }

    /** Returns a fresh facility ID for toilets created through the default constructor */
    private static String nextDefaultFacilityId() {
        nextDefaultToilet++;
        return "FAC-D" + nextDefaultToilet;
    }

    /** Returns the immutable facility ID */
    public String getFacilityId() {
        return this.facilityId;
    }

    /** Returns the park location description */
    public String getLocation() {
        return this.location;
    }

    /** Updates the location after validation */
    public void setLocation(String location) {
        this.location = Display.requireSafeText(location, "Location");
    }

    /** Returns the number of stalls */
    public int getStallCount() {
        return this.stallCount;
    }

    /** Updates the stall count after validating the 1-50 range */
    public void setStallCount(int stallCount) {
        this.stallCount = Display.requireRange(stallCount, MIN_STALLS, MAX_STALLS, "Stall count");
    }

    /** Returns true when the facility is wheelchair accessible */
    public boolean isWheelchairAccessible() {
        return this.wheelchairAccessible;
    }

    /** Records whether step-free wheelchair access is available */
    public void setWheelchairAccessible(boolean wheelchairAccessible) {
        this.wheelchairAccessible = wheelchairAccessible;
    }

    /** Lets a visitor enter unless the facility is closed for inspection */
    public boolean enterFacility(Visitor visitor) {
        if (this.closedForInspection) {
            Display.log("WARNING", visitor.getLabel() + " cannot enter " + getInspectableLabel()
                    + ": closed for inspection.");
            return false;
        }
        Display.log("SUCCESS", visitor.getLabel() + " entered " + getInspectableLabel() + ".");
        return true;
    }

    // ---- Inspectable implementation ----

    /** Returns the label shown in inspection log messages */
    @Override
    public String getInspectableLabel() {
        return "Toilet [" + this.facilityId + "] (" + this.location + ")";
    }

    /** Returns true while the toilet is closed for inspection */
    @Override
    public boolean isClosedForInspection() {
        return this.closedForInspection;
    }

    /** Closes the toilet and records which staff member is inspecting it */
    @Override
    public void beginInspection(Staff inspector) {
        this.closedForInspection = true;
        Display.log("NOTICE", getInspectableLabel() + " is now CLOSED for hygiene & safety inspection by "
                + inspector.getLabel() + ".");
    }

    /** Records the outcome and reopens the toilet when the inspection passed */
    @Override
    public void completeInspection(Staff inspector, String outcome, boolean passed) {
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
    public String getLastInspectionOutcome() {
        return this.lastInspectionOutcome;
    }

    /** Returns 'OPEN' or 'CLOSED' together with the last inspection outcome */
    @Override
    public String getInspectionStatus() {
        return (this.closedForInspection ? "CLOSED" : "OPEN")
                + " | Last outcome: " + this.lastInspectionOutcome;
    }

    /** Package-private restore helper used by ParkIO */
    void restoreInspectionState(boolean closed, String outcome) {
        this.closedForInspection = closed;
        this.lastInspectionOutcome = Display.requireSafeText(outcome, "Inspection outcome");
    }

    /** Formats the facility fields into aligned key-value rows */
    @Override
    public String toString() {
        return Display.field("Facility ID", this.facilityId)
                + Display.field("Facility Type", "Toilet")
                + Display.field("Location", this.location)
                + Display.field("Stall Count", this.stallCount)
                + Display.field("Accessible", this.wheelchairAccessible ? "Yes" : "No")
                + Display.field("Inspection Status", getInspectionStatus());
    }

    /** Builds the TOILET backup record as comma-separated fields */
    public synchronized String toCsv() {
        return "TOILET," + this.facilityId + "," + this.location + "," + this.stallCount + ","
                + this.wheelchairAccessible + "," + this.closedForInspection + ","
                + this.lastInspectionOutcome;
    }

    /** Two toilets are equal when their facility IDs match */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return this.facilityId.equals(((Toilet) o).facilityId);
    }

    /** Consistent with equals(): hashes on the ID only */
    @Override
    public int hashCode() {
        return Objects.hash(this.facilityId);
    }
}
