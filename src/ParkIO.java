 /*
 * File: ParkIO.java
 * Persistence layer that saves and restores a ThemePark as one tagged text
 * file, keeping all java.io code out of the model classes.
 */
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Saves a ThemePark to, and loads it from, a tagged text file: one record per
 * line, values separated by commas, waiting-line and history IDs by semicolons.
 * <pre>
 *   PARK,parkName
 *   STAFF,id,name,age,gender,phone,role,department,shift,certified
 *   VISITOR,id,name,age,gender,phone,ticketType,heightCm,entryGate,emergencyContact
 *   TOILET,facilityId,location,stallCount,accessible,closed,outcome
 *   RIDE,id,name,zone,capacity,minutes,category,minHeight,closed,outcome,operatorId,cycles,waitingIds,historyIds
 *   SHOW,id,name,zone,capacity,minutes,stage,category,performers,operatorId,cycles,waitingIds,historyIds
 * </pre>
 */
public final class ParkIO {

    // State of one load operation, so the parse helpers need no long parameter lists
    private final Map<String, Staff> staffById = new HashMap<>();
    private final Map<String, Visitor> visitorsById = new HashMap<>();
    private final Map<String, Toilet> toiletsById = new HashMap<>();
    private final Set<String> attractionIds = new HashSet<>();
    private final List<String> problems = new ArrayList<>();
    private String parkName;
    private int lineNumber;

    /** Utility class: never instantiated */
    private ParkIO() {
    }

    // ---- Save ----

    /** Saves the whole park to a file; try-with-resources always closes the writer */
    public static void save(ThemePark park, File file) throws IOException {
        // Each person is written once, however many attractions refer to them
        Map<String, Staff> staff = new HashMap<>();
        for (Staff s : park.getStaff()) {
            staff.put(s.getId(), s);
        }
        Map<String, Visitor> visitors = new HashMap<>();
        for (Visitor v : park.getVisitors()) {
            visitors.put(v.getId(), v);
        }
        for (Attraction a : park.getAttractions()) {
            if (a.getOperator() != null) {
                staff.put(a.getOperator().getId(), a.getOperator());
            }
            for (Visitor v : a.getWaitingLineSnapshot()) {
                visitors.put(v.getId(), v);
            }
            for (Visitor v : a.getVisitHistorySnapshot()) {
                visitors.put(v.getId(), v);
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writeLine(writer, "PARK," + park.getParkName());
            for (Staff s : staff.values()) {
                writeLine(writer, formatStaff(s));
            }
            for (Visitor v : visitors.values()) {
                writeLine(writer, formatVisitor(v));
            }
            for (Toilet t : park.getToilets()) {
                writeLine(writer, formatToilet(t));
            }
            for (Attraction a : park.getAttractions()) {
                if (a instanceof Ride) {
                    writeLine(writer, formatRide((Ride) a));
                } else if (a instanceof Show) {
                    writeLine(writer, formatShow((Show) a));
                }
            }
        }
        Display.log("SUCCESS", "Saved park '" + park.getParkName() + "' to " + file.getPath() + " ("
                + staff.size() + " staff, " + visitors.size() + " visitors, "
                + park.getAttractions().size() + " attractions).");
    }

    /** Writes one record followed by the platform line separator */
    private static void writeLine(BufferedWriter writer, String line) throws IOException {
        writer.write(line);
        writer.newLine();
    }

    /** Serialises a staff member as comma-separated fields */
    private static String formatStaff(Staff s) {
        return "STAFF," + s.getId() + "," + s.getName() + "," + s.getAge() + "," + s.getGender()
                + "," + s.getPhone() + "," + s.getRole() + "," + s.getDepartment() + ","
                + s.getShift() + "," + s.isInspectionCertified();
    }

    /** Serialises a visitor as comma-separated fields */
    private static String formatVisitor(Visitor v) {
        return "VISITOR," + v.getId() + "," + v.getName() + "," + v.getAge() + "," + v.getGender()
                + "," + v.getPhone() + "," + v.getTicketType() + "," + v.getHeightCm() + ","
                + v.getEntryGate() + "," + v.getEmergencyContact();
    }

    /** Serialises a toilet as comma-separated fields */
    private static String formatToilet(Toilet t) {
        return "TOILET," + t.getFacilityId() + "," + t.getLocation() + "," + t.getStallCount() + ","
                + t.isWheelchairAccessible() + "," + t.isClosedForInspection() + ","
                + t.getLastInspectionOutcome();
    }

    /** Serialises a ride as comma-separated fields */
    private static String formatRide(Ride r) {
        return "RIDE," + r.getAttractionId() + "," + r.getName() + "," + r.getZone() + ","
                + r.getMaxCapacity() + "," + r.getDurationMinutes() + "," + r.getRideCategory() + ","
                + r.getMinHeightCm() + "," + r.isClosedForInspection() + ","
                + r.getLastInspectionOutcome() + "," + formatCommon(r);
    }

    /** Serialises a show as comma-separated fields */
    private static String formatShow(Show s) {
        return "SHOW," + s.getAttractionId() + "," + s.getName() + "," + s.getZone() + ","
                + s.getMaxCapacity() + "," + s.getDurationMinutes() + "," + s.getStageName() + ","
                + s.getShowCategory() + "," + s.getPerformerCount() + "," + formatCommon(s);
    }

    /** The four trailing fields shared by every attraction */
    private static String formatCommon(Attraction a) {
        String operatorId = (a.getOperator() == null) ? "" : a.getOperator().getId();
        return operatorId + "," + a.getNumOfCycles() + "," + joinIds(a.getWaitingLineSnapshot())
                + "," + joinIds(a.getVisitHistorySnapshot());
    }

    /** Joins visitor IDs with ';' for the waiting-line and history columns */
    private static String joinIds(List<Visitor> visitors) {
        String ids = "";
        for (Visitor v : visitors) {
            ids = ids + (ids.isEmpty() ? "" : ";") + v.getId();
        }
        return ids;
    }

    // ---- Load ----

/**
     * Restores a park from a file. A missing or unreadable file throws a checked
     * ParkLoadException; a malformed line is reported and skipped, so one bad
     * line never costs the rest of the park's data.
     */
    public static ThemePark load(File file) throws ParkLoadException {
        if (!file.isFile() || !file.canRead()) {
            throw new ParkLoadException("Backup file is missing or unreadable: " + file.getPath());
        }
        return new ParkIO().read(file);
    }

    /** Parses every record, skipping bad lines and collecting their problems */
    private ThemePark read(File file) throws ParkLoadException {
        List<Attraction> attractions = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                this.lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                // One try/catch per line: a corrupt record is reported and skipped
                try {
                    parseRecord(line.trim(), attractions);
                } catch (RuntimeException e) {
                    warn("skipped (" + e.getMessage() + ")");
                }
            }
        } catch (IOException e) {
            throw new ParkLoadException("Failed reading " + file.getPath() + ": " + e.getMessage(), e);
        }

        if (this.parkName == null) {
            throw new ParkLoadException("Backup file has no valid PARK header: " + file.getPath(), this.problems);
        }
        try {
            ThemePark park = ThemePark.restore(this.parkName, this.staffById.values(),
                    this.visitorsById.values(), this.toiletsById.values(), attractions);
            Display.log("SUCCESS", "Restored park '" + this.parkName + "' from " + file.getPath() + " ("
                    + attractions.size() + " attractions, " + this.problems.size() + " warnings).");
            return park;
        } catch (RuntimeException e) {
            throw new ParkLoadException("Snapshot consistency check failed: " + e.getMessage(), e);
        }
    }

    /** Dispatches one line to its parser; unknown tags are treated as corrupt records */
    private void parseRecord(String line, List<Attraction> attractions) {
        String[] p = line.split(",", -1);
        if (p[0].equals("PARK")) {
            checkFieldCount(p, 2);
            this.parkName = Display.requireSafeText(p[1], "Park name");
        } else if (p[0].equals("STAFF")) {
            Staff s = parseStaff(p);
            requireUniqueId(this.staffById.containsKey(s.getId()), "staff", s.getId());
            this.staffById.put(s.getId(), s);
        } else if (p[0].equals("VISITOR")) {
            Visitor v = parseVisitor(p);
            requireUniqueId(this.visitorsById.containsKey(v.getId()), "visitor", v.getId());
            this.visitorsById.put(v.getId(), v);
        } else if (p[0].equals("TOILET")) {
            Toilet t = parseToilet(p);
            requireUniqueId(this.toiletsById.containsKey(t.getFacilityId()), "toilet", t.getFacilityId());
            this.toiletsById.put(t.getFacilityId(), t);
        } else if (p[0].equals("RIDE")) {
            Ride ride = parseRide(p);
            requireUniqueId(!this.attractionIds.add(ride.getAttractionId()), "attraction", ride.getAttractionId());
            attractions.add(ride);
        } else if (p[0].equals("SHOW")) {
            Show show = parseShow(p);
            requireUniqueId(!this.attractionIds.add(show.getAttractionId()), "attraction", show.getAttractionId());
            attractions.add(show);
        } else {
            throw new IllegalArgumentException("Unknown record tag '" + p[0] + "'");
        }
    }

    /** Rejects a duplicate ID so the whole line is skipped like any other bad record */
    private static void requireUniqueId(boolean duplicate, String kind, String id) {
        if (duplicate) {
            throw new IllegalArgumentException("duplicate " + kind + " ID " + id);
        }
    }

    /** Builds a Staff object from its CSV fields */
    private Staff parseStaff(String[] p) {
        checkFieldCount(p, 10);
        return new Staff(p[1], p[2], toInt(p[3]), p[4], p[5], p[6], p[7], p[8], toBoolean(p[9]));
    }

    /** Builds a Visitor object from its CSV fields */
    private Visitor parseVisitor(String[] p) {
        checkFieldCount(p, 10);
        return new Visitor(p[1], p[2], toInt(p[3]), p[4], p[5], p[6], toInt(p[7]), p[8], p[9]);
    }

    /** Builds a Toilet object from its CSV fields and inspection state */
    private Toilet parseToilet(String[] p) {
        checkFieldCount(p, 7);
        Toilet t = new Toilet(p[1], p[2], toInt(p[3]), toBoolean(p[4]));
        t.restoreInspectionState(toBoolean(p[5]), p[6]);
        return t;
    }

    /** Builds a Ride from its CSV fields and restores its inspection state, queue and history */
    private Ride parseRide(String[] p) {
        checkFieldCount(p, 14);
        Ride ride = new Ride(p[1], p[2], p[3], toInt(p[4]), toInt(p[5]), p[6], toInt(p[7]));
        ride.restoreInspectionState(toBoolean(p[8]), p[9]);
        restoreCommon(ride, p, 10);
        return ride;
    }

    /** Builds a Show from its CSV fields and restores its queue and history */
    private Show parseShow(String[] p) {
        checkFieldCount(p, 13);
        Show show = new Show(p[1], p[2], p[3], toInt(p[4]), toInt(p[5]), p[6], p[7], toInt(p[8]));
        restoreCommon(show, p, 9);
        return show;
    }

    /** Restores operator, cycles, waiting line and history from the four trailing fields */
    private void restoreCommon(Attraction a, String[] p, int first) {
        Staff operator = null;
        String operatorId = p[first].trim();
        if (!operatorId.isEmpty()) {
            operator = this.staffById.get(operatorId);
            if (operator == null) {
                warn("operator ID '" + operatorId + "' not found; left unassigned");
            }
        }
        a.restoreSnapshot(operator, toInt(p[first + 1]),
                lookupVisitors(p[first + 2]), lookupVisitors(p[first + 3]));
    }

    /** Turns "2051;2052" into the Visitor objects already read; unknown ids are skipped */
    private List<Visitor> lookupVisitors(String ids) {
        List<Visitor> found = new ArrayList<>();
        for (String id : ids.split(";", -1)) {
            if (id.trim().isEmpty()) {
                continue;
            }
            Visitor v = this.visitorsById.get(id.trim());
            if (v == null) {
                warn("visitor ID '" + id.trim() + "' not found; entry skipped");
            } else {
                found.add(v);
            }
        }
        return found;
    }

    /** Records and prints a problem together with the line it came from */
    private void warn(String message) {
        String problem = "Line " + this.lineNumber + " " + message;
        this.problems.add(problem);
        Display.log("WARNING", problem);
    }

    /** Throws when a record does not have exactly the expected number of fields */
    private static void checkFieldCount(String[] p, int expected) {
        if (p.length != expected) {
            throw new IllegalArgumentException(p[0] + " expected " + expected + " fields but got " + p.length);
        }
    }

    /** Parses an integer field, rejecting non-numeric text */
    private static int toInt(String text) {
        return Integer.parseInt(text.trim());
    }

    /** Parses a boolean field, accepting only true or false */
    private static boolean toBoolean(String text) {
        if (text.trim().equals("true")) {
            return true;
        }
        if (text.trim().equals("false")) {
            return false;
        }
        throw new IllegalArgumentException("expected true or false but got '" + text + "'");
    }
}
