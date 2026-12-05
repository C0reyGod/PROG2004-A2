/*
 * File: ThemePark.java
 * Central park manager coordinating registered attractions (HashMap), staff
 * and visitor directories, toilets, distinct visitor counts (HashSet) and a
 * thread-safe park-wide tally kept through synchronized methods.
 */
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Manages the theme park's attractions, staff, visitors and toilets with O(1)
 * lookup by ID, CRUD operations, distinct visitor reporting and a park-wide
 * tally of served visitors.
 */
public class ThemePark {

    private final String parkName;
    // HashMaps give O(1) lookup by unique ID across park assets and people
    private final Map<String, Attraction> attractions = new HashMap<>();
    private final Map<String, Staff> staffDirectory = new HashMap<>();
    private final Map<String, Visitor> visitorDirectory = new HashMap<>();
    private final Map<String, Toilet> toilets = new HashMap<>();

    private int totalVisitorsServed;

    /** Creates an empty ThemePark with a validated name */
    public ThemePark(String parkName) {
        this.parkName = Display.requireSafeText(parkName, "Park name");
    }

    /** Default constructor: an empty park called "Unnamed Theme Park" */
    public ThemePark() {
        this("Unnamed Theme Park");
    }

    /** Private constructor used by restore() once the snapshot has been validated */
    private ThemePark(String parkName, Collection<Staff> staffList, Collection<Visitor> visitors,
                      Collection<Toilet> toiletList, Collection<Attraction> loadedAttractions) {
        this.parkName = parkName;
        for (Staff s : staffList) {
            this.staffDirectory.put(s.getId(), s);
        }
        for (Visitor v : visitors) {
            this.visitorDirectory.put(v.getId(), v);
        }
        for (Toilet t : toiletList) {
            this.toilets.put(t.getFacilityId(), t);
        }
        for (Attraction attraction : loadedAttractions) {
            this.attractions.put(attraction.getAttractionId(), attraction);
            if (attraction.getOperator() != null) {
                this.staffDirectory.put(attraction.getOperator().getId(), attraction.getOperator());
            }
            for (Visitor v : attraction.getWaitingLineSnapshot()) {
                this.visitorDirectory.put(v.getId(), v);
            }
            for (Visitor v : attraction.getVisitHistorySnapshot()) {
                this.visitorDirectory.put(v.getId(), v);
                this.totalVisitorsServed++;
            }
        }
    }

    /** Rebuilds a consistent ThemePark from validated collections (used by ParkIO) */
    public static ThemePark restore(String parkName, Collection<Staff> staffList,
                                    Collection<Visitor> visitors, Collection<Toilet> toiletList,
                                    Collection<Attraction> loadedAttractions) {
        if (staffList == null || visitors == null || toiletList == null || loadedAttractions == null) {
            throw new IllegalArgumentException("Restore collections must not be null.");
        }
        return new ThemePark(Display.requireSafeText(parkName, "Park name"),
                staffList, visitors, toiletList, loadedAttractions);
    }

    /** Returns the park display name */
    public String getParkName() {
        return this.parkName;
    }

    // ---- Staff directory (Part 1) ----

    /** Registers a staff member unless the numeric ID is already taken */
    public synchronized boolean registerStaff(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("Staff must not be null.");
        }
        if (this.staffDirectory.containsKey(staff.getId())) {
            Display.log("WARNING", "Staff ID " + staff.getId() + " already exists.");
            return false;
        }
        this.staffDirectory.put(staff.getId(), staff);
        Display.log("SUCCESS", "Registered staff " + staff.getLabel() + ".");
        return true;
    }

    /** Looks up a staff member by numeric ID; null when absent */
    public synchronized Staff findStaffById(String id) {
        return this.staffDirectory.get(Display.requireNumericId(id, "Staff ID"));
    }

    /** Removes a staff member and clears them from any attraction they operate */
    public synchronized boolean removeStaff(String id) {
        String cleaned = Display.requireNumericId(id, "Staff ID");
        Staff removed = this.staffDirectory.remove(cleaned);
        if (removed == null) {
            Display.log("WARNING", "No staff found with ID " + cleaned + ".");
            return false;
        }
        for (Attraction attraction : this.attractions.values()) {
            if (removed.equals(attraction.getOperator())) {
                attraction.removeOperator();
            }
        }
        Display.log("SUCCESS", "Removed staff " + removed.getLabel() + ".");
        return true;
    }

    /** Returns a defensive copy of the registered staff in registration order */
    public synchronized List<Staff> getStaff() {
        List<Staff> staff = new ArrayList<>(this.staffDirectory.values());
        Collections.sort(staff, new RegistrationOrderComparator());
        return staff;
    }

    // ---- Visitor directory (Part 1) ----

    /** Registers a visitor unless the numeric ID is already registered */
    public synchronized boolean registerVisitor(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Visitor must not be null.");
        }
        if (this.visitorDirectory.containsKey(visitor.getId())) {
            Display.log("WARNING", "Visitor ID " + visitor.getId() + " already exists.");
            return false;
        }
        this.visitorDirectory.put(visitor.getId(), visitor);
        Display.log("SUCCESS", "Registered visitor " + visitor.getLabel() + ".");
        return true;
    }

    /** Looks up a registered visitor by numeric ID; null when absent */
    public synchronized Visitor findVisitorById(String id) {
        return this.visitorDirectory.get(Display.requireNumericId(id, "Visitor ID"));
    }

    /** Removes a visitor from the directory and from every waiting line */
    public synchronized boolean removeVisitor(String id) {
        String cleaned = Display.requireNumericId(id, "Visitor ID");
        Visitor removed = this.visitorDirectory.remove(cleaned);
        if (removed == null) {
            Display.log("WARNING", "No visitor found with ID " + cleaned + ".");
            return false;
        }
        for (Attraction attraction : this.attractions.values()) {
            if (attraction.getWaitingLineSnapshot().contains(removed)) {
                attraction.removeVisitorFromQueueById(cleaned);
            }
        }
        Display.log("SUCCESS", "Removed visitor " + removed.getLabel() + ".");
        return true;
    }

    /** Returns a defensive copy of the registered visitors in registration order */
    public synchronized List<Visitor> getVisitors() {
        List<Visitor> visitors = new ArrayList<>(this.visitorDirectory.values());
        Collections.sort(visitors, new RegistrationOrderComparator());
        return visitors;
    }

    /** Returns a sorted copy of the visitors: natural age order, or by the given comparator */
    public synchronized List<Visitor> getSortedVisitors(Comparator<Visitor> comparator) {
        List<Visitor> sorted = new ArrayList<>(this.visitorDirectory.values());
        if (comparator == null) {
            Collections.sort(sorted);
        } else {
            Collections.sort(sorted, comparator);
        }
        return sorted;
    }

    // ---- Toilets (Part 2) ----

    /** Registers a toilet facility unless its ID is already taken */
    public synchronized boolean registerToilet(Toilet toilet) {
        if (toilet == null) {
            throw new IllegalArgumentException("Toilet must not be null.");
        }
        if (this.toilets.containsKey(toilet.getFacilityId())) {
            Display.log("WARNING", "Toilet ID '" + toilet.getFacilityId() + "' already exists.");
            return false;
        }
        this.toilets.put(toilet.getFacilityId(), toilet);
        Display.log("SUCCESS", "Registered " + toilet.getInspectableLabel() + ".");
        return true;
    }

    /** Looks up a toilet facility by ID; null when absent */
    public synchronized Toilet findToiletById(String facilityId) {
        return this.toilets.get(Display.requireText(facilityId, "Facility ID"));
    }

    /** Removes a toilet facility by ID */
    public synchronized boolean removeToilet(String facilityId) {
        String cleaned = Display.requireText(facilityId, "Facility ID");
        Toilet removed = this.toilets.remove(cleaned);
        if (removed == null) {
            Display.log("WARNING", "No toilet found with ID '" + cleaned + "'.");
            return false;
        }
        Display.log("SUCCESS", "Removed " + removed.getInspectableLabel() + ".");
        return true;
    }

    /** Returns a defensive copy of the registered toilets */
    public synchronized List<Toilet> getToilets() {
        return new ArrayList<>(this.toilets.values());
    }

    // ---- Attraction management and reporting (Part 6) ----

    /** Registers an attraction unless its ID is already registered */
    public synchronized boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("Attraction must not be null.");
        }
        String id = attraction.getAttractionId();
        if (this.attractions.containsKey(id)) {
            Display.log("WARNING", "Attraction ID '" + id + "' is already registered.");
            return false;
        }
        this.attractions.put(id, attraction);
        Display.log("SUCCESS", "Registered " + attraction.getAttractionType() + " '"
                + attraction.getName() + "' (ID: " + id + ") in " + this.parkName + ".");
        return true;
    }

    /** Retrieves an attraction directly by its unique ID in O(1) time */
    public synchronized Attraction findAttractionById(String attractionId) {
        String cleaned = Display.requireText(attractionId, "Attraction ID");
        Attraction found = this.attractions.get(cleaned);
        if (found == null) {
            Display.log("WARNING", "Lookup failed: no attraction found with ID '" + cleaned + "'.");
        } else {
            Display.log("SUCCESS", "Found attraction '" + found.getName() + "' ("
                    + found.getAttractionType() + ") for ID '" + cleaned + "'.");
        }
        return found;
    }

    /** Returns the ride with the given ID, or null when the ID is unknown or belongs to a show */
    public synchronized Ride findRideById(String attractionId) {
        Attraction found = this.attractions.get(attractionId);
        if (found instanceof Ride) {
            return (Ride) found;
        }
        return null;
    }

    /** Returns the show with the given ID, or null when the ID is unknown or belongs to a ride */
    public synchronized Show findShowById(String attractionId) {
        Attraction found = this.attractions.get(attractionId);
        if (found instanceof Show) {
            return (Show) found;
        }
        return null;
    }

    /** Removes an attraction from the park by ID */
    public synchronized boolean removeAttraction(String attractionId) {
        String cleaned = Display.requireText(attractionId, "Attraction ID");
        Attraction removed = this.attractions.remove(cleaned);
        if (removed == null) {
            Display.log("WARNING", "No attraction found with ID '" + cleaned + "'.");
            return false;
        }
        Display.log("SUCCESS", "Removed attraction '" + removed.getName() + "' (ID: " + cleaned + ").");
        return true;
    }

    /** Reports the seats served (including repeat visits), waiting and cycles of every attraction */
    public synchronized void reportAttractionSeatCounts() {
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
            System.out.println("  [" + attraction.getAttractionId() + "] " + attraction.getName()
                    + " (" + attraction.getAttractionType() + ")"
                    + " -> Seats Served: " + seats
                    + " | Waiting: " + attraction.getQueueSize()
                    + " | Cycles: " + attraction.getNumOfCycles());
        }
        System.out.println("  Total Seats Across All Attractions: " + totalSeats);
    }

    /** Unites the history of every attraction in a HashSet, counting each visitor once */
    public synchronized Set<Visitor> getDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : this.attractions.values()) {
            distinct.addAll(attraction.getVisitHistorySnapshot());
        }
        return distinct;
    }

    /** Reports how many distinct visitors the whole park has served */
    public synchronized int reportDistinctVisitorCount() {
        int distinctCount = getDistinctVisitors().size();
        Display.log("INFO", "Distinct visitors served across " + this.parkName
                + ": " + distinctCount + " unique person(s).");
        return distinctCount;
    }

    /** Returns a defensive copy of the registered attractions */
    public synchronized List<Attraction> getAttractions() {
        return new ArrayList<>(this.attractions.values());
    }

    // ---- Part 8: thread-safe park-wide tally of served visitors ----

    /** Resets the park-wide tally to zero before a concurrent run */
    public synchronized void resetParkTally() {
        this.totalVisitorsServed = 0;
    }

    /** Adds the visitors served by one completed cycle to the park-wide tally */
    public synchronized void addServedToTally(int servedCount) {
        if (servedCount > 0) {
            this.totalVisitorsServed = this.totalVisitorsServed + servedCount;
        }
    }

    /** Returns the current park-wide tally */
    public synchronized int getTotalVisitorsServed() {
        return this.totalVisitorsServed;
    }
}
