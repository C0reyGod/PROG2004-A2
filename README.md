# Theme Park Attraction and Visitor Management System

A console-based Java application that simulates a day of theme park operations.
It covers staff and visitor management, rides and live shows, facility
inspections, FIFO waiting lines, visit history, park-wide reporting, file
backup and restore, and concurrent operation on a thread pool. Every state
change prints a tagged log line, so a full run can be followed from the
console output.

## Features

- **People management** - `Person` abstract base class extended by `Staff` and
  `Visitor`, with numeric ID, contact and role validation, ID-based equality,
  registration-order listing and age-based ordering.
- **Attractions and facilities** - abstract `Attraction` extended by `Ride`
  and `Show`; `Toilet` sits outside the hierarchy, and both `Ride` and
  `Toilet` implement the `Inspectable` inspection contract.
- **Waiting line and visit history** - FIFO queue backed by `ArrayDeque`,
  history stored in an `ArrayList`, membership checks, iterator removal and
  two sort orders (age; name plus ticket type).
- **Cycle rules** - rides run only when staffed, open and with visitors
  waiting, while shows run whenever an operator is assigned, even to an empty
  house.
- **Park management** - `ThemePark` provides O(1) ID lookup through `HashMap`,
  registration-order listings, seat-count and distinct-visitor reports, and a
  thread-safe park-wide tally.
- **Persistence** - `ParkIO` saves and restores the whole park as a tagged
  text file and reports line-level problems through `ParkLoadException`.
- **Concurrency** - `AttractionRunner` and `TimedCrudWorker` run on a thread
  pool, with a synchronized total of served visitors.
- **Interactive console** - `ParkConsole` provides keyboard-validated CRUD
  submenus for every part, collecting complete staff, visitor, ride, show and
  toilet details alongside the scripted demonstrations.

## How to compile and run

```
javac -d bin src/*.java
java -cp bin AssignmentTwo --all
```

`--all` runs the eight scripted demonstrations (`test1`-`test8`) in order with
no keyboard input.

```
java -cp bin AssignmentTwo
```

Without arguments the program opens the interactive main menu on a
pre-populated starter park. Options 1-8 open the CRUD submenus for each part,
option 9 opens the test submenu that runs `test1`-`test8` individually, and
option 0 exits.

## Class overview

- `AssignmentTwo` - entry point, `--all` mode, test submenu and the eight
  demonstrations
- `ParkConsole` - interactive CRUD submenus for Parts 1-8 with keyboard
  validation
- `TimedCrudWorker` - timed create, update, read and delete task for Part 8
- `Person` (abstract), `Staff`, `Visitor` - the park's people (Part 1)
- `Attraction` (abstract), `Ride`, `Show`, `Toilet`, `Inspectable` -
  attractions and facilities (Part 2)
- waiting line and visit history live in `Attraction` (Parts 3, 4, 5)
- `ThemePark` - registration, lookup, reports and the shared tally
  (Parts 6, 8)
- `ParkIO`, `ParkLoadException` - save, load and corrupted-file handling
  (Part 7)
- `AttractionRunner` - concurrent cycle runner (Part 8)
- `VisitorComparator`, `RegistrationOrderComparator` - alternative orderings
- `Display` - console formatting, logging and validation helpers

## Project structure

- `src/` - all eighteen source files (no package declaration); every class and
  method carries a Javadoc comment, logic is explained inline
- `README.md` - project overview and build instructions
- `.gitignore` - ignores build output, class files and runtime backup files
