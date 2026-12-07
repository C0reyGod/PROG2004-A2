/*
 * File: Show.java
 * Models a live stage show attraction. Shows need no technical safety
 * inspection and run whenever an operator is assigned, even to an empty house.
 */

/**
 * Concrete attraction representing a live performance or stage show.
 * Does not implement Inspectable and runs its scheduled cycles as long as an
 * operator is assigned, even when the waiting line is empty.
 */
public class Show extends Attraction {

    public static final int MIN_PERFORMERS = 1;
    public static final int MAX_PERFORMERS = 100;
    public static final String DEFAULT_STAGE = "Main Stage";
    public static final int DEFAULT_PERFORMERS = 5;

    private String stageName;
    private String showCategory;
    private int performerCount;

    /** Creates a Show with full stage, category and cast details */
    public Show(String attractionId, String name, String zone, int maxCapacity, int durationMinutes,
                String stageName, String showCategory, int performerCount) {
        super(attractionId, name, zone, maxCapacity, durationMinutes);
        this.stageName = Display.requireSafeText(stageName, "Stage name");
        this.showCategory = Display.requireSafeText(showCategory, "Show category");
        this.performerCount = Display.requireRange(
                performerCount, MIN_PERFORMERS, MAX_PERFORMERS, "Performer count");
    }

    /** Convenience constructor using the default zone, duration, stage and cast size */
    public Show(String attractionId, String name, int maxCapacity, String showCategory) {
        this(attractionId, name, DEFAULT_ZONE, maxCapacity, DEFAULT_DURATION_MINUTES,
                DEFAULT_STAGE, showCategory, DEFAULT_PERFORMERS);
    }

    /** Default constructor: auto ID, 30-seat musical with the default zone, duration, stage and cast size */
    public Show() {
        this(nextDefaultAttractionId(), "New Show", 30, "Musical");
    }

    /** Returns 'Show' as the attraction type label */
    @Override
    public String getAttractionType() {
        return "Show";
    }

    /** A Show has no Inspectable behaviour, so it offers no inspection target */
    @Override
    public Inspectable asInspectable() {
        return null;
    }

    /** Returns the stage or theatre name */
    public String getStageName() {
        return this.stageName;
    }

    /** Updates the stage name after blank and length checks */
    public void setStageName(String stageName) {
        this.stageName = Display.requireSafeText(stageName, "Stage name");
    }

    /** Returns the show genre (e.g. "Live Stunt", "Musical") */
    public String getShowCategory() {
        return this.showCategory;
    }

    /** Updates the show genre after blank and length checks */
    public void setShowCategory(String showCategory) {
        this.showCategory = Display.requireSafeText(showCategory, "Show category");
    }

    /** Returns the number of cast performers */
    public int getPerformerCount() {
        return this.performerCount;
    }

    /** Updates the cast size after range validation */
    public void setPerformerCount(int performerCount) {
        this.performerCount = Display.requireRange(
                performerCount, MIN_PERFORMERS, MAX_PERFORMERS, "Performer count");
    }

    /**
     * Runs one performance whenever an operator is assigned, even if the line
     * is empty: an "empty house" performance still counts as a cycle.
     */
    @Override
    public synchronized boolean runOneCycle() {
        if (getOperator() == null) {
            Display.log("WARNING", "Show '" + getName() + "' refused to run: no operator assigned.");
            return false;
        }
        Display.log("CYCLE", "Show '" + getName() + "' at " + this.stageName + " starting performance #"
                + (getNumOfCycles() + 1) + " (Operator: " + getOperator().getName() + ")...");
        int admitted = serveNextBatch();
        incrementCycles();
        if (admitted == 0) {
            Display.log("SUCCESS", "Show '" + getName() + "' performed to an empty house (cycle #"
                    + getNumOfCycles() + " completed, 0 visitors admitted).");
        } else {
            Display.log("SUCCESS", "Show '" + getName() + "' completed performance #" + getNumOfCycles()
                    + ", admitting " + admitted + " visitor(s).");
        }
        return true;
    }

    /** Appends the show-specific fields to the shared Attraction summary */
    @Override
    public String toString() {
        return super.toString()
                + Display.field("Stage Name", this.stageName)
                + Display.field("Show Category", this.showCategory)
                + Display.field("Performer Count", this.performerCount);
    }

    /** Builds the SHOW backup record: shared columns, show columns, then the common trailing columns */
    @Override
    public synchronized String toCsv() {
        return "SHOW," + getAttractionId() + "," + getName() + "," + getZone() + "," + getMaxCapacity()
                + "," + getDurationMinutes() + "," + this.stageName + "," + this.showCategory + ","
                + this.performerCount + "," + commonCsv();
    }
}
