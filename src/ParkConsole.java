/*
 * File: ParkConsole.java
 * Interactive console driver: keyboard-validated CRUD submenus for Parts 1-8
 * plus the menu action that starts the timed auto-CRUD worker. Keeps
 * AssignmentTwo focused on the scripted demonstration of the eight parts.
 */
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Interactive console layer of the system. Every submenu changes the live
 * ThemePark through the model's public API, so the same validation and
 * logging rules apply as in the scripted demonstration.
 */
public final class ParkConsole {

    private static final Scanner SCANNER = new Scanner(System.in);

    /** Utility class: never instantiated */
    private ParkConsole() {
    }

    /** Closes the shared keyboard scanner when the program exits */
    public static void closeInput() {
        SCANNER.close();
    }

    // ---- Part 1: people CRUD and sorting ----

    /** Part 1 menu: view, add, find, update and delete staff and visitors */
    public static void handlePart1People(ThemePark park) {
        int op;
        do {
            Display.subHeader("PART 1 - PEOPLE CRUD & SORT");
            System.out.println("  1. View Staff & Visitors (with Visitor sorting options)");
            System.out.println("  2. Add Staff or Visitor");
            System.out.println("  3. Find Person by ID");
            System.out.println("  4. Update Staff or Visitor");
            System.out.println("  5. Delete Staff or Visitor");
            System.out.println("  0. Back");
            op = readInt("Select action (0-5): ", 0, 5);
            switch (op) {
                case 1:
                    viewPeople(park);
                    break;
                case 2:
                    if (readInt("  Add (1=Staff, 2=Visitor): ", 1, 2) == 1) {
                        park.registerStaff(readNewStaff());
                    } else {
                        park.registerVisitor(readNewVisitor());
                    }
                    break;
                case 3:
                    findPerson(park);
                    break;
                case 4:
                    updatePerson(park);
                    break;
                case 5:
                    if (readInt("  Delete (1=Staff, 2=Visitor): ", 1, 2) == 1) {
                        park.removeStaff(readId("  Enter Staff ID: "));
                    } else {
                        park.removeVisitor(readId("  Enter Visitor ID: "));
                    }
                    break;
                default:
                    break;
            }
        } while (op != 0);
    }

    /** Lists every staff member and visitor with all fields; visitors in the chosen order */
    private static void viewPeople(ThemePark park) {
        List<Staff> staff = park.getStaff();
        System.out.println("  -- Registered Staff (" + staff.size() + ") --");
        for (Staff s : staff) {
            System.out.println("    " + s.getLabel() + " | Age " + s.getAge() + " | " + s.getGender()
                    + " | " + s.getPhone() + " | " + s.getRole() + " | " + s.getDepartment()
                    + " | " + s.getShift() + " | Cert: " + s.isInspectionCertified());
        }
        int sortMode = readInt("  Visitor order (1=Registered, 2=By Age, 3=By Name & Ticket): ", 1, 3);
        List<Visitor> list = park.getVisitors();
        if (sortMode == 2) {
            list = park.getSortedVisitors(null);
        } else if (sortMode == 3) {
            list = park.getSortedVisitors(new VisitorComparator());
        }
        System.out.println("  -- Registered Visitors (" + list.size() + ") --");
        if (list.isEmpty()) {
            System.out.println("    (none)");
        }
        for (Visitor v : list) {
            System.out.println("    " + v.getLabel() + " | Age " + v.getAge() + " | " + v.getGender()
                    + " | " + v.getPhone() + " | " + v.getTicketType() + " | " + v.getHeightCm() + " cm"
                    + " | " + v.getEntryGate() + " | Emergency: " + v.getEmergencyContact());
        }
    }

    /** Finds a staff member or visitor by ID and prints the full record */
    private static void findPerson(ThemePark park) {
        String id = readId("  Enter Person ID: ");
        Staff staff = park.findStaffById(id);
        Visitor visitor = park.findVisitorById(id);
        if (staff != null) {
            System.out.print(staff);
        }
        if (visitor != null) {
            System.out.print(visitor);
        }
        if (staff == null && visitor == null) {
            Display.log("WARNING", "No staff or visitor found with ID " + id + ".");
        }
    }

    /** Updates personal, work or admission details of a staff member or visitor */
    private static void updatePerson(ThemePark park) {
        if (readInt("  Update (1=Staff, 2=Visitor): ", 1, 2) == 1) {
            Staff s = park.findStaffById(readId("  Staff ID: "));
            if (s == null) {
                Display.log("WARNING", "Staff not found.");
                return;
            }
            s.setName(readText("  New Name: "));
            s.setAge(readInt("  New Age (" + Staff.MIN_STAFF_AGE + "-" + Staff.MAX_STAFF_AGE + "): ",
                    Staff.MIN_STAFF_AGE, Staff.MAX_STAFF_AGE));
            s.setGender(readGender("  New Gender (Male / Female / Other): "));
            s.setRole(readText("  New Role: "));
            s.setDepartment(readText("  New Department: "));
            s.setShift(readText("  New Shift: "));
            s.setInspectionCertified(readInt("  New Inspection Certificate (1=Certified, 0=Not certified): ",
                    0, 1) == 1);
            s.setPhone(readPhone("  New Phone (8-15 digits): "));
            Display.log("SUCCESS", "Updated staff " + s.getLabel() + ".");
        } else {
            Visitor v = park.findVisitorById(readId("  Visitor ID: "));
            if (v == null) {
                Display.log("WARNING", "Visitor not found.");
                return;
            }
            v.setName(readText("  New Name: "));
            v.setAge(readInt("  New Age (" + Person.MIN_AGE + "-" + Person.MAX_AGE + "): ",
                    Person.MIN_AGE, Person.MAX_AGE));
            v.setGender(readGender("  New Gender (Male / Female / Other): "));
            v.setTicketType(readTicketType("  New Ticket Type (Standard / VIP / Child / Senior): "));
            v.setHeightCm(readInt("  New Height cm (" + Visitor.MIN_HEIGHT_CM + "-"
                    + Visitor.MAX_HEIGHT_CM + "): ", Visitor.MIN_HEIGHT_CM, Visitor.MAX_HEIGHT_CM));
            v.setEntryGate(readText("  New Entry Gate: "));
            v.setEmergencyContact(readText("  New Emergency Contact: "));
            Display.log("SUCCESS", "Updated visitor " + v.getLabel() + ".");
        }
    }

    // ---- Part 2: attractions, toilets and Inspectable ----

    /** Part 2 menu: view, add, update, delete and inspect attractions and toilets */
    public static void handlePart2Assets(ThemePark park) {
        int op;
        do {
            Display.subHeader("PART 2 - ATTRACTIONS, TOILETS & INSPECTABLE");
            System.out.println("  1. View all Attractions & Toilets");
            System.out.println("  2. Add Ride, Show, or Toilet");
            System.out.println("  3. Update Attraction/Toilet or Assign/Remove Operator");
            System.out.println("  4. Delete Attraction or Toilet");
            System.out.println("  5. Inspect Ride or Toilet (Inspectable)");
            System.out.println("  0. Back");
            op = readInt("Select action (0-5): ", 0, 5);
            switch (op) {
                case 1:
                    for (Attraction a : park.getAttractions()) {
                        System.out.print(a);
                        System.out.println(Display.LINE);
                    }
                    for (Toilet t : park.getToilets()) {
                        System.out.print(t);
                        System.out.println(Display.LINE);
                    }
                    break;
                case 2:
                    addAsset(park);
                    break;
                case 3:
                    updateAsset(park);
                    break;
                case 4:
                    if (readInt("  Delete (1=Attraction, 2=Toilet): ", 1, 2) == 1) {
                        park.removeAttraction(readText("  Attraction ID: "));
                    } else {
                        park.removeToilet(readText("  Toilet ID: "));
                    }
                    break;
                case 5:
                    inspectAsset(park);
                    break;
                default:
                    break;
            }
        } while (op != 0);
    }

    /** Adds a ride, show or toilet, reading every field from the keyboard */
    private static void addAsset(ThemePark park) {
        int kind = readInt("  Add (1=Ride, 2=Show, 3=Toilet): ", 1, 3);
        String id = readText("  ID (e.g. ATT-301 or FAC-T2): ");
        if (kind == 3) {
            String location = readText("  Location: ");
            int stalls = readInt("  Stalls (" + Toilet.MIN_STALLS + "-" + Toilet.MAX_STALLS + "): ",
                    Toilet.MIN_STALLS, Toilet.MAX_STALLS);
            boolean accessible = readInt("  Wheelchair Accessible (1=Yes, 0=No): ", 0, 1) == 1;
            park.registerToilet(new Toilet(id, location, stalls, accessible));
            return;
        }
        String name = readText("  Name: ");
        String zone = readText("  Zone: ");
        int capacity = readInt("  Capacity per cycle (" + Attraction.MIN_CAPACITY + "-"
                + Attraction.MAX_CAPACITY + "): ", Attraction.MIN_CAPACITY, Attraction.MAX_CAPACITY);
        int duration = readInt("  Duration in minutes (" + Attraction.MIN_DURATION_MINUTES + "-"
                + Attraction.MAX_DURATION_MINUTES + "): ",
                Attraction.MIN_DURATION_MINUTES, Attraction.MAX_DURATION_MINUTES);
        if (kind == 1) {
            String category = readText("  Ride Category: ");
            int minHeight = readInt("  Min Height cm (" + Ride.MIN_RIDE_HEIGHT_CM + "-"
                    + Ride.MAX_RIDE_HEIGHT_CM + "): ", Ride.MIN_RIDE_HEIGHT_CM, Ride.MAX_RIDE_HEIGHT_CM);
            park.registerAttraction(new Ride(id, name, zone, capacity, duration, category, minHeight));
        } else {
            String stage = readText("  Stage Name: ");
            String category = readText("  Show Category: ");
            int performers = readInt("  Performer Count (" + Show.MIN_PERFORMERS + "-"
                    + Show.MAX_PERFORMERS + "): ", Show.MIN_PERFORMERS, Show.MAX_PERFORMERS);
            park.registerAttraction(new Show(id, name, zone, capacity, duration, stage, category, performers));
        }
    }

    /** Updates an attraction or toilet, or assigns and removes its operator */
    private static void updateAsset(ThemePark park) {
        if (readInt("  Update (1=Attraction, 2=Toilet): ", 1, 2) == 2) {
            Toilet t = park.findToiletById(readText("  Toilet ID: "));
            if (t == null) {
                Display.log("WARNING", "Toilet not found.");
                return;
            }
            t.setLocation(readText("  New Location: "));
            t.setStallCount(readInt("  New Stall Count (" + Toilet.MIN_STALLS + "-"
                    + Toilet.MAX_STALLS + "): ", Toilet.MIN_STALLS, Toilet.MAX_STALLS));
            t.setWheelchairAccessible(readInt("  New Wheelchair Accessible (1=Yes, 0=No): ", 0, 1) == 1);
            Display.log("SUCCESS", "Updated " + t.getInspectableLabel() + ".");
            return;
        }
        Attraction a = pickAttraction(park);
        if (a == null) {
            return;
        }
        int action = readInt("  Action (1=Edit Name/Zone/Capacity, 2=Assign Operator, 3=Remove Operator): ", 1, 3);
        if (action == 1) {
            a.setName(readText("  New Name: "));
            a.setZone(readText("  New Zone: "));
            a.setMaxCapacity(readInt("  New Capacity (" + Attraction.MIN_CAPACITY + "-"
                    + Attraction.MAX_CAPACITY + "): ", Attraction.MIN_CAPACITY, Attraction.MAX_CAPACITY));
            a.setDurationMinutes(readInt("  New Duration in minutes (" + Attraction.MIN_DURATION_MINUTES + "-"
                    + Attraction.MAX_DURATION_MINUTES + "): ",
                    Attraction.MIN_DURATION_MINUTES, Attraction.MAX_DURATION_MINUTES));
            // Subclass-specific settings need the concrete type, fetched through the typed lookups
            Ride ride = park.findRideById(a.getAttractionId());
            Show show = park.findShowById(a.getAttractionId());
            if (ride != null) {
                ride.setRideCategory(readText("  New Ride Category: "));
                ride.setMinHeightCm(readInt("  New Min Height cm (" + Ride.MIN_RIDE_HEIGHT_CM + "-"
                        + Ride.MAX_RIDE_HEIGHT_CM + "): ", Ride.MIN_RIDE_HEIGHT_CM, Ride.MAX_RIDE_HEIGHT_CM));
            } else if (show != null) {
                show.setStageName(readText("  New Stage Name: "));
                show.setShowCategory(readText("  New Show Category: "));
                show.setPerformerCount(readInt("  New Performer Count (" + Show.MIN_PERFORMERS + "-"
                        + Show.MAX_PERFORMERS + "): ", Show.MIN_PERFORMERS, Show.MAX_PERFORMERS));
            }
            Display.log("SUCCESS", "Updated attraction " + a.getAttractionId() + ".");
        } else if (action == 2) {
            Staff s = park.findStaffById(readId("  Staff ID to assign: "));
            if (s == null) {
                Display.log("WARNING", "Staff ID not found.");
            } else {
                a.assignOperator(s);
            }
        } else {
            a.removeOperator();
        }
    }

    /** Runs an inspection of a ride or toilet by a certified staff member */
    private static void inspectAsset(ThemePark park) {
        Staff inspector = park.findStaffById(readId("  Inspector Staff ID: "));
        if (inspector == null) {
            Display.log("WARNING", "Staff not found.");
            return;
        }
        Inspectable target;
        if (readInt("  Target (1=Ride, 2=Toilet): ", 1, 2) == 1) {
            Attraction a = pickAttraction(park);
            if (a == null) {
                return;
            }
            target = a.asInspectable();     // polymorphic: Ride returns itself, Show returns null
            if (target == null) {
                Display.log("WARNING", a.getAttractionType() + "s do not implement Inspectable.");
                return;
            }
        } else {
            target = park.findToiletById(readText("  Toilet ID: "));
        }
        if (target == null) {
            Display.log("WARNING", "Inspectable target not found.");
            return;
        }
        String notes = readText("  Inspection notes: ");
        boolean passed = readInt("  Passed? (1=Yes, 0=No): ", 0, 1) == 1;
        inspector.performInspection(target, notes, passed);
    }

    // ---- Part 3: waiting line ----

    /** Part 3 menu: view, enqueue, serve and remove visitors in the waiting line */
    public static void handlePart3Queue(ThemePark park) {
        Attraction attraction = pickAttraction(park);
        if (attraction == null) {
            return;
        }
        int op;
        do {
            Display.subHeader("PART 3 - WAITING LINE (" + attraction.getName() + ")");
            System.out.println("  1. View Waiting Line (FIFO)");
            System.out.println("  2. Enqueue Visitor");
            System.out.println("  3. Serve / Remove Next Visitor (Front)");
            System.out.println("  4. Remove Visitor by ID (Iterator.remove)");
            System.out.println("  0. Back");
            op = readInt("Select action (0-4): ", 0, 4);
            switch (op) {
                case 1:
                    attraction.printQueue();
                    break;
                case 2:
                    attraction.addVisitorToQueue(pickOrCreateVisitor(park));
                    break;
                case 3:
                    attraction.removeVisitorFromQueue();
                    break;
                case 4:
                    attraction.removeVisitorFromQueueById(readId("  Enter Visitor ID to remove: "));
                    break;
                default:
                    break;
            }
        } while (op != 0);
    }

    // ---- Part 4: visit history ----

    /** Part 4 menu: view, record, check and remove visit history entries */
    public static void handlePart4History(ThemePark park) {
        Attraction attraction = pickAttraction(park);
        if (attraction == null) {
            return;
        }
        int op;
        do {
            Display.subHeader("PART 4 - VISIT HISTORY (" + attraction.getName() + ")");
            System.out.println("  1. View History (choose sort order)");
            System.out.println("  2. Record Visitor in History");
            System.out.println("  3. Check Visitor Membership & Count");
            System.out.println("  4. Remove One History Record by Visitor ID");
            System.out.println("  0. Back");
            op = readInt("Select action (0-4): ", 0, 4);
            switch (op) {
                case 1:
                    int order = readInt("  Order (1=Service Order, 2=By Age, 3=By Name & Ticket): ", 1, 3);
                    if (order == 1) {
                        attraction.printHistory();
                    } else if (order == 2) {
                        attraction.printHistorySortedByAge();
                    } else {
                        attraction.printHistorySorted(new VisitorComparator(), "Sorted by Name & Ticket Type");
                    }
                    break;
                case 2:
                    attraction.addVisitorToHistory(pickOrCreateVisitor(park));
                    break;
                case 3:
                    String checkId = readId("  Enter Visitor ID to check: ");
                    Visitor target = park.findVisitorById(checkId);
                    attraction.checkVisitorFromHistory(
                            target != null ? target : new Visitor(checkId, "Check", 20));
                    attraction.numberOfVisitors();
                    break;
                case 4:
                    attraction.removeVisitorFromHistoryById(readId("  Enter Visitor ID to remove: "));
                    break;
                default:
                    break;
            }
        } while (op != 0);
    }

    // ---- Part 5: operating cycles ----

    /** Part 5 menu: operate an attraction end-to-end with pre-flight checks */
    public static void handlePart5Operate(ThemePark park) {
        Attraction attraction = pickAttraction(park);
        if (attraction == null) {
            return;
        }
        int cycles = readInt("  Number of cycles to run (1-10): ", 1, 10);
        Display.log("INFO", "Cycles before: " + attraction.getNumOfCycles());
        for (int i = 0; i < cycles; i++) {
            attraction.runOneCycle();
        }
        Display.log("INFO", "Cycles after: " + attraction.getNumOfCycles());
        attraction.printQueue();
        attraction.printHistory();
    }

    // ---- Part 6: park overview ----

    /** Part 6 menu: park-wide totals, lookups and set-based reports */
    public static void handlePart6Overview(ThemePark park) {
        Display.subHeader("PART 6 - PARK OVERVIEW & ANALYTICS");
        System.out.println("  1. Lookup Attraction directly by ID (HashMap)");
        System.out.println("  2. Report Seat Counts & Distinct Park Visitors (HashSet)");
        int op = readInt("Select action (1-2): ", 1, 2);
        if (op == 1) {
            Attraction found = park.findAttractionById(readText("  Enter Attraction ID: "));
            if (found != null) {
                System.out.print(found);
            }
        } else {
            park.reportAttractionSeatCounts();
            park.reportDistinctVisitorCount();
        }
    }

    // ---- Part 7: backup and restore ----

    /** Returns the park to continue with: the loaded one, or the current one if loading failed */
    public static ThemePark handlePart7Backup(ThemePark park) {
        Display.subHeader("PART 7 - BACKUP & RESTORE");
        System.out.println("  1. Save current park to file");
        System.out.println("  2. Load park from file");
        int op = readInt("Select action (1-2): ", 1, 2);
        File file = new File(readText("  Enter file name (e.g. park_backup.txt): "));
        try {
            if (op == 1) {
                ParkIO.save(park, file);
            } else {
                return ParkIO.load(file);
            }
        } catch (IOException e) {
            Display.log("ERROR", "Could not write file: " + e.getMessage());
        } catch (ParkLoadException e) {
            Display.log("ERROR", "Load failed: " + e.getMessage() + " Keeping current park.");
        }
        return park;
    }

    // ---- Part 8: concurrency and timed auto-CRUD ----

    /** Part 8 menu: concurrent attraction runs and timed CRUD workers */
    public static void handlePart8Concurrency(ThemePark park) {
        Display.subHeader("PART 8 - CONCURRENT & TIMED AUTO-CRUD");
        System.out.println("  1. Run all park attractions concurrently (ExecutorService)");
        System.out.println("  2. Run Timed Auto-CRUD Worker (Create/Update/Read/Delete on schedule)");
        int op = readInt("Select mode (1-2): ", 1, 2);
        if (op == 1) {
            runConcurrently(park);
        } else {
            runTimedCrud(park);
        }
    }

    /** Runs every attraction concurrently on a thread pool and waits for all of them */
    private static void runConcurrently(ThemePark park) {
        if (park.getAttractions().isEmpty()) {
            Display.log("WARNING", "No attractions in park.");
            return;
        }
        int cycles = readInt("  Cycles per attraction (1-5): ", 1, 5);
        park.resetParkTally();
        ExecutorService pool = Executors.newFixedThreadPool(park.getAttractions().size());
        for (Attraction a : park.getAttractions()) {
            pool.execute(new AttractionRunner(a, park, cycles, 80));
        }
        AttractionRunner.awaitPool(pool);
        park.reportAttractionSeatCounts();
        Display.log("SUCCESS", "Concurrent park-wide tally: " + park.getTotalVisitorsServed());
    }

    /** Starts a background worker that creates, updates, reads and deletes visitors on a timer */
    private static void runTimedCrud(ThemePark park) {
        int rounds = readInt("  Number of timed rounds (1-5): ", 1, 5);
        int intervalMs = readInt("  Interval per round in ms (100-2000): ", 100, 2000);
        Thread worker = new Thread(new TimedCrudWorker(park, rounds, intervalMs), "Timed-CRUD");
        worker.start();
        try {
            worker.join();
        } catch (InterruptedException e) {
            Display.log("WARNING", "Timed CRUD interrupted; stopping early.");
        }
    }

    // ---- Keyboard entry helpers ----

    /** Reads all nine fields of a new staff member from the keyboard */
    private static Staff readNewStaff() {
        String id = readId("  Staff ID (digits only): ");
        String name = readText("  Name: ");
        int age = readInt("  Age (" + Staff.MIN_STAFF_AGE + "-" + Staff.MAX_STAFF_AGE + "): ",
                Staff.MIN_STAFF_AGE, Staff.MAX_STAFF_AGE);
        String gender = readGender("  Gender (Male / Female / Other): ");
        String phone = readPhone("  Phone (8-15 digits): ");
        String role = readText("  Role: ");
        String department = readText("  Department: ");
        String shift = readText("  Shift: ");
        boolean certified = readInt("  Inspection certified? (1=Yes, 0=No): ", 0, 1) == 1;
        return new Staff(id, name, age, gender, phone, role, department, shift, certified);
    }

    /** Reads all nine fields of a new visitor from the keyboard */
    private static Visitor readNewVisitor() {
        String id = readId("  Visitor ID (digits only): ");
        String name = readText("  Name: ");
        int age = readInt("  Age (" + Person.MIN_AGE + "-" + Person.MAX_AGE + "): ",
                Person.MIN_AGE, Person.MAX_AGE);
        String gender = readGender("  Gender (Male / Female / Other): ");
        String phone = readPhone("  Phone (8-15 digits): ");
        String ticket = readTicketType("  Ticket Type (Standard / VIP / Child / Senior): ");
        int height = readInt("  Height cm (" + Visitor.MIN_HEIGHT_CM + "-" + Visitor.MAX_HEIGHT_CM + "): ",
                Visitor.MIN_HEIGHT_CM, Visitor.MAX_HEIGHT_CM);
        String gate = readText("  Entry Gate: ");
        String contact = readText("  Emergency Contact: ");
        return new Visitor(id, name, age, gender, phone, ticket, height, gate, contact);
    }

    /** Returns the registered visitor with the typed ID, or registers a new one */
    private static Visitor pickOrCreateVisitor(ThemePark park) {
        String id = readId("  Visitor ID (digits only): ");
        Visitor existing = park.findVisitorById(id);
        if (existing != null) {
            Display.log("INFO", "Using registered visitor " + existing.getLabel() + ".");
            return existing;
        }
        String name = readText("  New visitor name: ");
        int age = readInt("  Age (" + Person.MIN_AGE + "-" + Person.MAX_AGE + "): ",
                Person.MIN_AGE, Person.MAX_AGE);
        String ticket = readTicketType("  Ticket Type (Standard / VIP / Child / Senior): ");
        Visitor created = new Visitor(id, name, age, ticket);
        park.registerVisitor(created);
        return created;
    }

    /** Lists every attraction and returns the one chosen by ID; null when none exist */
    private static Attraction pickAttraction(ThemePark park) {
        if (park.getAttractions().isEmpty()) {
            Display.log("WARNING", "No attractions in park.");
            return null;
        }
        System.out.println("  Attractions:");
        for (Attraction a : park.getAttractions()) {
            System.out.println("    - " + a.getAttractionId() + ": " + a.getName()
                    + " (" + a.getAttractionType() + ", Op: " + a.getOperatorLabel() + ")");
        }
        return park.findAttractionById(readText("  Enter Attraction ID: "));
    }

    /** Reads a whole number within [min, max]; re-prompts after invalid or out-of-range input */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (SCANNER.hasNextInt()) {
                int value = SCANNER.nextInt();
                SCANNER.nextLine();
                if (value >= min && value <= max) {
                    return value;
                }
                Display.log("WARNING", "Number must be between " + min + " and " + max + ".");
            } else {
                Display.log("WARNING", "'" + readLineOrExit().trim() + "' is not a whole number.");
            }
        }
    }

    /** Reads non-empty text that is safe for the comma-separated backup format */
    public static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLineOrExit().trim();
            if (input.isEmpty() || input.contains(",") || input.contains(";")) {
                Display.log("WARNING", "Enter text without ',' or ';'.");
            } else {
                return input;
            }
        }
    }

    /** Reads a numeric ID, re-prompting until it is valid */
    private static String readId(String prompt) {
        return readChecked(prompt, false);
    }

    /** Reads a ticket type, re-prompting until it is valid */
    private static String readTicketType(String prompt) {
        return readChecked(prompt, true);
    }

    /** Re-prompts until the text is a valid 8-15 digit phone number */
    private static String readPhone(String prompt) {
        while (true) {
            try {
                return Display.requirePhone(readText(prompt), "Phone");
            } catch (IllegalArgumentException e) {
                Display.log("WARNING", e.getMessage());
            }
        }
    }

    /** Re-prompts until the text is one of the accepted gender labels */
    private static String readGender(String prompt) {
        while (true) {
            try {
                return Person.requireGender(readText(prompt));
            } catch (IllegalArgumentException e) {
                Display.log("WARNING", e.getMessage());
            }
        }
    }

    /** Re-prompts until the text passes the ID or ticket-type validation rules */
    private static String readChecked(String prompt, boolean ticketType) {
        while (true) {
            String input = readText(prompt);
            try {
                return ticketType ? Visitor.requireTicketType(input) : Display.requireNumericId(input, "ID");
            } catch (IllegalArgumentException e) {
                Display.log("WARNING", e.getMessage());
            }
        }
    }

    /** Reads one keyboard line; ends the program cleanly if the input stream is closed */
    private static String readLineOrExit() {
        if (!SCANNER.hasNextLine()) {
            Display.log("WARNING", "Input stream closed. Exiting.");
            System.exit(0);
        }
        return SCANNER.nextLine();
    }
}
