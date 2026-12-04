# Theme Park Attraction and Visitor Management System

A console-based Java application that simulates one day of operations at a
theme park. It manages staff and visitors, rides and shows, toilet facilities,
FIFO waiting lines, visit histories, park-wide reports, save/restore to a text
file, and concurrent operation on a thread pool. Every state change prints a
log line, so a full run can be followed from the console output.

## Features

- Staff and visitor records with ID, contact and role details, validation,
  ID-based equality and ordering by age
- Attraction hierarchy: abstract `Attraction` extended by `Ride` and `Show`,
  plus `Toilet` and the `Inspectable` inspection contract
- FIFO waiting line and visit history with membership lookup and two sort
  orders (age, and name plus ticket type)
- Park manager with fast ID lookup, registration-order listings, park-wide
  reports and a thread-safe visitor tally
- Save and restore to a text file, with corrupted-file handling
- Concurrent attraction operation on a thread pool
- Interactive console menus for every part, plus eight scripted
  demonstrations (`test1`-`test8`)

## How to compile and run

```
javac -d bin src/*.java
java -cp bin AssignmentTwo --all
```

`--all` runs the eight scripted demonstrations in order with no keyboard
input.

```
java -cp bin AssignmentTwo
```

Without arguments the program opens the interactive main menu on a
pre-populated starter park. Options 1-8 open the CRUD submenus for each part,
option 9 opens the test submenu that runs `test1`-`test8` individually, and
option 0 exits.

## Class overview

- `AssignmentTwo` - main method, test submenu and the eight part
  demonstrations (`test1`-`test8`)
- `ParkConsole` - interactive submenus for Parts 1-8, keyboard validation
  and the timed auto-CRUD worker
- `Person` (abstract) / `Staff` / `Visitor` - the park's people (Part 1)
- `Attraction` (abstract) / `Ride` / `Show`, plus `Toilet` and the
  `Inspectable` contract (Part 2)
- waiting line and visit history live in `Attraction` (Parts 3, 4, 5)
- `ThemePark` - registration, O(1) lookup by ID, park reports and the
  thread-safe park-wide tally; people lists come back in registration order
  (Parts 6, 8)
- `ParkIO` / `ParkLoadException` - save, load and corrupted-file handling
  (Part 7)
- `AttractionRunner` - Runnable task for the thread pool (Part 8)
- `VisitorComparator` - the second history ordering (Part 4)
- `RegistrationOrderComparator` - lists staff and visitors in the order they
  were registered (Part 1)
- `Display` - shared console formatting, logging and validation helpers

## Project structure

- `src/` - all seventeen source files (no package declaration); every class
  and method carries a Javadoc comment, logic is explained inline
- `README.md` - project overview and build instructions
