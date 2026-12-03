# Theme Park Attraction and Visitor Management System

A console-based Java application that models single-day operations for a theme park, covering staff and visitor management, rides and live shows, facility safety inspections, FIFO waiting lines, visit history tracking and sorting, park-wide analytics, file backup/restore, and concurrent attraction execution.

## Core Features

- **People Modelling**: `Person` abstract base class extended by `Staff` and `Visitor`, with numeric ID validation, role-specific attributes, ID-based equality, and natural ordering by age (`Comparable<Visitor>`).
- **Attractions & Capabilities**: Abstract `Attraction` base class extended by `Ride` and `Show`, alongside `Inspectable` implemented across both `Ride` and `Toilet`.
- **Waiting Line & Visit History**: FIFO waiting queue backed by `ArrayDeque`, visit history stored in `ArrayList` with `Iterator` traversal, membership lookup, and dual ordering (`Comparable` by age and `VisitorComparator` by name and ticket type).
- **Cycle Operation & Park Management**: Differentiated cycle rules (`Ride` requires an operator, open status, and waiting visitors; `Show` runs when staffed even with an empty queue), plus `ThemePark` for `HashMap` ID lookup and `HashSet` distinct visitor counting.
- **Persistence & Concurrency**: Tagged text backup/restore in `ParkIO` with checked `ParkLoadException` handling and `try-with-resources`, plus concurrent execution using `AttractionRunner` (`Runnable`), `ExecutorService`, and `ReentrantLock`.

## Project Structure

```text
.
|-- .gitignore
|-- README.md
+-- src/
    |-- Display.java
    |-- Person.java
    |-- Staff.java
    |-- Visitor.java
    |-- VisitorComparator.java
    |-- Inspectable.java
    |-- Attraction.java
    |-- Ride.java
    |-- Show.java
    |-- Toilet.java
    |-- ThemePark.java
    |-- ParkLoadException.java
    |-- ParkIO.java
    |-- AttractionRunner.java
    +-- AssignmentTwo.java
```

## Compile and Run

From the project root directory:

```bash
mkdir -p bin
javac -d bin src/*.java
java -cp bin AssignmentTwo
```

To execute all eight demonstration parts directly:

```bash
java -cp bin AssignmentTwo --all
```
