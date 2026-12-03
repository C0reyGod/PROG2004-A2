/*
 * File: Attraction.java
 * Abstract base class modelling shared state and machinery for all park
 * attractions: identity, operator assignment, FIFO waiting line, visit history
 * and batch visitor serving.
 */
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/**
 * Abstract superclass for theme park attractions such as rides and shows.
 * Cannot be instantiated directly; subclasses supply their own cycle rule.
 */
public abstract class Attraction {

    public static final int MIN_CAPACITY = 1;
    public static final int MAX_CAPACITY = 200;
    public static final int MIN_DURATION_MINUTES = 1;
    public static final int MAX_DURATION_MINUTES = 180;
    public static final String DEFAULT_ZONE = "Central Plaza";
    public static final int DEFAULT_DURATION_MINUTES = 5;

    private final String attractionId;
    private String name;
    private String zone;
    private int maxCapacity;
    private int durationMinutes;
    private Staff operator;
    private int numOfCycles;

    // ArrayDeque implements FIFO Queue efficiently without per-node LinkedList overhead
    private final Queue<Visitor> waitingLine = new ArrayDeque<>();
    // ArrayList preserves service order, allows repeat visits, and supports fast iteration/copy-sorting
    private final ArrayList<Visitor> visitHistory = new ArrayList<>();

    /**
     * Constructs an Attraction with full metadata and capacity checks.
     *
     * @param attractionId    unique non-blank identifier (e.g., "ATT-101")
     * @param name            attraction display name
     * @param zone            themed park zone
     * @param maxCapacity     maximum visitors served per cycle (1-200)
     * @param durationMinutes cycle duration in minutes (1-180)
     */
    protected Attraction(String attractionId, String name, String zone,
                         int maxCapacity, int durationMinutes) {
        this.attractionId = Display.requireSafeText(attractionId, "Attraction ID");
        this.name = Display.requireSafeText(name, "Attraction name");
        this.zone = Display.requireSafeText(zone, "Park zone");
        this.maxCapacity = Display.requireRange(maxCapacity, MIN_CAPACITY, MAX_CAPACITY, "Max capacity");
        this.durationMinutes = Display.requireRange(
                durationMinutes, MIN_DURATION_MINUTES, MAX_DURATION_MINUTES, "Duration (minutes)");
        this.operator = null;
        this.numOfCycles = 0;
    }

    /**
     * Overloaded constructor supplying default zone and cycle duration.
     *
     * @param attractionId unique attraction identifier
     * @param name         attraction display name
     * @param maxCapacity  maximum visitors served per cycle
     */
    protected Attraction(String attractionId, String name, int maxCapacity) {
        this(attractionId, name, DEFAULT_ZONE, maxCapacity, DEFAULT_DURATION_MINUTES);
    }

    /**
     * Returns the concrete attraction category label.
     *
     * @return attraction type (e.g., "Ride" or "Show")
     */
    public abstract String getAttractionType();

    /**
     * Executes a single operating cycle according to subclass eligibility rules.
     *
     * @return true if the cycle ran, false if refused
     */
    public abstract boolean runOneCycle();

    // Returns immutable attraction ID
    public String getAttractionId() {
        return this.attractionId;
    }

    // Returns attraction name
    public String getName() {
        return this.name;
    }

    // Updates attraction name after validation
    public void setName(String name) {
        this.name = Display.requireSafeText(name, "Attraction name");
    }

    // Returns park zone
    public String getZone() {
        return this.zone;
    }

    // Updates park zone after validation
    public void setZone(String zone) {
        this.zone = Display.requireSafeText(zone, "Park zone");
    }

    // Returns max visitors per cycle
    public int getMaxCapacity() {
        return this.maxCapacity;
    }

    // Updates max visitors per cycle within valid bounds
    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = Display.requireRange(maxCapacity, MIN_CAPACITY, MAX_CAPACITY, "Max capacity");
    }

    // Returns cycle duration in minutes
    public int getDurationMinutes() {
        return this.durationMinutes;
    }

    // Updates cycle duration within valid bounds
    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = Display.requireRange(
                durationMinutes, MIN_DURATION_MINUTES, MAX_DURATION_MINUTES, "Duration (minutes)");
    }

    // Returns currently assigned operator, or null if unassigned
    public synchronized Staff getOperator() {
        return this.operator;
    }

    // Returns number of completed cycles
    public synchronized int getNumOfCycles() {
        return this.numOfCycles;
    }

    /**
     * Assigns a staff member to operate this attraction.
     *
     * @param staff staff member to assign
     */
    public synchronized void assignOperator(Staff staff) {
        Objects.requireNonNull(staff, "Operator must not be null.");
        this.operator = staff;
        System.out.println("[SUCCESS] Assigned operator " + staff.getName()
                + " (ID " + staff.getId() + ") to " + this.name + ".");
    }

    /**
     * Removes the currently assigned operator from this attraction.
     */
    public synchronized void removeOperator() {
        if (this.operator == null) {
            System.out.println("[WARNING] " + this.name + " currently has no operator to remove.");
            return;
        }
        String previous = this.operator.getName();
        this.operator = null;
        System.out.println("[SUCCESS] Removed operator " + previous + " from " + this.name + ".");
    }

    // ------------------------------------------------------------------
    // Part 3: Waiting Line (FIFO Queue)
    // ------------------------------------------------------------------

    /**
     * Adds a visitor to the back of the waiting line if not already queued.
     *
     * @param visitor visitor joining the queue
     * @return true if added, false if already waiting in this line
     */
    public synchronized boolean addVisitorToQueue(Visitor visitor) {
        Objects.requireNonNull(visitor, "Visitor must not be null.");
        if (this.waitingLine.contains(visitor)) {
            System.out.println("[WARNING] " + visitor.getName() + " (ID " + visitor.getId()
                    + ") is already waiting in the queue for " + this.name + ".");
            return false;
        }
        this.waitingLine.offer(visitor);
        System.out.println("[SUCCESS] " + visitor.getName() + " (ID " + visitor.getId()
                + ") joined the waiting line for " + this.name
                + ". Queue size: " + this.waitingLine.size());
        return true;
    }

    /**
     * Removes and returns the visitor at the front of the waiting line.
     *
     * @return next visitor to be served, or null if the queue is empty
     */
    public synchronized Visitor removeVisitorFromQueue() {
        Visitor next = this.waitingLine.poll();
        if (next == null) {
            System.out.println("[WARNING] Cannot remove visitor: waiting line for "
                    + this.name + " is empty.");
            return null;
        }
        System.out.println("[SUCCESS] Removed " + next.getName() + " (ID " + next.getId()
                + ") from the front of " + this.name + "'s waiting line. Remaining: "
                + this.waitingLine.size());
        return next;
    }

    /**
     * Displays all waiting visitors in FIFO order using an Iterator.
     */
    public synchronized void printQueue() {
        System.out.println("  Waiting Line - " + this.name + " (" + this.waitingLine.size() + " waiting):");
        if (this.waitingLine.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        printWithIterator(this.waitingLine.iterator());
    }

    // Returns an immutable snapshot of the current waiting line
    public synchronized List<Visitor> getWaitingLineSnapshot() {
        return List.copyOf(this.waitingLine);
    }

    // Returns number of waiting visitors
    public synchronized int getQueueSize() {
        return this.waitingLine.size();
    }

    // ------------------------------------------------------------------
    // Part 4: Visit History
    // ------------------------------------------------------------------

    /**
     * Records a served visitor in this attraction's visit history.
     *
     * @param visitor served visitor
     */
    public synchronized void addVisitorToHistory(Visitor visitor) {
        Objects.requireNonNull(visitor, "Visitor must not be null.");
        this.visitHistory.add(visitor);
        System.out.println("[SUCCESS] Recorded " + visitor.getName() + " (ID " + visitor.getId()
                + ") in " + this.name + "'s visit history. Total served: " + this.visitHistory.size());
    }

    /**
     * Checks whether a given visitor already appears in the visit history.
     *
     * @param visitor visitor to look for (matched by equals/ID)
     * @return true if present at least once
     */
    public synchronized boolean checkVisitorFromHistory(Visitor visitor) {
        Objects.requireNonNull(visitor, "Visitor must not be null.");
        boolean found = this.visitHistory.contains(visitor);
        System.out.println("[INFO] History check for " + visitor.getName()
                + " (ID " + visitor.getId() + ") on " + this.name + ": "
                + (found ? "FOUND" : "NOT FOUND"));
        return found;
    }

    /**
     * Reports and returns how many visitor seats this attraction has served.
     *
     * @return number of entries in visit history
     */
    public synchronized int numberOfVisitors() {
        int count = this.visitHistory.size();
        System.out.println("[INFO] " + this.name + " has served " + count + " visitor seat(s) so far.");
        return count;
    }

    /**
     * Displays all visitors in the visit history using an Iterator.
     */
    public synchronized void printHistory() {
        System.out.println("  Visit History (Service Order) - " + this.name
                + " (" + this.visitHistory.size() + " total):");
        if (this.visitHistory.isEmpty()) {
            System.out.println("    (no visitors served yet)");
            return;
        }
        printWithIterator(this.visitHistory.iterator());
    }

    /**
     * Displays a sorted copy of the visit history ordered naturally by visitor age.
     */
    public synchronized void printHistorySortedByAge() {
        ArrayList<Visitor> sorted = new ArrayList<>(this.visitHistory);
        Collections.sort(sorted);
        System.out.println("  Visit History (Sorted by Age) - " + this.name
                + " (" + sorted.size() + " total):");
        if (sorted.isEmpty()) {
            System.out.println("    (no visitors served yet)");
            return;
        }
        printWithIterator(sorted.iterator());
    }

    /**
     * Displays a sorted copy of the visit history ordered by a custom Comparator.
     *
     * @param comparator comparator defining the ordering
     * @param orderLabel label describing the ordering for console output
     */
    public synchronized void printHistorySorted(Comparator<Visitor> comparator, String orderLabel) {
        Objects.requireNonNull(comparator, "Comparator must not be null.");
        ArrayList<Visitor> sorted = new ArrayList<>(this.visitHistory);
        sorted.sort(comparator);
        System.out.println("  Visit History (" + orderLabel + ") - " + this.name
                + " (" + sorted.size() + " total):");
        if (sorted.isEmpty()) {
            System.out.println("    (no visitors served yet)");
            return;
        }
        printWithIterator(sorted.iterator());
    }

    // Returns an immutable snapshot of the visit history
    public synchronized List<Visitor> getVisitHistorySnapshot() {
        return List.copyOf(this.visitHistory);
    }

    // Returns current seat count in visit history
    public synchronized int getHistorySize() {
        return this.visitHistory.size();
    }

    // ------------------------------------------------------------------
    // Protected Cycle Helpers & Package Restore Support
    // ------------------------------------------------------------------

    /**
     * Serves up to maxCapacity visitors from the front of the waiting line and
     * moves them into visitHistory.
     *
     * @return number of visitors served in this batch
     */
    protected synchronized int serveNextBatch() {
        int served = 0;
        while (served < this.maxCapacity && !this.waitingLine.isEmpty()) {
            Visitor visitor = this.waitingLine.poll();
            this.visitHistory.add(visitor);
            served++;
            System.out.println("    -> Served: " + visitor.getName()
                    + " (ID " + visitor.getId() + ", " + visitor.getTicketType() + ")");
        }
        return served;
    }

    // Increments the cycle counter after a cycle completes
    protected synchronized void incrementCycles() {
        this.numOfCycles = this.numOfCycles + 1;
    }

    // Package-private restore helper used exclusively by ParkIO during load
    synchronized void restoreSnapshot(Staff operator, int numOfCycles,
                                      List<Visitor> waiting, List<Visitor> history) {
        if (numOfCycles < 0) {
            throw new IllegalArgumentException("Cycle count cannot be negative: " + numOfCycles);
        }
        Objects.requireNonNull(waiting, "waiting list must not be null");
        Objects.requireNonNull(history, "history list must not be null");
        this.operator = operator;
        this.numOfCycles = numOfCycles;
        this.waitingLine.clear();
        for (Visitor v : waiting) {
            Objects.requireNonNull(v, "waiting visitor must not be null");
            if (!this.waitingLine.contains(v)) {
                this.waitingLine.offer(v);
            }
        }
        this.visitHistory.clear();
        for (Visitor v : history) {
            Objects.requireNonNull(v, "history visitor must not be null");
            this.visitHistory.add(v);
        }
    }

    // Shared Iterator traversal helper formatting one visitor per line
    private static void printWithIterator(Iterator<Visitor> iterator) {
        int index = 1;
        while (iterator.hasNext()) {
            Visitor v = iterator.next();
            System.out.println("    " + index + ". ID " + v.getId() + " | " + v.getName()
                    + " | Age " + v.getAge() + " | " + v.getTicketType());
            index++;
        }
    }

    // Formats shared attraction metadata using Display helpers
    @Override
    public String toString() {
        String opLabel = (this.operator == null) ? "Unassigned"
                : this.operator.getName() + " (ID " + this.operator.getId() + ")";
        return Display.field("Attraction ID", this.attractionId)
                + Display.field("Name", this.name)
                + Display.field("Type", getAttractionType())
                + Display.field("Zone", this.zone)
                + Display.field("Max Capacity / Cycle", this.maxCapacity)
                + Display.field("Duration (mins)", this.durationMinutes)
                + Display.field("Operator", opLabel)
                + Display.field("Cycles Completed", this.numOfCycles)
                + Display.field("Waiting in Queue", getQueueSize())
                + Display.field("Total Seats Served", getHistorySize());
    }

    // Two attractions of the same type are equal when their attractionId matches
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Attraction other = (Attraction) o;
        return Objects.equals(this.attractionId, other.attractionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.attractionId);
    }
}
