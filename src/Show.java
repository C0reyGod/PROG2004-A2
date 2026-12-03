/*
 * File: Show.java
 * Models a live stage show attraction. Shows do not require technical safety
 * inspection and run whenever an operator is assigned, even to an empty house.
 */

/**
 * Concrete attraction representing a live performance or stage show.
 * Does not implement Inspectable and proceeds with scheduled cycles as long as
 * an operator is assigned, even when the waiting line is empty.
 */
public class Show extends Attraction {

    public static final int MIN_PERFORMERS = 1;
    public static final int MAX_PERFORMERS = 100;
    public static final String DEFAULT_STAGE = "Main Stage";
    public static final int DEFAULT_PERFORMERS = 5;

    private String stageName;
    private String showCategory;
    private int performerCount;

    /**
     * Creates a Show with full stage, category, and cast parameters.
     *
     * @param attractionId    unique show identifier
     * @param name            show title
     * @param zone            park zone
     * @param maxCapacity     maximum audience per performance
     * @param durationMinutes show length in minutes
     * @param stageName       theatre or stage name
     * @param showCategory    performance genre (e.g., "Live Stunt", "Musical")
     * @param performerCount  number of cast members (1-100)
     */
    public Show(String attractionId, String name, String zone, int maxCapacity, int durationMinutes,
                String stageName, String showCategory, int performerCount) {
        super(attractionId, name, zone, maxCapacity, durationMinutes);
        this.stageName = Display.requireSafeText(stageName, "Stage name");
        this.showCategory = Display.requireSafeText(showCategory, "Show category");
        this.performerCount = Display.requireRange(
                performerCount, MIN_PERFORMERS, MAX_PERFORMERS, "Performer count");
    }

    /**
     * Overloaded constructor using default zone, duration, stage and cast size.
     *
     * @param attractionId unique show identifier
     * @param name         show title
     * @param maxCapacity  maximum audience per performance
     * @param showCategory performance genre
     */
    public Show(String attractionId, String name, int maxCapacity, String showCategory) {
        this(attractionId, name, DEFAULT_ZONE, maxCapacity, DEFAULT_DURATION_MINUTES,
                DEFAULT_STAGE, showCategory, DEFAULT_PERFORMERS);
    }

    @Override
    public String getAttractionType() {
        return "Show";
    }

    // Returns the stage or theatre name
    public String getStageName() {
        return this.stageName;
    }

    // Updates the stage name after validation
    public void setStageName(String stageName) {
        this.stageName = Display.requireSafeText(stageName, "Stage name");
    }

    // Returns the show genre
    public String getShowCategory() {
        return this.showCategory;
    }

    // Updates the show genre after validation
    public void setShowCategory(String showCategory) {
        this.showCategory = Display.requireSafeText(showCategory, "Show category");
    }

    // Returns cast performer count
    public int getPerformerCount() {
        return this.performerCount;
    }

    // Updates cast count within valid bounds
    public void setPerformerCount(int performerCount) {
        this.performerCount = Display.requireRange(
                performerCount, MIN_PERFORMERS, MAX_PERFORMERS, "Performer count");
    }

    /**
     * Runs one performance cycle whenever an operator is assigned, even if the
     * waiting line is empty ("empty house" performance still counts as a cycle).
     *
     * @return true if the show ran, false if no operator is assigned
     */
    @Override
    public synchronized boolean runOneCycle() {
        if (getOperator() == null) {
            System.out.println("[WARNING] Show '" + getName() + "' refused to run: no operator assigned.");
            return false;
        }

        System.out.println("[CYCLE] Show '" + getName() + "' at " + this.stageName
                + " starting performance #" + (getNumOfCycles() + 1)
                + " (Operator: " + getOperator().getName() + ")...");
        int admitted = serveNextBatch();
        incrementCycles();
        if (admitted == 0) {
            System.out.println("[SUCCESS] Show '" + getName() + "' performed to an empty house (cycle #"
                    + getNumOfCycles() + " completed, 0 visitors admitted).");
        } else {
            System.out.println("[SUCCESS] Show '" + getName() + "' completed performance #"
                    + getNumOfCycles() + ", admitting " + admitted + " visitor(s).");
        }
        return true;
    }

    @Override
    public String toString() {
        return super.toString()
                + Display.field("Stage Name", this.stageName)
                + Display.field("Show Category", this.showCategory)
                + Display.field("Performer Count", this.performerCount);
    }
}
