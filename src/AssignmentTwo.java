/*
 * File: AssignmentTwo.java
 * Main entry point for the Theme Park Attraction and Visitor Management System.
 * Features a switch-driven menu running Parts 1-8 independently (test1-test8),
 * a combined run-all mode, and an interactive keyboard management mode.
 */
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Console driver demonstrating Parts 1-8 independently and supporting live
 * keyboard interaction using validated Scanner input.
 */
public class AssignmentTwo {

    private static final String BACKUP_FILE_PATH = "park_backup.txt";
    private static final String CORRUPT_FILE_PATH = "park_corrupt.txt";

    /**
     * Entry point presenting a switch menu segmented into the eight assignment
     * parts, plus a run-all option and an interactive keyboard mode.
     *
     * @param args optional "--all" flag to execute all eight tests directly
     */
    public static void main(String[] args) {
        if (args.length > 0 && "--all".equals(args[0])) {
            runAllTests();
            return;
        }

        Scanner scanner = new Scanner(System.in);
        ThemePark interactivePark = createInteractivePark();
        List<Staff> interactiveStaff = createInteractiveStaff();
        List<Toilet> interactiveToilets = createInteractiveToilets();

        int choice = -1;
        while (choice != 0) {
            displayMainMenu(interactivePark);
            choice = readInt(scanner, "Please enter your choice (0-10): ", 0, 10);
            System.out.println();

            switch (choice) {
                // Part 1 - Modelling the park's people
                case 1:
                    test1();
                    break;
                // Part 2 - Modelling the park's attractions and capabilities
                case 2:
                    test2();
                    break;
                // Part 3 - The waiting line
                case 3:
                    test3();
                    break;
                // Part 4 - The visit history
                case 4:
                    test4();
                    break;
                // Part 5 - Operating an attraction
                case 5:
                    test5();
                    break;
                // Part 6 - Managing the park
                case 6:
                    test6();
                    break;
                // Part 7 - Backing up and restoring the park
                case 7:
                    test7();
                    break;
                // Part 8 - Running the park concurrently
                case 8:
                    test8();
                    break;
                // Run all eight parts sequentially
                case 9:
                    runAllTests();
                    break;
                // Interactive keyboard management menu
                case 10:
                    interactivePark = runInteractiveMenu(
                            scanner, interactivePark, interactiveStaff, interactiveToilets);
                    break;
                case 0:
                    System.out.println("Thank you for using the Theme Park Management System. Goodbye!");
                    break;
                default:
                    System.out.println("[WARNING] Invalid menu option.");
                    break;
            }
        }
        scanner.close();
    }

    /**
     * Runs Parts 1 through 8 sequentially for full verification.
     */
    public static void runAllTests() {
        test1();
        test2();
        test3();
        test4();
        test5();
        test6();
        test7();
        test8();
    }

    // ==================================================================
    // Part 1 - Modelling the park's people
    // ==================================================================

    /**
     * Demonstrates Staff and Visitor modelling, validation constraints,
     * ID-based equality and sorting visitors by age via Comparable.
     */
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

        Display.subHeader("1.1 Staff & Visitor Details");
        System.out.print(s1);
        System.out.println(Display.LINE);
        System.out.print(s2);
        System.out.println(Display.LINE);
        System.out.print(v1);
        System.out.println(Display.LINE);
        System.out.print(v2);

        Display.subHeader("1.2 Input Validation & Identity Equality");
        try {
            new Visitor("AB12", "Invalid ID", 20);
        } catch (IllegalArgumentException e) {
            System.out.println("[SUCCESS] Rejected non-numeric ID -> " + e.getMessage());
        }
        try {
            new Staff("1099", "Too Young", 12, "Operator");
        } catch (IllegalArgumentException e) {
            System.out.println("[SUCCESS] Rejected underage staff -> " + e.getMessage());
        }
        try {
            new Visitor("2099", "Bad Ticket", 25, "FreePass");
        } catch (IllegalArgumentException e) {
            System.out.println("[SUCCESS] Rejected invalid ticket type -> " + e.getMessage());
        }

        Visitor duplicateV1 = new Visitor("2001", "Liam Copy", 30);
        Staff staffSameId = new Staff("2001", "Staff Same ID", 35, "Operator");
        System.out.println("[INFO] v1.equals(duplicateV1 with same ID 2001): " + v1.equals(duplicateV1));
        System.out.println("[INFO] v1.equals(staffSameId with ID 2001): " + v1.equals(staffSameId));

        Display.subHeader("1.3 Ordering Visitors by Age (Comparable)");
        ArrayList<Visitor> visitors = new ArrayList<>();
        visitors.add(v1);
        visitors.add(v2);
        visitors.add(v3);
        visitors.add(v4);
        System.out.println("  Before sorting:");
        printVisitorSummaryList(visitors);

        Collections.sort(visitors);
        System.out.println("  After sorting by age:");
        printVisitorSummaryList(visitors);
    }

    // ==================================================================
    // Part 2 - Modelling the park's attractions and capabilities
    // ==================================================================

    /**
     * Demonstrates Ride, Show and Toilet modelling, operator assignment/removal,
     * and Inspectable closure during safety inspection across unrelated types.
     */
    public static void test2() {
        Display.header("PART 2 - ATTRACTIONS, FACILITIES & INSPECTABLE");

        Staff inspector = new Staff("1003", "Clara Hughes", 38, "Female", "0433445566",
                "Safety Inspector", "Park Safety", "Full Day", true);
        Staff trainee = new Staff("1004", "Derek Lee", 20, "Male", "0444556677",
                "Trainee Operator", "Thrill Zone", "Afternoon", false);
        Visitor sampleVisitor = new Visitor("2010", "Grace Kim", 27, "Standard");

        Ride coaster = new Ride("ATT-101", "Thunder Dragon", "Thrill Zone", 4, 3,
                "Roller Coaster", 130);
        Show stuntShow = new Show("ATT-201", "Pirate Cove Live", "Harbour Stage", 6, 20,
                "Lagoon Theatre", "Live Stunt", 8);
        Toilet northToilet = new Toilet("FAC-T1", "North Gate Plaza", 8, true);

        Display.subHeader("2.1 Assigning and Removing Operators");
        coaster.assignOperator(trainee);
        coaster.removeOperator();
        coaster.assignOperator(inspector);
        stuntShow.assignOperator(trainee);

        Display.subHeader("2.2 Polymorphic Inspection via Inspectable");
        trainee.startInspection(coaster); // non-certified staff refused
        inspector.startInspection(coaster);
        inspector.startInspection(northToilet);
        System.out.println("[INFO] Ride closed during inspection? " + coaster.isClosedForInspection());
        System.out.println("[INFO] Toilet closed during inspection? " + northToilet.isClosedForInspection());
        northToilet.enterFacility(sampleVisitor); // refused while closed

        inspector.finishInspection(coaster, "Track bolts and restraints verified", true);
        inspector.finishInspection(northToilet, "Sanitation and access ramp cleared", true);
        northToilet.enterFacility(sampleVisitor); // works once reopened

        Display.subHeader("2.3 Updated Object Summaries");
        System.out.print(coaster);
        System.out.println(Display.LINE);
        System.out.print(stuntShow);
        System.out.println(Display.LINE);
        System.out.print(northToilet);
    }

    // ==================================================================
    // Part 3 - The waiting line
    // ==================================================================

    /**
     * Demonstrates FIFO queue management on an attraction: adding visitors,
     * preventing duplicate concurrent queueing, serving next, and empty checks.
     */
    public static void test3() {
        Display.header("PART 3 - THE WAITING LINE (FIFO QUEUE)");

        Ride ferrisWheel = new Ride("ATT-102", "Sky Wheel", 4, "Family Ride");
        Visitor v1 = new Visitor("2011", "Oliver Grant", 22, "Standard");
        Visitor v2 = new Visitor("2012", "Sophia Lin", 19, "VIP");
        Visitor v3 = new Visitor("2013", "Ethan Moore", 31, "Standard");
        Visitor v4 = new Visitor("2014", "Ava Scott", 9, "Child");

        ferrisWheel.addVisitorToQueue(v1);
        ferrisWheel.addVisitorToQueue(v2);
        ferrisWheel.addVisitorToQueue(v3);
        ferrisWheel.addVisitorToQueue(v4);
        ferrisWheel.addVisitorToQueue(new Visitor("2012", "Sophia Duplicate", 19)); // rejected duplicate

        Display.subHeader("3.1 Initial Queue Order");
        ferrisWheel.printQueue();

        Display.subHeader("3.2 Removing Front Visitor");
        ferrisWheel.removeVisitorFromQueue();
        ferrisWheel.printQueue();

        Display.subHeader("3.3 Draining Queue and Empty-Queue Handling");
        while (ferrisWheel.getQueueSize() > 0) {
            ferrisWheel.removeVisitorFromQueue();
        }
        ferrisWheel.removeVisitorFromQueue(); // empty warning
        ferrisWheel.printQueue();
    }

    // ==================================================================
    // Part 4 - The visit history
    // ==================================================================

    /**
     * Demonstrates visit history storage, ID-based membership lookup, count
     * reporting, and dual sorting (age vs. name + ticketType Comparator).
     */
    public static void test4() {
        Display.header("PART 4 - THE VISIT HISTORY");

        Show magicShow = new Show("ATT-202", "Starlight Illusions", 10, "Magic Show");
        Visitor v1 = new Visitor("2021", "Emma", 35, "Standard");
        Visitor v2 = new Visitor("2022", "Lucas", 18, "VIP");
        Visitor v3 = new Visitor("2023", "Emma", 11, "Child");
        Visitor v4 = new Visitor("2024", "Amelia", 62, "Senior");
        Visitor v5 = new Visitor("2025", "Daniel", 27, "VIP");

        magicShow.addVisitorToHistory(v1);
        magicShow.addVisitorToHistory(v2);
        magicShow.addVisitorToHistory(v3);
        magicShow.addVisitorToHistory(v4);
        magicShow.addVisitorToHistory(v5);

        Display.subHeader("4.1 Membership Check and Count");
        magicShow.checkVisitorFromHistory(new Visitor("2023", "Emma Check", 11)); // same ID found
        magicShow.checkVisitorFromHistory(new Visitor("2999", "Unknown", 40));
        magicShow.numberOfVisitors();

        Display.subHeader("4.2 Display in Service Order, Age Order, and Name + Ticket Order");
        magicShow.printHistory();
        System.out.println(Display.LINE);
        magicShow.printHistorySortedByAge();
        System.out.println(Display.LINE);
        magicShow.printHistorySorted(new VisitorComparator(), "Sorted by Name & Ticket Type");
    }

    // ==================================================================
    // Part 5 - Operating an attraction
    // ==================================================================

    /**
     * Demonstrates cycle execution rules for Ride vs Show, including all
     * refusal reasons (missing operator, inspection closure, empty ride line)
     * and a Show proceeding to an empty house.
     */
    public static void test5() {
        Display.header("PART 5 - OPERATING AN ATTRACTION");

        Staff operator = new Staff("1005", "Hannah Reid", 29, "Senior Operator");
        Ride rapids = new Ride("ATT-103", "Canyon Rapids", 2, "Water Ride");
        Show dolphinShow = new Show("ATT-203", "Ocean Wonders", 3, "Marine Show");

        rapids.addVisitorToQueue(new Visitor("2031", "Zoe", 20, "Standard"));
        rapids.addVisitorToQueue(new Visitor("2032", "Jack", 24, "VIP"));
        rapids.addVisitorToQueue(new Visitor("2033", "Ella", 14, "Child"));
        dolphinShow.addVisitorToQueue(new Visitor("2034", "Henry", 50, "Standard"));

        Display.subHeader("5.1 Ride Refusal Rules & Successful Cycles");
        rapids.runOneCycle(); // refuses: no operator
        rapids.assignOperator(operator);
        operator.startInspection(rapids);
        rapids.runOneCycle(); // refuses: closed for inspection
        operator.finishInspection(rapids, "Water pumps normal", true);

        System.out.println("[INFO] Rapids cycles before running: " + rapids.getNumOfCycles());
        rapids.printQueue();
        rapids.runOneCycle(); // serves 2
        rapids.runOneCycle(); // serves 1
        rapids.runOneCycle(); // refuses: empty line
        System.out.println("[INFO] Rapids cycles after running: " + rapids.getNumOfCycles());
        rapids.printQueue();
        rapids.printHistory();

        Display.subHeader("5.2 Show Running Even to an Empty House");
        dolphinShow.runOneCycle(); // refuses: no operator
        dolphinShow.assignOperator(operator);
        dolphinShow.runOneCycle(); // admits Henry
        dolphinShow.runOneCycle(); // empty house still counts as cycle #2
        System.out.println("[INFO] Show cycles completed: " + dolphinShow.getNumOfCycles());
        dolphinShow.printHistory();
    }

    // ==================================================================
    // Part 6 - Managing the park
    // ==================================================================

    /**
     * Demonstrates ThemePark registration, direct ID lookup, per-attraction
     * seat totals, and distinct park-wide visitor counts via HashSet.
     */
    public static void test6() {
        Display.header("PART 6 - MANAGING THE PARK");

        ThemePark park = new ThemePark("Southern Cross Wonderland");
        Staff op1 = new Staff("1006", "Ian Walsh", 33, "Ride Operator");
        Staff op2 = new Staff("1007", "Jade Miller", 28, "Show Host");

        Ride coaster = new Ride("ATT-101", "Hyper Spin", 2, "Roller Coaster");
        Show stunt = new Show("ATT-201", "Fireworks Finale", 4, "Night Show");
        coaster.assignOperator(op1);
        stunt.assignOperator(op2);

        park.registerAttraction(coaster);
        park.registerAttraction(stunt);
        park.registerAttraction(new Ride("ATT-101", "Duplicate ID", 2, "Coaster")); // rejected

        Visitor repeatVisitor = new Visitor("2041", "Kevin Park", 26, "VIP");
        Visitor guest2 = new Visitor("2042", "Nina Bell", 30, "Standard");
        Visitor guest3 = new Visitor("2043", "Oscar Reed", 15, "Child");

        // Kevin rides twice and watches the show once -> 3 seats, 1 distinct person
        coaster.addVisitorToQueue(repeatVisitor);
        coaster.addVisitorToQueue(guest2);
        coaster.runOneCycle();
        coaster.addVisitorToQueue(new Visitor("2041", "Kevin Park", 26, "VIP"));
        coaster.runOneCycle();

        stunt.addVisitorToQueue(repeatVisitor);
        stunt.addVisitorToQueue(guest3);
        stunt.runOneCycle();

        Display.subHeader("6.1 Direct Lookup, Seat Counts & Distinct Visitors");
        park.findAttractionById("ATT-201");
        park.findAttractionById("ATT-999");
        park.reportAttractionSeatCounts();
        park.reportDistinctVisitorCount();
    }

    // ==================================================================
    // Part 7 - Backing up and restoring the park
    // ==================================================================

    /**
     * Demonstrates saving park state to a tagged file, restoring into a new
     * ThemePark, handling missing files (ParkLoadException) and surviving
     * individual corrupt lines without losing the rest of the park's data.
     */
    public static void test7() {
        Display.header("PART 7 - BACKING UP AND RESTORING THE PARK");

        ThemePark original = new ThemePark("Coastal Adventure Park");
        Staff opRide = new Staff("1010", "Leo Vance", 36, "Ride Operator");
        Staff opShow = new Staff("1011", "Maya Lin", 27, "Show Host");

        Ride coaster = new Ride("ATT-101", "Wave Breaker", "Boardwalk", 2, 4, "Water Coaster", 125);
        Show theatre = new Show("ATT-201", "Harbour Magic", "Pier", 5, 25, "Pier Stage", "Illusion", 6);
        coaster.assignOperator(opRide);
        theatre.assignOperator(opShow);

        Visitor v1 = new Visitor("2051", "Paul Adams", 34, "VIP");
        Visitor v2 = new Visitor("2052", "Quinn Taylor", 19, "Standard");
        Visitor v3 = new Visitor("2053", "Ruby Clark", 10, "Child");

        coaster.addVisitorToQueue(v1);
        coaster.addVisitorToQueue(v2);
        coaster.runOneCycle(); // v1 & v2 move into history
        coaster.addVisitorToQueue(v3); // v3 remains waiting
        theatre.addVisitorToQueue(v1); // v1 waiting for show too

        original.registerAttraction(coaster);
        original.registerAttraction(theatre);

        File backupFile = new File(BACKUP_FILE_PATH);
        Display.subHeader("7.1 Saving and Restoring Complete Park Snapshot");
        try {
            ParkIO.save(original, backupFile);
            ThemePark restored = ParkIO.load(backupFile);
            restored.reportAttractionSeatCounts();
            restored.reportDistinctVisitorCount();

            Attraction restoredRide = restored.findAttractionById("ATT-101");
            Attraction restoredShow = restored.findAttractionById("ATT-201");
            if (restoredRide != null && restoredShow != null) {
                restoredRide.printQueue();
                restoredRide.printHistory();
                Visitor fromHistory = restoredRide.getVisitHistorySnapshot().get(0);
                Visitor fromShowQueue = restoredShow.getWaitingLineSnapshot().get(0);
                System.out.println("[INFO] Shared visitor object preserved across attractions (==): "
                        + (fromHistory == fromShowQueue));
            }
        } catch (IOException | ParkLoadException e) {
            System.out.println("[ERROR] Backup round trip failed: " + e.getMessage());
        }

        Display.subHeader("7.2 Missing File Recovery");
        try {
            ParkIO.load(new File("nonexistent_park_backup.txt"));
        } catch (ParkLoadException e) {
            System.out.println("[SUCCESS] Caught checked ParkLoadException -> " + e.getMessage());
        }

        Display.subHeader("7.3 Corrupt File Handling (Skip Bad Lines, Preserve Valid Park)");
        File corruptFile = new File(CORRUPT_FILE_PATH);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(corruptFile))) {
            writer.write("PARK,Recovered Park");
            writer.newLine();
            writer.write("STAFF,1010,Leo Vance,36,Not specified,0400000000,Ride Operator,Park Operations,Full Day,true");
            writer.newLine();
            writer.write("VISITOR,2051,Paul Adams,34,Not specified,0400000000,VIP,165,Main Gate,0400000000");
            writer.newLine();
            writer.write("UNKNOWN_TAG,bad,data"); // unknown tag
            writer.newLine();
            writer.write("VISITOR,2052,Bad Age,NOT_A_NUMBER,Male,0411111111,Standard,170,Main Gate,0411111111"); // bad int
            writer.newLine();
            writer.write("RIDE,ATT-101,TooFewFields"); // malformed record
            writer.newLine();
            writer.write("RIDE,ATT-102,Sky Flyer,Central,3,5,Coaster,120,1010,1,false,Not yet inspected,2051,2051");
            writer.newLine();
        } catch (IOException e) {
            System.out.println("[ERROR] Could not write corrupt test file: " + e.getMessage());
        }

        try {
            ThemePark partial = ParkIO.load(corruptFile);
            partial.reportAttractionSeatCounts();
        } catch (ParkLoadException e) {
            System.out.println("[ERROR] Unexpected failure on recoverable file: " + e.getMessage());
        }
    }

    // ==================================================================
    // Part 8 - Running the park concurrently
    // ==================================================================

    /**
     * Demonstrates running multiple attractions concurrently using Runnable tasks
     * and an ExecutorService thread pool, awaiting completion, and verifying
     * the lock-protected park-wide visitor tally.
     */
    public static void test8() {
        Display.header("PART 8 - RUNNING THE PARK CONCURRENTLY");

        ThemePark park = new ThemePark("Concurrent Adventure Park");
        Staff op1 = new Staff("1021", "Sam Price", 31, "Ride Operator");
        Staff op2 = new Staff("1022", "Tara Bell", 28, "Ride Operator");
        Staff op3 = new Staff("1023", "Umar Khan", 35, "Show Host");

        Ride ride1 = new Ride("ATT-101", "Velocity Coaster", 2, "Roller Coaster");
        Ride ride2 = new Ride("ATT-102", "Splash Flume", 2, "Water Ride");
        Show show1 = new Show("ATT-201", "Sunset Circus", 2, "Acrobatics");

        ride1.assignOperator(op1);
        ride2.assignOperator(op2);
        show1.assignOperator(op3);

        for (int i = 1; i <= 6; i++) {
            ride1.addVisitorToQueue(new Visitor("310" + i, "RiderA" + i, 20 + i, "Standard"));
        }
        for (int i = 1; i <= 5; i++) {
            ride2.addVisitorToQueue(new Visitor("320" + i, "RiderB" + i, 18 + i, "VIP"));
        }
        for (int i = 1; i <= 4; i++) {
            show1.addVisitorToQueue(new Visitor("330" + i, "GuestC" + i, 25 + i, "Standard"));
        }

        park.registerAttraction(ride1);
        park.registerAttraction(ride2);
        park.registerAttraction(show1);
        park.resetParkTally();

        Display.subHeader("8.1 Launching Fixed Thread Pool (3 Concurrent Attractions)");
        ExecutorService pool = Executors.newFixedThreadPool(3);
        pool.execute(new AttractionRunner(ride1, park, 3, 80));
        pool.execute(new AttractionRunner(ride2, park, 3, 80));
        pool.execute(new AttractionRunner(show1, park, 3, 80));

        pool.shutdown();
        try {
            if (!pool.awaitTermination(15, TimeUnit.SECONDS)) {
                System.out.println("[WARNING] Concurrent tasks timed out; forcing shutdown.");
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[WARNING] Main thread interrupted while awaiting attraction completion.");
        }

        Display.subHeader("8.2 Final Park-Wide Summary After Concurrent Execution");
        park.reportAttractionSeatCounts();
        park.reportDistinctVisitorCount();
        System.out.println("[SUCCESS] Final lock-protected park-wide tally: "
                + park.getTotalVisitorsServed() + " visitor(s) served.");
    }

    // ==================================================================
    // Interactive Keyboard Management Mode (Case 10)
    // ==================================================================

    private static ThemePark runInteractiveMenu(Scanner scanner, ThemePark park,
                                                List<Staff> staffList, List<Toilet> toilets) {
        int subChoice = -1;
        while (subChoice != 0) {
            Display.header("INTERACTIVE PARK CONSOLE - " + park.getParkName());
            System.out.println("  1. Register new Staff member");
            System.out.println("  2. Add Visitor to an attraction waiting line");
            System.out.println("  3. View attraction waiting line and visit history");
            System.out.println("  4. Run one attraction cycle");
            System.out.println("  5. Inspect a Ride or Toilet");
            System.out.println("  6. View park seat counts and distinct visitors");
            System.out.println("  7. Save park backup to file");
            System.out.println("  8. Load park backup from file");
            System.out.println("  0. Return to main menu");
            System.out.println(Display.LINE);

            subChoice = readInt(scanner, "Choose an interactive action (0-8): ", 0, 8);
            System.out.println();

            switch (subChoice) {
                case 1:
                    registerStaffFromKeyboard(scanner, staffList);
                    break;
                case 2:
                    queueVisitorFromKeyboard(scanner, park);
                    break;
                case 3:
                    viewAttractionDetails(scanner, park);
                    break;
                case 4:
                    runCycleFromKeyboard(scanner, park, staffList);
                    break;
                case 5:
                    inspectFromKeyboard(scanner, park, staffList, toilets);
                    break;
                case 6:
                    park.reportAttractionSeatCounts();
                    park.reportDistinctVisitorCount();
                    break;
                case 7:
                    saveFromKeyboard(scanner, park);
                    break;
                case 8:
                    park = loadFromKeyboard(scanner, park);
                    break;
                case 0:
                    System.out.println("[INFO] Returning to main menu...");
                    break;
                default:
                    System.out.println("[WARNING] Invalid option.");
                    break;
            }
        }
        return park;
    }

    private static void registerStaffFromKeyboard(Scanner scanner, List<Staff> staffList) {
        String id = readNumericId(scanner, "Enter Staff ID (digits only): ");
        String name = readText(scanner, "Enter Staff Name: ");
        int age = readInt(scanner, "Enter Staff Age (" + Staff.MIN_STAFF_AGE
                + "-" + Staff.MAX_STAFF_AGE + "): ", Staff.MIN_STAFF_AGE, Staff.MAX_STAFF_AGE);
        String role = readText(scanner, "Enter Role (e.g. Ride Operator): ");
        Staff created = new Staff(id, name, age, role);
        if (staffList.contains(created)) {
            System.out.println("[WARNING] A staff member with ID " + id + " already exists.");
            return;
        }
        staffList.add(created);
        System.out.println("[SUCCESS] Staff registered:");
        System.out.print(created);
    }

    private static void queueVisitorFromKeyboard(Scanner scanner, ThemePark park) {
        Attraction attraction = pickAttractionFromKeyboard(scanner, park);
        if (attraction == null) {
            return;
        }
        String id = readNumericId(scanner, "Enter Visitor ID (digits only): ");
        String name = readText(scanner, "Enter Visitor Name: ");
        int age = readInt(scanner, "Enter Visitor Age (" + Person.MIN_AGE
                + "-" + Person.MAX_AGE + "): ", Person.MIN_AGE, Person.MAX_AGE);
        String ticketType = readTicketType(scanner,
                "Enter Ticket Type (Standard / VIP / Child / Senior): ");
        int height = readInt(scanner, "Enter Height in cm (" + Visitor.MIN_HEIGHT_CM
                + "-" + Visitor.MAX_HEIGHT_CM + "): ", Visitor.MIN_HEIGHT_CM, Visitor.MAX_HEIGHT_CM);
        Visitor visitor = new Visitor(id, name, age, Person.DEFAULT_GENDER,
                Person.DEFAULT_PHONE, ticketType, height,
                Visitor.DEFAULT_ENTRY_GATE, Person.DEFAULT_PHONE);
        attraction.addVisitorToQueue(visitor);
    }

    private static void viewAttractionDetails(Scanner scanner, ThemePark park) {
        Attraction attraction = pickAttractionFromKeyboard(scanner, park);
        if (attraction == null) {
            return;
        }
        System.out.print(attraction);
        System.out.println(Display.LINE);
        attraction.printQueue();
        System.out.println(Display.LINE);
        attraction.printHistory();
        System.out.println(Display.LINE);
        attraction.printHistorySortedByAge();
        System.out.println(Display.LINE);
        attraction.printHistorySorted(new VisitorComparator(), "Sorted by Name & Ticket Type");
    }

    private static void runCycleFromKeyboard(Scanner scanner, ThemePark park, List<Staff> staffList) {
        Attraction attraction = pickAttractionFromKeyboard(scanner, park);
        if (attraction == null) {
            return;
        }
        if (attraction.getOperator() == null && !staffList.isEmpty()) {
            System.out.println("[NOTICE] Attraction has no operator. Assigning "
                    + staffList.get(0).getName() + "...");
            attraction.assignOperator(staffList.get(0));
        }
        attraction.runOneCycle();
    }

    private static void inspectFromKeyboard(Scanner scanner, ThemePark park,
                                            List<Staff> staffList, List<Toilet> toilets) {
        if (staffList.isEmpty()) {
            System.out.println("[WARNING] Register a staff member first.");
            return;
        }
        Staff inspector = staffList.get(0);
        System.out.println("  1. Inspect a Ride");
        System.out.println("  2. Inspect a Toilet");
        int typeChoice = readInt(scanner, "Select target type (1-2): ", 1, 2);

        Inspectable target = null;
        if (typeChoice == 1) {
            Attraction attr = pickAttractionFromKeyboard(scanner, park);
            if (attr instanceof Inspectable) {
                target = (Inspectable) attr;
            } else {
                System.out.println("[WARNING] Shows do not implement Inspectable.");
                return;
            }
        } else if (!toilets.isEmpty()) {
            target = toilets.get(0);
        }

        if (target == null) {
            return;
        }
        String notes = readText(scanner, "Enter inspection notes: ");
        int passFlag = readInt(scanner, "Did it pass inspection? (1 = Yes, 0 = No): ", 0, 1);
        inspector.performInspection(target, notes, passFlag == 1);
    }

    private static void saveFromKeyboard(Scanner scanner, ThemePark park) {
        String filename = readText(scanner, "Enter backup filename (e.g. park_backup.txt): ");
        try {
            ParkIO.save(park, new File(filename));
        } catch (IOException e) {
            System.out.println("[ERROR] Could not save file: " + e.getMessage());
        }
    }

    private static ThemePark loadFromKeyboard(Scanner scanner, ThemePark currentPark) {
        String filename = readText(scanner, "Enter backup filename to load: ");
        try {
            return ParkIO.load(new File(filename));
        } catch (ParkLoadException e) {
            System.out.println("[ERROR] Load failed: " + e.getMessage());
            System.out.println("[INFO] Keeping current park '" + currentPark.getParkName() + "'.");
            return currentPark;
        }
    }

    private static Attraction pickAttractionFromKeyboard(Scanner scanner, ThemePark park) {
        if (park.getAttractions().isEmpty()) {
            System.out.println("[WARNING] No attractions registered in this park.");
            return null;
        }
        System.out.println("  Available attractions:");
        for (Attraction a : park.getAttractions().values()) {
            System.out.println("    - " + a.getAttractionId() + ": " + a.getName()
                    + " (" + a.getAttractionType() + ")");
        }
        String id = readText(scanner, "Enter Attraction ID: ");
        return park.findAttractionById(id);
    }

    // ------------------------------------------------------------------
    // Menu & Scanner Validation Helpers (hasNextInt + String checks)
    // ------------------------------------------------------------------

    private static void displayMainMenu(ThemePark park) {
        System.out.println();
        Display.header("THEME PARK MANAGEMENT SYSTEM - MAIN MENU");
        System.out.println("  Active Interactive Park : " + park.getParkName()
                + " (" + park.getAttractions().size() + " attractions)");
        System.out.println(Display.LINE);
        System.out.println("  1. Part 1 - Run test1 (Staff, Visitors & Age Ordering)");
        System.out.println("  2. Part 2 - Run test2 (Attractions, Toilet & Inspectable)");
        System.out.println("  3. Part 3 - Run test3 (Waiting Line FIFO Queue)");
        System.out.println("  4. Part 4 - Run test4 (Visit History & Dual Sorting)");
        System.out.println("  5. Part 5 - Run test5 (Operating Rides & Shows in Cycles)");
        System.out.println("  6. Part 6 - Run test6 (ThemePark Lookup & Distinct Visitors)");
        System.out.println("  7. Part 7 - Run test7 (Backup, Restore & Fault Tolerance)");
        System.out.println("  8. Part 8 - Run test8 (Concurrent Attractions & Thread Pool)");
        System.out.println("  9. Run ALL tests (test1 to test8)");
        System.out.println(" 10. Interactive Park Management (Keyboard Input)");
        System.out.println("  0. Exit");
        System.out.println(Display.DOUBLE_LINE);
    }

    /**
     * Reads a whole number within [min, max] using Scanner.hasNextInt() to
     * reject non-numeric keyboard input safely without crashing.
     */
    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                scanner.nextLine(); // clear trailing newline after nextInt()
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("[WARNING] Number must be between " + min + " and " + max + ".");
            } else {
                String invalid = scanner.nextLine().trim();
                System.out.println("[WARNING] '" + invalid + "' is not a valid whole number.");
            }
        }
    }

    /**
     * Reads a non-empty text line without commas or semicolons.
     */
    private static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("[WARNING] This field cannot be empty.");
            } else if (input.contains(",") || input.contains(";")) {
                System.out.println("[WARNING] Input cannot contain ',' or ';'.");
            } else {
                return input;
            }
        }
    }

    /**
     * Reads and immediately validates a digits-only ID from keyboard input.
     */
    private static String readNumericId(Scanner scanner, String prompt) {
        while (true) {
            String raw = readText(scanner, prompt);
            try {
                return Display.requireNumericId(raw, "ID");
            } catch (IllegalArgumentException e) {
                System.out.println("[WARNING] " + e.getMessage());
            }
        }
    }

    /**
     * Reads and immediately validates a Visitor ticket type from keyboard input.
     */
    private static String readTicketType(Scanner scanner, String prompt) {
        while (true) {
            String raw = readText(scanner, prompt);
            try {
                return Visitor.requireTicketType(raw);
            } catch (IllegalArgumentException e) {
                System.out.println("[WARNING] " + e.getMessage());
            }
        }
    }

    private static void printVisitorSummaryList(List<Visitor> visitors) {
        for (Visitor v : visitors) {
            System.out.println("    - ID " + v.getId() + " | " + v.getName()
                    + " | Age " + v.getAge() + " | " + v.getTicketType());
        }
    }

    private static ThemePark createInteractivePark() {
        ThemePark park = new ThemePark("Southern Cross Wonderland");
        Staff op = new Staff("1001", "Alice Morgan", 32, "Senior Operator");
        Ride r1 = new Ride("ATT-101", "Thunder Dragon", "Thrill Zone", 4, 3, "Roller Coaster", 130);
        Show s1 = new Show("ATT-201", "Pirate Cove Live", "Harbour Stage", 6, 20, "Lagoon", "Stunt", 8);
        r1.assignOperator(op);
        s1.assignOperator(op);
        park.registerAttraction(r1);
        park.registerAttraction(s1);
        return park;
    }

    private static List<Staff> createInteractiveStaff() {
        List<Staff> list = new ArrayList<>();
        list.add(new Staff("1001", "Alice Morgan", 32, "Senior Operator"));
        return list;
    }

    private static List<Toilet> createInteractiveToilets() {
        List<Toilet> list = new ArrayList<>();
        list.add(new Toilet("FAC-T1", "Main Plaza", 8, true));
        return list;
    }
}
