/*
 * File: Attraction.java
 * Abstract base class holding the state shared by every park attraction:
 * identity, operator, FIFO waiting line, visit history and batch serving.
 */
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/**
 * Abstract superclass for theme park attractions such as rides and shows.
 * Cannot be instantiated directly; each subclass supplies its own cycle rule.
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

    // ArrayDeque is a FIFO Queue with no fixed size limit
    private final Queue<Visitor> waitingLine = new ArrayDeque<>();
    // ArrayList keeps service order and allows repeat visits by the same visitor
    private final ArrayList<Visitor> visitHistory = new ArrayList<>();

    /** Constructs an Attraction with validated metadata */
    protected Attraction(String attractionId, String name, String zone,
                         int maxCapacity, int durationMinutes) {
        this.attractionId = Display.requireSafeText(attractionId, "Attraction ID");
        this.name = Display.requireSafeText(name, "Attraction name");
        this.zone = Display.requireSafeText(zone, "Park zone");
        this.maxCapacity = Display.requireRange(maxCapacity, MIN_CAPACITY, MAX_CAPACITY, "Max capacity");
        this.durationMinutes = Display.requireRange(
                durationMinutes, MIN_DURATION_MINUTES, MAX_DURATION_MINUTES, "Duration (minutes)");
    }

    /** Convenience constructor using the default zone and cycle duration */
    protected Attraction(String attractionId, String name, int maxCapacity) {
        this(attractionId, name, DEFAULT_ZONE, maxCapacity, DEFAULT_DURATION_MINUTES);
    }

    // Counter for placeholder IDs handed out by the default constructors of Ride and Show
    private static int nextDefaultAttraction = 900;

    /** Returns a fresh attraction ID for rides and shows created through a default constructor */
    protected static String nextDefaultAttractionId() {
        nextDefaultAttraction++;
        return "ATT-" + nextDefaultAttraction;
    }

    /** Returns the category label ("Ride" or "Show") of the concrete subclass */
    public abstract String getAttractionType();

    /** Returns this attraction as an inspection target, or null when the type cannot be inspected */
    public abstract Inspectable asInspectable();

    /** Runs one operating cycle under the subclass eligibility rule */
    public abstract boolean runOneCycle();

    /** Returns the immutable attraction ID (no setter: the ID identifies the attraction) */
    public String getAttractionId() {
        return this.attractionId;
    }

    /** Returns the attraction name */
    public String getName() {
        return this.name;
    }

    /** Updates the attraction name after validation */
    public void setName(String name) {
        this.name = Display.requireSafeText(name, "Attraction name");
    }

    /** Returns the themed park zone */
    public String getZone() {
        return this.zone;
    }

    /** Updates the park zone after validation */
    public void setZone(String zone) {
        this.zone = Display.requireSafeText(zone, "Park zone");
    }

    /** Returns the maximum number of visitors served per cycle */
    public int getMaxCapacity() {
        return this.maxCapacity;
    }

    /** Updates the per-cycle capacity after validating the 1-200 range */
    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = Display.requireRange(maxCapacity, MIN_CAPACITY, MAX_CAPACITY, "Max capacity");
    }

    /** Returns the cycle duration in minutes */
    public int getDurationMinutes() {
        return this.durationMinutes;
    }

    /** Updates the cycle duration after range validation */
    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = Display.requireRange(
                durationMinutes, MIN_DURATION_MINUTES, MAX_DURATION_MINUTES, "Duration (minutes)");
    }

    /** Returns the assigned operator, or null when the attraction has none */
    public synchronized Staff getOperator() {
        return this.operator;
    }

    /** Returns "Unassigned" or the assigned operator's log label */
    public synchronized String getOperatorLabel() {
        return (this.operator == null) ? "Unassigned" : this.operator.getLabel();
    }

    /** Returns the number of completed cycles */
    public synchronized int getNumOfCycles() {
        return this.numOfCycles;
    }

    /** Returns the number of visitors currently waiting in line */
    public synchronized int getQueueSize() {
        return this.waitingLine.size();
    }

    /** Returns the total number of seats recorded in the visit history */
    public synchronized int getHistorySize() {
        return this.visitHistory.size();
    }

    /** Returns a defensive copy of the waiting line in FIFO order */
    public synchronized List<Visitor> getWaitingLineSnapshot() {
        return new ArrayList<>(this.waitingLine);
    }

    /** Returns a defensive copy of the visit history in service order */
    public synchronized List<Visitor> getVisitHistorySnapshot() {
        return new ArrayList<>(this.visitHistory);
    }

    /** Assigns a staff member to operate this attraction */
    public synchronized void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("Operator must not be null.");
        }
        this.operator = staff;
        Display.log("SUCCESS", "Assigned operator " + staff.getLabel() + " to " + this.name + ".");
    }

    /** Removes the current operator, if there is one */
    public synchronized void removeOperator() {
        if (this.operator == null) {
            Display.log("WARNING", this.name + " has no operator to remove.");
            return;
        }
        Display.log("SUCCESS", "Removed operator " + this.operator.getLabel() + " from " + this.name + ".");
        this.operator = null;
    }

    /** Adds a visitor to the back of the line unless they are already waiting */
    public synchronized boolean addVisitorToQueue(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Visitor must not be null.");
        }
        if (this.waitingLine.contains(visitor)) {
            Display.log("WARNING", visitor.getLabel() + " is already waiting for " + this.name + ".");
            return false;
        }
        this.waitingLine.offer(visitor);
        Display.log("SUCCESS", visitor.getLabel() + " joined the line for " + this.name
                + ". Queue size: " + this.waitingLine.size());
        return true;
    }

    /** Removes and returns the visitor at the front of the line; null when empty */
    public synchronized Visitor removeVisitorFromQueue() {
        Visitor next = this.waitingLine.poll();
        if (next == null) {
            Display.log("WARNING", "Cannot remove a visitor: the line for " + this.name + " is empty.");
        } else {
            Display.log("SUCCESS", "Next to be served: " + next.getLabel() + " left the line for "
                    + this.name + ". Remaining: " + this.waitingLine.size());
        }
        return next;
    }

    /** Removes a specific visitor from the waiting line by ID */
    public synchronized boolean removeVisitorFromQueueById(String visitorId) {
        String id = Display.requireNumericId(visitorId, "Visitor ID");
        Visitor removed = removeById(this.waitingLine, id);
        if (removed == null) {
            Display.log("WARNING", "Visitor ID " + id + " is not in the line for " + this.name + ".");
            return false;
        }
        Display.log("SUCCESS", "Removed " + removed.getLabel() + " from the line for " + this.name + ".");
        return true;
    }

    /** Displays the waiting visitors in the order they joined */
    public synchronized void printQueue() {
        Display.printVisitors("Waiting Line - " + this.name, this.waitingLine);
    }

    /** Records a served visitor in the visit history */
    public synchronized void addVisitorToHistory(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Visitor must not be null.");
        }
        this.visitHistory.add(visitor);
        Display.log("SUCCESS", "Recorded " + visitor.getLabel() + " in the history of " + this.name
                + ". Total served: " + this.visitHistory.size());
    }

    /** Checks whether a visitor (equal by ID) appears in the history */
    public synchronized boolean checkVisitorFromHistory(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Visitor must not be null.");
        }
        boolean found = this.visitHistory.contains(visitor);
        Display.log("INFO", "History check for " + visitor.getLabel() + " on " + this.name
                + ": " + (found ? "FOUND" : "NOT FOUND"));
        return found;
    }

    /** Removes the first history record for the given visitor ID */
    public synchronized boolean removeVisitorFromHistoryById(String visitorId) {
        String id = Display.requireNumericId(visitorId, "Visitor ID");
        Visitor removed = removeById(this.visitHistory, id);
        if (removed == null) {
            Display.log("WARNING", "Visitor ID " + id + " has no history entry in " + this.name + ".");
            return false;
        }
        Display.log("SUCCESS", "Removed one history record for " + removed.getLabel()
                + " from " + this.name + ".");
        return true;
    }

    /** Reports how many visitor seats this attraction has served */
    public synchronized int numberOfVisitors() {
        Display.log("INFO", this.name + " has served " + this.visitHistory.size() + " visitor seat(s).");
        return this.visitHistory.size();
    }

    /** Displays the history in service order */
    public synchronized void printHistory() {
        Display.printVisitors("Visit History (Service Order) - " + this.name, this.visitHistory);
    }

    /** Displays a copy of the history in natural (age) order */
    public synchronized void printHistorySortedByAge() {
        printHistorySorted(null, "Sorted by Age");
    }

    /** Displays a copy of the history ordered by the comparator (null means natural order) */
    public synchronized void printHistorySorted(Comparator<Visitor> comparator, String orderLabel) {
        ArrayList<Visitor> sorted = new ArrayList<>(this.visitHistory);
        if (comparator == null) {
            Collections.sort(sorted);
        } else {
            Collections.sort(sorted, comparator);
        }
        Display.printVisitors("Visit History (" + orderLabel + ") - " + this.name, sorted);
    }

    /** Moves up to maxCapacity visitors from the front of the line into the history */
    protected synchronized int serveNextBatch() {
        int served = 0;
        while (served < this.maxCapacity && !this.waitingLine.isEmpty()) {
            Visitor visitor = this.waitingLine.poll();
            this.visitHistory.add(visitor);
            served++;
            Display.log("SERVED", visitor.getLabel() + ", " + visitor.getTicketType());
        }
        return served;
    }

    /** Counts one more completed cycle */
    protected synchronized void incrementCycles() {
        this.numOfCycles++;
    }

    /** Serialises this attraction as one comma-separated backup record; each subclass builds its own line */
    public abstract String toCsv();

    /** Returns the four trailing columns shared by every attraction: operator, cycles, queue, history */
    protected synchronized String commonCsv() {
        String operatorId = (this.operator == null) ? "" : this.operator.getId();
        return operatorId + "," + this.numOfCycles + "," + joinIds(this.waitingLine)
                + "," + joinIds(this.visitHistory);
    }

    /** Joins visitor IDs with ';' for the waiting-line and history columns */
    protected static String joinIds(Collection<Visitor> visitors) {
        String ids = "";
        for (Visitor v : visitors) {
            ids = ids + (ids.isEmpty() ? "" : ";") + v.getId();
        }
        return ids;
    }

    /** Package-private: lets ParkIO rebuild the state of a freshly constructed attraction */
    synchronized void restoreSnapshot(Staff operator, int numOfCycles,
                                      List<Visitor> waiting, List<Visitor> history) {
        this.operator = operator;
        this.numOfCycles = Display.requireRange(numOfCycles, 0, Integer.MAX_VALUE, "Cycle count");
        this.waitingLine.clear();
        for (Visitor visitor : waiting) {
            if (!this.waitingLine.contains(visitor)) {
                this.waitingLine.offer(visitor);
            }
        }
        this.visitHistory.clear();
        this.visitHistory.addAll(history);
    }

    /** Removes the first visitor with the given ID from a collection; null when absent */
    private static Visitor removeById(Collection<Visitor> visitors, String id) {
        Iterator<Visitor> iterator = visitors.iterator();
        while (iterator.hasNext()) {
            Visitor current = iterator.next();
            if (current.getId().equals(id)) {
                iterator.remove();
                return current;
            }
        }
        return null;
    }

    /** Formats the shared attraction fields into aligned key-value rows */
    @Override
    public synchronized String toString() {
        return Display.field("Attraction ID", this.attractionId)
                + Display.field("Name", this.name)
                + Display.field("Type", getAttractionType())
                + Display.field("Zone", this.zone)
                + Display.field("Max Capacity / Cycle", this.maxCapacity)
                + Display.field("Duration (mins)", this.durationMinutes)
                + Display.field("Operator", getOperatorLabel())
                + Display.field("Cycles Completed", this.numOfCycles)
                + Display.field("Waiting in Queue", this.waitingLine.size())
                + Display.field("Total Seats Served", this.visitHistory.size());
    }

    /** Two attractions of the same type are equal when their IDs match */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return this.attractionId.equals(((Attraction) o).attractionId);
    }

    /** Consistent with equals(): hashes on the ID only */
    @Override
    public int hashCode() {
        return Objects.hash(this.attractionId);
    }
}
