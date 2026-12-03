/*
 * File: Toilet.java
 * Models a park amenity unrelated to Attraction that implements Inspectable,
 * demonstrating cross-hierarchy capability contracts.
 */
import java.util.Objects;

/**
 * Represents a park toilet facility. Shares no superclass with Ride yet honours
 * the same Inspectable contract so staff can inspect and close it for safety.
 */
public class Toilet implements Inspectable {

    public static final int MIN_STALLS = 1;
    public static final int MAX_STALLS = 50;
    public static final int DEFAULT_STALLS = 6;
    public static final boolean DEFAULT_ACCESSIBLE = true;
    public static final String DEFAULT_OUTCOME = "Not yet inspected";

    private final String facilityId;
    private String location;
    private int stallCount;
    private boolean wheelchairAccessible;
    private boolean closedForInspection;
    private String lastInspectionOutcome;

    /**
     * Creates a Toilet facility with full location and accessibility details.
     *
     * @param facilityId           unique facility identifier (e.g., "FAC-T1")
     * @param location             park location description
     * @param stallCount           number of stalls (1-50)
     * @param wheelchairAccessible true if wheelchair accessible
     */
    public Toilet(String facilityId, String location, int stallCount, boolean wheelchairAccessible) {
        this.facilityId = Display.requireSafeText(facilityId, "Facility ID");
        this.location = Display.requireSafeText(location, "Location");
        this.stallCount = Display.requireRange(stallCount, MIN_STALLS, MAX_STALLS, "Stall count");
        this.wheelchairAccessible = wheelchairAccessible;
        this.closedForInspection = false;
        this.lastInspectionOutcome = DEFAULT_OUTCOME;
    }

    /**
     * Overloaded constructor defaulting to 6 wheelchair-accessible stalls.
     *
     * @param facilityId unique facility identifier
     * @param location   park location description
     */
    public Toilet(String facilityId, String location) {
        this(facilityId, location, DEFAULT_STALLS, DEFAULT_ACCESSIBLE);
    }

    public String getFacilityId() {
        return this.facilityId;
    }

    public String getLocation() {
        return this.location;
    }

    public void setLocation(String location) {
        this.location = Display.requireSafeText(location, "Location");
    }

    public int getStallCount() {
        return this.stallCount;
    }

    public void setStallCount(int stallCount) {
        this.stallCount = Display.requireRange(stallCount, MIN_STALLS, MAX_STALLS, "Stall count");
    }

    public boolean isWheelchairAccessible() {
        return this.wheelchairAccessible;
    }

    public void setWheelchairAccessible(boolean wheelchairAccessible) {
        this.wheelchairAccessible = wheelchairAccessible;
    }

    // Attempts visitor entry, refusing while closed for inspection
    public boolean enterFacility(Visitor visitor) {
        Objects.requireNonNull(visitor, "Visitor must not be null.");
        if (this.closedForInspection) {
            System.out.println("[WARNING] " + visitor.getName() + " cannot enter "
                    + getInspectableLabel() + ": closed for inspection.");
            return false;
        }
        System.out.println("[SUCCESS] " + visitor.getName() + " entered " + getInspectableLabel() + ".");
        return true;
    }

    @Override
    public String getInspectableLabel() {
        return "Toilet [" + this.facilityId + "] (" + this.location + ")";
    }

    @Override
    public boolean isClosedForInspection() {
        return this.closedForInspection;
    }

    @Override
    public void beginInspection(Staff inspector) {
        Objects.requireNonNull(inspector, "Inspector must not be null.");
        this.closedForInspection = true;
        System.out.println("[NOTICE] " + getInspectableLabel()
                + " is now CLOSED for hygiene & safety inspection by " + inspector.getName() + ".");
    }

    @Override
    public void completeInspection(Staff inspector, String outcome, boolean passed) {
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
    public String getLastInspectionOutcome() {
        return this.lastInspectionOutcome;
    }

    @Override
    public String getInspectionStatus() {
        return (this.closedForInspection ? "CLOSED" : "OPEN")
                + " | Last outcome: " + this.lastInspectionOutcome;
    }

    @Override
    public String toString() {
        return Display.field("Facility ID", this.facilityId)
                + Display.field("Facility Type", "Toilet")
                + Display.field("Location", this.location)
                + Display.field("Stall Count", this.stallCount)
                + Display.field("Accessible", this.wheelchairAccessible ? "Yes" : "No")
                + Display.field("Inspection Status", getInspectionStatus());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Toilet other = (Toilet) o;
        return Objects.equals(this.facilityId, other.facilityId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.facilityId);
    }
}
