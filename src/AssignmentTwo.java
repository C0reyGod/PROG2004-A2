/*
 * File: AssignmentTwo.java
 * Entry point of the Theme Park Attraction and Visitor Management System.
 * The main method demonstrates Parts 1-8 through test1-test8, run directly
 * with the "--all" argument or one at a time from the test submenu; the
 * remaining menu options open the interactive ParkConsole submenus.
 */
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Demonstrates the eight parts of the assignment. Running with "--all" executes
 * test1-test8 in order without any keyboard input, as the brief requires.
 */
public class AssignmentTwo {

    private static final String BACKUP_FILE = "park_backup.txt";
    private static final String CORRUPT_FILE = "park_corrupt.txt";
    private static final String HEADERLESS_FILE = "park_no_header.txt";

    private static final String[] MAIN_MENU = {
        "  1. Part 1 - People Management (Staff & Visitor CRUD + Age/Name Sort)",
        "  2. Part 2 - Attractions & Toilets (CRUD + Operator + Inspectable)",
        "  3. Part 3 - Waiting Line (FIFO Queue View / Enqueue / Serve / Remove)",
        "  4. Part 4 - Visit History (Record / Check / Remove / Sort Orders)",
        "  5. Part 5 - Operate Attraction Cycles (Ride & Show Execution)",
        "  6. Part 6 - Park Overview (ID Lookup, Seat Counts & Distinct Set)",
        "  7. Part 7 - Backup & Restore (Save / Load Park File)",
        "  8. Part 8 - Concurrency & Timed Auto-CRUD (Thread Pool / Timed Task)",
        "  9. Test Submenu (test1 - test8)",
        "  0. Exit"
    };

    /** Program entry point: --all runs the eight test parts in order, no argument opens the interactive menu */
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--all")) {
            // Part 1 - Modelling the park's people
            test1();
            // Part 2 - Attractions, facilities and the Inspectable contract
            test2();
            // Part 3 - The waiting line (FIFO queue)
            test3();
            // Part 4 - The visit history
            test4();
            // Part 5 - Operating an attraction
            test5();
            // Part 6 - Managing the park
            test6();
            // Part 7 - Backing up and restoring the park
            test7();
            // Part 8 - Running the park concurrently
            test8();
            return;
        }

        ThemePark park = createStarterPark();
        int choice;
        do {
            Display.header("THEME PARK SYSTEM - " + park.getParkName()
                    + " (" + park.getAttractions().size() + " attractions)");
            for (String item : MAIN_MENU) {
                System.out.println(item);
            }
            System.out.println(Display.DOUBLE_LINE);
            choice = ParkConsole.readInt("Choose an option (0-9): ", 0, 9);
            System.out.println();

            switch (choice) {
                case 1:
                    ParkConsole.handlePart1People(park);
                    break;
                case 2:
                    ParkConsole.handlePart2Assets(park);
                    break;
                case 3:
                    ParkConsole.handlePart3Queue(park);
                    break;
                case 4:
                    ParkConsole.handlePart4History(park);
                    break;
                case 5:
                    ParkConsole.handlePart5Operate(park);
                    break;
                case 6:
                    ParkConsole.handlePart6Overview(park);
                    break;
                case 7:
                    park = ParkConsole.handlePart7Backup(park);
                    break;
                case 8:
                    ParkConsole.handlePart8Concurrency(park);
                    break;
                case 9:
                    runTestSubmenu();
                    break;
                default:
                    break;
            }
        } while (choice != 0);

        System.out.println("Thank you for using the Theme Park Management System. Goodbye!");
        ParkConsole.closeInput();
    }

    /** Submenu dedicated to running test1 - test8 individually */
    private static void runTestSubmenu() {
        int sub;
        do {
            Display.header("TEST SUBMENU (test1 - test8)");
            for (int i = 1; i <= 8; i++) {
                System.out.println("  " + i + ". Run test" + i + " (Part " + i + ")");
            }
            System.out.println("  0. Return to main menu");
            System.out.println(Display.LINE);
            sub = ParkConsole.readInt("Select test (0-8): ", 0, 8);
            System.out.println();

            switch (sub) {
                case 1:
                    test1();
                    break;
                case 2:
                    test2();
                    break;
                case 3:
                    test3();
                    break;
                case 4:
                    test4();
                    break;
                case 5:
                    test5();
                    break;
                case 6:
                    test6();
                    break;
                case 7:
                    test7();
                    break;
                case 8:
                    test8();
                    break;
                default:
                    break;
            }
        } while (sub != 0);
    }

    // ---- Part 1: modelling the park's people ----

    /** Demonstrates Staff and Visitor modelling, validation, equality and age ordering */
    public static void test1() {
        Display.header("PART 1 - MODELLING THE PARK'S PEOPLE");
        Staff s1 = new Staff("1001", "Alice Morgan", 32, "Female", "0411223344",
                "Senior Ride Operator", "Thrill Zone", "Morning", true);
        Staff s2 = new Staff("1002", "Ben Cooper", 24, "Stage Host");
        Visitor v1 = new Visitor("2001", "Liam Chen", 29, "Male", "0422334455",
                "VIP", 178, "North Gate", "0499887766");
        Visitor v2 = new Visitor("2002", "Mia Patel", 12, "Child");
        Visitor v3 = new Visitor("2003", "Noah Brooks", 64, "Senior");
        Visitor v4 = new Visitor("2004", "Chloe Davis", 21);

        Person[] people = {s1, s2, v1, v2};
        for (Person person : people) {
            System.out.print(person);
            System.out.println(Display.LINE);
        }

        // Default constructors: show the fallback values each class supplies on its own
        System.out.print(new Staff());
        System.out.println(Display.LINE);
        System.out.print(new Visitor());
        System.out.println(Display.LINE);

        try {
            new Visitor("AB12", "Invalid ID", 20);
        } catch (IllegalArgumentException e) {
            Display.log("SUCCESS", "Rejected non-numeric ID -> " + e.getMessage());
        }
        try {
            new Staff("1099", "Too Young", 12, "Operator");
        } catch (IllegalArgumentException e) {
            Display.log("SUCCESS", "Rejected underage staff -> " + e.getMessage());
        }
        Display.log("INFO", "Visitor 2001 equals a copy with the same ID: "
                + v1.equals(new Visitor("2001", "Liam Copy", 30)));
        Display.log("INFO", "Visitor 2001 equals a Staff with the same ID: "
                + v1.equals(new Staff("2001", "Staff Copy", 35, "Operator")));

        ArrayList<Visitor> visitors = new ArrayList<>();
        visitors.add(v1);
        visitors.add(v2);
        visitors.add(v3);
        visitors.add(v4);
        Display.printVisitors("Before sorting:", visitors);
        Collections.sort(visitors);
        Display.printVisitors("After sorting by age:", visitors);
    }

    // ---- Part 2: modelling the park's attractions ----

    /** Demonstrates Ride, Show, Toilet, operator assignment and the Inspectable contract */
    public static void test2() {
        Display.header("PART 2 - ATTRACTIONS, FACILITIES & INSPECTABLE");
        Staff inspector = new Staff("1003", "Clara Hughes", 38, "Female", "0433445566",
                "Safety Inspector", "Park Safety", "Full Day", true);
        Staff trainee = new Staff("1004", "Derek Lee", 20, "Male", "0444556677",
                "Trainee Operator", "Thrill Zone", "Afternoon", false);
        Visitor guest = new Visitor("2010", "Grace Kim", 27, "Standard");

        Ride coaster = new Ride("ATT-101", "Thunder Dragon", "Thrill Zone", 4, 3, "Roller Coaster", 130);
        Show stuntShow = new Show("ATT-201", "Pirate Cove Live", "Harbour Stage", 6, 20,
                "Lagoon Theatre", "Live Stunt", 8);
        Toilet toilet = new Toilet("FAC-T1", "North Gate Plaza", 8, true);

        coaster.assignOperator(trainee);
        coaster.removeOperator();
        coaster.assignOperator(inspector);
        stuntShow.assignOperator(trainee);

        trainee.startInspection(coaster);       // refused: not certified
        inspector.startInspection(coaster);
        inspector.startInspection(toilet);
        Display.log("INFO", "Ride closed during inspection? " + coaster.isClosedForInspection());
        Display.log("INFO", "Toilet closed during inspection? " + toilet.isClosedForInspection());
        toilet.enterFacility(guest);            // refused while closed
        inspector.finishInspection(coaster, "Track bolts and restraints verified", true);
        inspector.finishInspection(toilet, "Sanitation and access ramp cleared", true);
        toilet.enterFacility(guest);

        System.out.print(coaster);
        System.out.println(Display.LINE);
        System.out.print(stuntShow);
        System.out.println(Display.LINE);
        System.out.print(toilet);
        System.out.println(Display.LINE);

        // Default constructors for the other facilities, shown as one CSV line each
        Display.log("INFO", "Default Ride: " + new Ride().toCsv());
        Display.log("INFO", "Default Show: " + new Show().toCsv());
        Display.log("INFO", "Default Toilet: " + new Toilet().toCsv());
    }

    // ---- Part 3: the waiting line ----

    /** Demonstrates FIFO ordering, the duplicate block, the height rule and Iterator removal */
    public static void test3() {
        Display.header("PART 3 - THE WAITING LINE (FIFO QUEUE)");
        Ride wheel = new Ride("ATT-102", "Sky Wheel", 4, "Family Ride");
        wheel.addVisitorToQueue(new Visitor("2011", "Oliver Grant", 22, "Standard"));
        wheel.addVisitorToQueue(new Visitor("2012", "Sophia Lin", 19, "VIP"));
        wheel.addVisitorToQueue(new Visitor("2013", "Ethan Moore", 31, "Standard"));
        wheel.addVisitorToQueue(new Visitor("2014", "Ava Scott", 9, Person.DEFAULT_GENDER, Person.DEFAULT_PHONE,
                "Child", 110, Visitor.DEFAULT_ENTRY_GATE, Person.DEFAULT_PHONE));
        wheel.addVisitorToQueue(new Visitor("2012", "Sophia Duplicate", 19));

        wheel.printQueue();
        wheel.removeVisitorFromQueue();
        wheel.removeVisitorFromQueueById("2013");
        wheel.printQueue();
        while (wheel.getQueueSize() > 0) {
            wheel.removeVisitorFromQueue();
        }
        wheel.removeVisitorFromQueue();
        wheel.printQueue();
    }

    // ---- Part 4: the visit history ----

    /** Demonstrates history recording, membership lookup and the two sort orders */
    public static void test4() {
        Display.header("PART 4 - THE VISIT HISTORY");
        Show magicShow = new Show("ATT-202", "Starlight Illusions", 10, "Magic Show");
        magicShow.addVisitorToHistory(new Visitor("2021", "Emma", 35, "Standard"));
        magicShow.addVisitorToHistory(new Visitor("2022", "Lucas", 18, "VIP"));
        magicShow.addVisitorToHistory(new Visitor("2023", "Emma", 11, "Child"));
        magicShow.addVisitorToHistory(new Visitor("2024", "Amelia", 62, "Senior"));
        magicShow.addVisitorToHistory(new Visitor("2025", "Daniel", 27, "VIP"));

        magicShow.checkVisitorFromHistory(new Visitor("2023", "Emma Check", 11));
        magicShow.checkVisitorFromHistory(new Visitor("2999", "Unknown", 40));
        magicShow.numberOfVisitors();
        magicShow.printHistory();
        magicShow.printHistorySortedByAge();
        magicShow.printHistorySorted(new VisitorComparator(), "Sorted by Name & Ticket Type");
    }

    // ---- Part 5: operating an attraction ----

    /** Demonstrates cycle rules, the three refusals and the empty-house show cycles */
    public static void test5() {
        Display.header("PART 5 - OPERATING AN ATTRACTION");
        Staff operator = new Staff("1005", "Hannah Reid", 29, "Senior Operator");
        Ride rapids = new Ride("ATT-103", "Canyon Rapids", 2, "Water Ride");
        Show dolphins = new Show("ATT-203", "Ocean Wonders", 3, "Marine Show");
        queueVisitors(rapids, "203", "Rider", 3, 20, "Standard");
        queueVisitors(dolphins, "204", "Guest", 1, 50, "Standard");

        rapids.runOneCycle();
        rapids.assignOperator(operator);
        operator.startInspection(rapids);
        rapids.runOneCycle();
        operator.finishInspection(rapids, "Water pumps normal", true);

        Display.log("INFO", "Cycles before: " + rapids.getNumOfCycles());
        rapids.runOneCycle();
        rapids.runOneCycle();
        rapids.runOneCycle();
        Display.log("INFO", "Cycles after: " + rapids.getNumOfCycles());
        rapids.printQueue();
        rapids.printHistory();

        dolphins.runOneCycle();
        dolphins.assignOperator(operator);
        dolphins.runOneCycle();
        dolphins.runOneCycle();
        Display.log("INFO", "Show cycles completed: " + dolphins.getNumOfCycles());
        dolphins.printHistory();
    }

    // ---- Part 6: managing the park ----

    /** Demonstrates ThemePark direct lookup, seat counts and the distinct visitor set */
    public static void test6() {
        Display.header("PART 6 - MANAGING THE PARK");
        ThemePark park = new ThemePark("Wonderland Theme Park");
        Ride coaster = new Ride("ATT-101", "Hyper Spin", 2, "Roller Coaster");
        Show stunt = new Show("ATT-201", "Fireworks Finale", 4, "Night Show");
        coaster.assignOperator(new Staff("1006", "Ian Walsh", 33, "Ride Operator"));
        stunt.assignOperator(new Staff("1007", "Jade Miller", 28, "Show Host"));

        park.registerAttraction(coaster);
        park.registerAttraction(stunt);
        park.registerAttraction(new Ride("ATT-101", "Duplicate ID", 2, "Coaster"));

        Visitor kevin = new Visitor("2041", "Kevin Park", 26, "VIP");
        coaster.addVisitorToQueue(kevin);
        coaster.addVisitorToQueue(new Visitor("2042", "Nina Bell", 30, "Standard"));
        coaster.runOneCycle();
        coaster.addVisitorToQueue(new Visitor("2041", "Kevin Park", 26, "VIP"));
        coaster.runOneCycle();
        stunt.addVisitorToQueue(kevin);
        stunt.addVisitorToQueue(new Visitor("2043", "Oscar Reed", 15, "Child"));
        stunt.runOneCycle();

        park.findAttractionById("ATT-201");
        park.findAttractionById("ATT-999");
        park.reportAttractionSeatCounts();
        park.reportDistinctVisitorCount();

        // Default constructor: an empty park with a generic name, created without arguments
        Display.log("INFO", "Default park: \"" + new ThemePark().getParkName() + "\"");
    }

    // ---- Part 7: backing up and restoring the park ----

    /** Demonstrates saving, restoring, verification and survival of missing or corrupted files */
    public static void test7() {
        Display.header("PART 7 - BACKING UP AND RESTORING THE PARK");
        ThemePark original = new ThemePark("Coastal Adventure Park");
        Ride coaster = new Ride("ATT-101", "Wave Breaker", "Boardwalk", 2, 4, "Water Coaster", 125);
        Show theatre = new Show("ATT-201", "Harbour Magic", "Pier", 5, 25, "Pier Stage", "Illusion", 6);
        coaster.assignOperator(new Staff("1010", "Leo Vance", 36, "Ride Operator"));
        theatre.assignOperator(new Staff("1011", "Maya Lin", 27, "Show Host"));

        Visitor paul = new Visitor("2051", "Paul Adams", 34, "VIP");
        coaster.addVisitorToQueue(paul);
        coaster.addVisitorToQueue(new Visitor("2052", "Quinn Taylor", 19, "Standard"));
        coaster.runOneCycle();
        coaster.addVisitorToQueue(new Visitor("2053", "Ruby Clark", 10, "Child"));
        theatre.addVisitorToQueue(paul);
        original.registerAttraction(coaster);
        original.registerAttraction(theatre);

        File backup = new File(BACKUP_FILE);
        try {
            ParkIO.save(original, backup);
            ThemePark restored = ParkIO.load(backup);
            for (Attraction before : original.getAttractions()) {
                verifyRestored(before, restored.findAttractionById(before.getAttractionId()));
            }
            Attraction restoredCoaster = restored.findAttractionById("ATT-101");
            if (restoredCoaster != null) {
                restoredCoaster.printQueue();
                restoredCoaster.printHistory();
            }
        } catch (IOException e) {
            Display.log("ERROR", "Could not write backup: " + e.getMessage());
        } catch (ParkLoadException e) {
            Display.log("ERROR", "Could not load backup: " + e.getMessage());
        }

        try {
            ParkIO.load(new File("nonexistent_park_backup.txt"));
        } catch (ParkLoadException e) {
            Display.log("SUCCESS", "Caught ParkLoadException -> " + e.getMessage());
        }

        String[] corruptLines = {
            "PARK,Recovered Park",
            "STAFF,1010,Leo Vance,36,Not specified,0400000000,Ride Operator,Park Operations,Full Day,true",
            "VISITOR,2051,Paul Adams,34,Not specified,0400000000,VIP,165,Main Gate,0400000000",
            "VISITOR,2051,Paul Duplicate,34,Male,0411111111,VIP,170,Main Gate,0411111111",
            "UNKNOWN_TAG,bad,data",
            "VISITOR,2052,Bad Age,NOT_A_NUMBER,Male,0411111111,Standard,170,Main Gate,0411111111",
            "RIDE,ATT-101,TooFewFields",
            "RIDE,ATT-102,Sky Flyer,Central,3,5,Coaster,120,false,Not yet inspected,1010,1,2051,2051"
        };
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CORRUPT_FILE))) {
            for (String line : corruptLines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            Display.log("ERROR", "Could not write corrupt test file: " + e.getMessage());
        }
        try {
            ParkIO.load(new File(CORRUPT_FILE)).reportAttractionSeatCounts();
        } catch (ParkLoadException e) {
            Display.log("ERROR", "Unexpected load failure: " + e.getMessage());
        }

        // A file without a PARK header fails as a whole: show the line problems carried by the exception
        String[] headerlessLines = {
            "VISITOR,2051,Paul Adams,34,Not specified,0400000000,VIP,165,Main Gate,0400000000",
            "VISITOR,20AB,Bad ID,34,Male,0411111111,Standard,170,Main Gate,0411111111"
        };
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HEADERLESS_FILE))) {
            for (String line : headerlessLines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            Display.log("ERROR", "Could not write headerless test file: " + e.getMessage());
        }
        try {
            ParkIO.load(new File(HEADERLESS_FILE));
        } catch (ParkLoadException e) {
            Display.log("SUCCESS", "Caught ParkLoadException -> " + e.getMessage());
            for (String problem : e.getProblems()) {
                Display.log("PROBLEM", problem);
            }
        }
    }

    // ---- Part 8: running the park concurrently ----

    /** Demonstrates a thread pool running three attractions at once with a shared tally */
    public static void test8() {
        Display.header("PART 8 - RUNNING THE PARK CONCURRENTLY");
        ThemePark park = new ThemePark("Concurrent Adventure Park");
        Ride ride1 = new Ride("ATT-101", "Velocity Coaster", 2, "Roller Coaster");
        Ride ride2 = new Ride("ATT-102", "Splash Flume", 2, "Water Ride");
        Show show = new Show("ATT-201", "Sunset Circus", 2, "Acrobatics");
        ride1.assignOperator(new Staff("1021", "Sam Price", 31, "Ride Operator"));
        ride2.assignOperator(new Staff("1022", "Tara Bell", 28, "Ride Operator"));
        show.assignOperator(new Staff("1023", "Umar Khan", 35, "Show Host"));
        queueVisitors(ride1, "310", "RiderA", 6, 20, "Standard");
        queueVisitors(ride2, "320", "RiderB", 5, 18, "VIP");
        queueVisitors(show, "330", "GuestC", 4, 25, "Standard");
        park.registerAttraction(ride1);
        park.registerAttraction(ride2);
        park.registerAttraction(show);

        ExecutorService pool = Executors.newFixedThreadPool(3);
        pool.execute(new AttractionRunner(ride1, park, 3, 80));
        pool.execute(new AttractionRunner(ride2, park, 3, 80));
        pool.execute(new AttractionRunner(show, park, 3, 80));
        AttractionRunner.awaitPool(pool);

        park.reportAttractionSeatCounts();
        park.reportDistinctVisitorCount();
        Display.log("SUCCESS", "Park-wide total served: " + park.getTotalVisitorsServed() + " visitor(s).");
    }

    // ---- Shared helpers ----

    /** Adds numbered visitors to an attraction's line, e.g. Rider1, Rider2, ... */
    private static void queueVisitors(Attraction attraction, String idPrefix, String namePrefix,
                                      int count, int baseAge, String ticket) {
        for (int i = 1; i <= count; i++) {
            attraction.addVisitorToQueue(new Visitor(idPrefix + i, namePrefix + i, baseAge + i, ticket));
        }
    }

    /** Compares a restored attraction with its original using List.equals on the snapshots */
    private static void verifyRestored(Attraction before, Attraction after) {
        if (after == null) {
            Display.log("ERROR", before.getName() + " was not restored.");
            return;
        }
        boolean same = sameVisitors(before.getWaitingLineSnapshot(), after.getWaitingLineSnapshot())
                && sameVisitors(before.getVisitHistorySnapshot(), after.getVisitHistorySnapshot())
                && before.getOperatorLabel().equals(after.getOperatorLabel())
                && before.getNumOfCycles() == after.getNumOfCycles();
        Display.log(same ? "SUCCESS" : "ERROR", before.getName() + " [operator " + after.getOperatorLabel()
                + ", " + after.getQueueSize() + " waiting, " + after.getHistorySize() + " served, "
                + after.getNumOfCycles() + " cycle(s)] " + (same ? "matches" : "DIFFERS from") + " the original.");
    }

    /** Compares two visitor lists position by position, including every recorded detail */
    private static boolean sameVisitors(List<Visitor> before, List<Visitor> after) {
        if (before.size() != after.size()) {
            return false;
        }
        for (int i = 0; i < before.size(); i++) {
            if (!before.get(i).toString().equals(after.get(i).toString())) {
                return false;
            }
        }
        return true;
    }

    /** Pre-populates realistic data so every interactive Part works straight after start-up */
    private static ThemePark createStarterPark() {
        ThemePark park = new ThemePark("Wonderland Theme Park");
        Staff s1 = new Staff("1001", "Alice Morgan", 32, "Female", "0411223344",
                "Senior Operator", "Thrill Zone", "Morning", true);
        Staff s2 = new Staff("1002", "Ben Cooper", 24, "Show Host");
        Staff s3 = new Staff("1003", "Clara Hughes", 38, "Safety Inspector");
        park.registerStaff(s1);
        park.registerStaff(s2);
        park.registerStaff(s3);

        Visitor v1 = new Visitor("2001", "Liam Chen", 29, "VIP");
        Visitor v2 = new Visitor("2002", "Mia Patel", 12, "Child");
        Visitor v3 = new Visitor("2003", "Noah Brooks", 64, "Senior");
        Visitor v4 = new Visitor("2004", "Emma", 35, "Standard");
        Visitor v5 = new Visitor("2005", "Emma", 11, "Child");
        park.registerVisitor(v1);
        park.registerVisitor(v2);
        park.registerVisitor(v3);
        park.registerVisitor(v4);
        park.registerVisitor(v5);

        Ride r1 = new Ride("ATT-101", "Thunder Dragon", "Thrill Zone", 3, 3, "Roller Coaster", 130);
        Ride r2 = new Ride("ATT-102", "Sky Wheel", "Family Zone", 4, 5, "Ferris Wheel", 100);
        Show sh1 = new Show("ATT-201", "Pirate Cove Live", "Harbour Stage", 6, 20, "Lagoon", "Stunt", 8);
        r1.assignOperator(s1);
        r2.assignOperator(s3);
        sh1.assignOperator(s2);

        r1.addVisitorToQueue(v1);
        r1.addVisitorToQueue(v2);
        r1.runOneCycle();           // v1 and v2 start with a visit in the history
        r1.addVisitorToQueue(v3);   // v3 is waiting
        r2.addVisitorToQueue(v4);
        sh1.addVisitorToQueue(v5);

        park.registerAttraction(r1);
        park.registerAttraction(r2);
        park.registerAttraction(sh1);
        park.registerToilet(new Toilet("FAC-T1", "North Gate Plaza", 8, true));
        return park;
    }
}
