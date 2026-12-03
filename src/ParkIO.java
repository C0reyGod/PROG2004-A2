/*
 * File: ParkIO.java
 * Dedicated persistence layer saving and restoring a ThemePark using a single
 * dependency-ordered tagged text file. Keeps java.io completely out of model classes.
 */
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Handles saving and loading ThemePark state to and from a tagged text file.
 *
 * File format (dependency order, assuming fields contain no ',' or ';'):
 *   PARK,parkName
 *   STAFF,id,name,age,gender,phone,role,department,shift,certified
 *   VISITOR,id,name,age,gender,phone,ticketType,heightCm,entryGate,emergencyContact
 *   RIDE,attractionId,name,zone,maxCap,duration,category,minHeight,opId,cycles,closed,outcome,waitIds,histIds
 *   SHOW,attractionId,name,zone,maxCap,duration,stage,category,performers,opId,cycles,waitIds,histIds
 */
public final class ParkIO {

    private static final String TAG_PARK = "PARK";
    private static final String TAG_STAFF = "STAFF";
    private static final String TAG_VISITOR = "VISITOR";
    private static final String TAG_RIDE = "RIDE";
    private static final String TAG_SHOW = "SHOW";

    private ParkIO() {
    }

    /**
     * Saves the entire park snapshot into a single tagged text file using
     * try-with-resources for guaranteed resource cleanup.
     *
     * @param park theme park to save
     * @param file destination file
     * @throws IOException if writing to disk fails
     */
    public static void save(ThemePark park, File file) throws IOException {
        Objects.requireNonNull(park, "ThemePark must not be null.");
        Objects.requireNonNull(file, "Destination file must not be null.");

        // Deduplicate shared Staff and Visitor entities by ID before writing
        Map<String, Staff> staffById = new LinkedHashMap<>();
        Map<String, Visitor> visitorsById = new LinkedHashMap<>();
        for (Attraction attraction : park.getAttractions().values()) {
            Staff operator = attraction.getOperator();
            if (operator != null) {
                staffById.put(operator.getId(), operator);
            }
            for (Visitor v : attraction.getWaitingLineSnapshot()) {
                visitorsById.put(v.getId(), v);
            }
            for (Visitor v : attraction.getVisitHistorySnapshot()) {
                visitorsById.put(v.getId(), v);
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(TAG_PARK + "," + park.getParkName());
            writer.newLine();

            for (Staff staff : staffById.values()) {
                writer.write(formatStaffLine(staff));
                writer.newLine();
            }
            for (Visitor visitor : visitorsById.values()) {
                writer.write(formatVisitorLine(visitor));
                writer.newLine();
            }
            for (Attraction attraction : park.getAttractions().values()) {
                if (attraction instanceof Ride) {
                    writer.write(formatRideLine((Ride) attraction));
                    writer.newLine();
                } else if (attraction instanceof Show) {
                    writer.write(formatShowLine((Show) attraction));
                    writer.newLine();
                }
            }
        }

        System.out.println("[SUCCESS] Saved park '" + park.getParkName() + "' to "
                + file.getPath() + " (" + staffById.size() + " staff, "
                + visitorsById.size() + " unique visitor(s), "
                + park.getAttractions().size() + " attraction(s)).");
    }

    /**
     * Restores a ThemePark from a backup file. Missing or unreadable files throw
     * ParkLoadException immediately; individual malformed lines are logged as
     * warnings and skipped so one bad line does not wipe out valid park data.
     *
     * @param file backup file to read
     * @return restored ThemePark
     * @throws ParkLoadException if the file cannot be read or holds no valid park header
     */
    public static ThemePark load(File file) throws ParkLoadException {
        Objects.requireNonNull(file, "Backup file must not be null.");
        if (!file.exists()) {
            throw new ParkLoadException("Backup file does not exist: " + file.getPath());
        }
        if (!file.isFile() || !file.canRead()) {
            throw new ParkLoadException("Backup file cannot be read: " + file.getPath());
        }

        String parkName = null;
        Map<String, Staff> staffById = new LinkedHashMap<>();
        Map<String, Visitor> visitorsById = new LinkedHashMap<>();
        List<Attraction> loadedAttractions = new ArrayList<>();
        List<String> problems = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                // Keep per-line try/catch so a single corrupt line is reported and skipped
                try {
                    String[] parts = trimmed.split(",", -1);
                    String tag = parts[0].trim();
                    switch (tag) {
                        case TAG_PARK:
                            parkName = parseParkName(parts);
                            break;
                        case TAG_STAFF:
                            Staff staff = parseStaff(parts);
                            staffById.put(staff.getId(), staff);
                            break;
                        case TAG_VISITOR:
                            Visitor visitor = parseVisitor(parts);
                            visitorsById.put(visitor.getId(), visitor);
                            break;
                        case TAG_RIDE:
                            loadedAttractions.add(
                                    parseRide(parts, staffById, visitorsById, lineNumber, problems));
                            break;
                        case TAG_SHOW:
                            loadedAttractions.add(
                                    parseShow(parts, staffById, visitorsById, lineNumber, problems));
                            break;
                        default:
                            throw new IllegalArgumentException("Unknown record tag '" + tag + "'");
                    }
                } catch (RuntimeException e) {
                    String problem = "Line " + lineNumber + " skipped (" + e.getMessage() + ")";
                    problems.add(problem);
                    System.out.println("[WARNING] " + problem);
                }
            }
        } catch (IOException e) {
            throw new ParkLoadException("Failed reading backup file " + file.getPath()
                    + ": " + e.getMessage(), e);
        }

        if (parkName == null) {
            throw new ParkLoadException("Backup file is missing a valid PARK header: "
                    + file.getPath(), problems);
        }

        try {
            ThemePark restored = ThemePark.restore(parkName, loadedAttractions);
            System.out.println("[SUCCESS] Restored park '" + restored.getParkName() + "' from "
                    + file.getPath() + " (" + restored.getAttractions().size()
                    + " attraction(s), " + problems.size() + " warning(s)).");
            return restored;
        } catch (RuntimeException e) {
            throw new ParkLoadException("Snapshot consistency check failed: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------
    // Formatting Helpers
    // ------------------------------------------------------------------

    private static String formatStaffLine(Staff s) {
        return String.join(",",
                TAG_STAFF, s.getId(), s.getName(), String.valueOf(s.getAge()),
                s.getGender(), s.getPhone(), s.getRole(), s.getDepartment(),
                s.getShift(), String.valueOf(s.isInspectionCertified()));
    }

    private static String formatVisitorLine(Visitor v) {
        return String.join(",",
                TAG_VISITOR, v.getId(), v.getName(), String.valueOf(v.getAge()),
                v.getGender(), v.getPhone(), v.getTicketType(),
                String.valueOf(v.getHeightCm()), v.getEntryGate(), v.getEmergencyContact());
    }

    private static String formatRideLine(Ride r) {
        String opId = (r.getOperator() == null) ? "" : r.getOperator().getId();
        return String.join(",",
                TAG_RIDE, r.getAttractionId(), r.getName(), r.getZone(),
                String.valueOf(r.getMaxCapacity()), String.valueOf(r.getDurationMinutes()),
                r.getRideCategory(), String.valueOf(r.getMinHeightCm()),
                opId, String.valueOf(r.getNumOfCycles()),
                String.valueOf(r.isClosedForInspection()), r.getLastInspectionOutcome(),
                joinVisitorIds(r.getWaitingLineSnapshot()),
                joinVisitorIds(r.getVisitHistorySnapshot()));
    }

    private static String formatShowLine(Show s) {
        String opId = (s.getOperator() == null) ? "" : s.getOperator().getId();
        return String.join(",",
                TAG_SHOW, s.getAttractionId(), s.getName(), s.getZone(),
                String.valueOf(s.getMaxCapacity()), String.valueOf(s.getDurationMinutes()),
                s.getStageName(), s.getShowCategory(), String.valueOf(s.getPerformerCount()),
                opId, String.valueOf(s.getNumOfCycles()),
                joinVisitorIds(s.getWaitingLineSnapshot()),
                joinVisitorIds(s.getVisitHistorySnapshot()));
    }

    private static String joinVisitorIds(List<Visitor> visitors) {
        String result = "";
        for (int i = 0; i < visitors.size(); i++) {
            if (i > 0) {
                result = result + ";";
            }
            result = result + visitors.get(i).getId();
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Parsing Helpers
    // ------------------------------------------------------------------

    private static String parseParkName(String[] parts) {
        requireFieldCount(parts, 2, TAG_PARK);
        return Display.requireSafeText(parts[1], "Park name");
    }

    private static Staff parseStaff(String[] parts) {
        requireFieldCount(parts, 10, TAG_STAFF);
        return new Staff(
                parts[1], parts[2], Integer.parseInt(parts[3].trim()),
                parts[4], parts[5], parts[6], parts[7], parts[8],
                parseStrictBoolean(parts[9], "certified"));
    }

    private static Visitor parseVisitor(String[] parts) {
        requireFieldCount(parts, 10, TAG_VISITOR);
        return new Visitor(
                parts[1], parts[2], Integer.parseInt(parts[3].trim()),
                parts[4], parts[5], parts[6],
                Integer.parseInt(parts[7].trim()), parts[8], parts[9]);
    }

    private static Ride parseRide(String[] parts, Map<String, Staff> staffById,
                                  Map<String, Visitor> visitorsById,
                                  int lineNumber, List<String> problems) {
        requireFieldCount(parts, 14, TAG_RIDE);
        Ride ride = new Ride(
                parts[1], parts[2], parts[3],
                Integer.parseInt(parts[4].trim()),
                Integer.parseInt(parts[5].trim()),
                parts[6],
                Integer.parseInt(parts[7].trim()));

        Staff operator = resolveOperator(parts[8], staffById, lineNumber, problems);
        int cycles = Integer.parseInt(parts[9].trim());
        boolean closed = parseStrictBoolean(parts[10], "closedForInspection");
        String outcome = parts[11];

        List<Visitor> waiting = resolveVisitors(parts[12], visitorsById, lineNumber, problems);
        List<Visitor> history = resolveVisitors(parts[13], visitorsById, lineNumber, problems);

        ride.restoreSnapshot(operator, cycles, waiting, history);
        ride.restoreInspectionState(closed, outcome);
        return ride;
    }

    private static Show parseShow(String[] parts, Map<String, Staff> staffById,
                                  Map<String, Visitor> visitorsById,
                                  int lineNumber, List<String> problems) {
        requireFieldCount(parts, 13, TAG_SHOW);
        Show show = new Show(
                parts[1], parts[2], parts[3],
                Integer.parseInt(parts[4].trim()),
                Integer.parseInt(parts[5].trim()),
                parts[6], parts[7],
                Integer.parseInt(parts[8].trim()));

        Staff operator = resolveOperator(parts[9], staffById, lineNumber, problems);
        int cycles = Integer.parseInt(parts[10].trim());
        List<Visitor> waiting = resolveVisitors(parts[11], visitorsById, lineNumber, problems);
        List<Visitor> history = resolveVisitors(parts[12], visitorsById, lineNumber, problems);

        show.restoreSnapshot(operator, cycles, waiting, history);
        return show;
    }

    private static Staff resolveOperator(String rawId, Map<String, Staff> staffById,
                                         int lineNumber, List<String> problems) {
        String id = rawId.trim();
        if (id.isEmpty()) {
            return null;
        }
        Staff found = staffById.get(id);
        if (found == null) {
            String msg = "Line " + lineNumber + ": operator ID '" + id
                    + "' missing; leaving operator unassigned.";
            problems.add(msg);
            System.out.println("[WARNING] " + msg);
        }
        return found;
    }

    private static List<Visitor> resolveVisitors(String rawIds, Map<String, Visitor> visitorsById,
                                                 int lineNumber, List<String> problems) {
        List<Visitor> list = new ArrayList<>();
        String cleaned = rawIds.trim();
        if (cleaned.isEmpty()) {
            return list;
        }
        String[] ids = cleaned.split(";", -1);
        for (String rawId : ids) {
            String id = rawId.trim();
            if (id.isEmpty()) {
                continue;
            }
            Visitor found = visitorsById.get(id);
            if (found == null) {
                String msg = "Line " + lineNumber + ": visitor ID '" + id
                        + "' not found in snapshot; entry skipped.";
                problems.add(msg);
                System.out.println("[WARNING] " + msg);
            } else {
                list.add(found);
            }
        }
        return list;
    }

    private static void requireFieldCount(String[] parts, int expected, String tag) {
        if (parts.length != expected) {
            throw new IllegalArgumentException(
                    tag + " expected " + expected + " fields but got " + parts.length);
        }
    }

    private static boolean parseStrictBoolean(String raw, String fieldName) {
        String cleaned = Display.requireText(raw, fieldName);
        if ("true".equalsIgnoreCase(cleaned)) {
            return true;
        }
        if ("false".equalsIgnoreCase(cleaned)) {
            return false;
        }
        throw new IllegalArgumentException(fieldName + " must be true or false: " + raw);
    }
}
