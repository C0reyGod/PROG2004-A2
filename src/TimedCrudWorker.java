/*
 * File: TimedCrudWorker.java
 * Runnable task that performs timed create, update, read and delete
 * operations on a guest visitor once per round, sleeping between rounds.
 */
/**
 * Background task for Part 8: every round registers a timed guest, adds them
 * to the first attraction's line, updates and reads back the record, then runs
 * a cycle or deletes the guest, so all four CRUD operations happen on a timer.
 */
public class TimedCrudWorker implements Runnable {

    private static int nextTimedId = 9001;

    private final ThemePark park;
    private final int rounds;
    private final int intervalMillis;

    /** Creates a worker bound to the park for a fixed number of timed rounds */
    public TimedCrudWorker(ThemePark park, int rounds, int intervalMillis) {
        this.park = park;
        this.rounds = rounds;
        this.intervalMillis = intervalMillis;
    }

    /** Each round performs create, update, read and delete on a timed guest */
    @Override
    public void run() {
        Display.log("TIMED", "Started auto-CRUD worker (" + this.rounds
                + " rounds, every " + this.intervalMillis + " ms).");
        for (int r = 1; r <= this.rounds; r++) {
            String tempId = "" + nextTimedId;
            nextTimedId++;
            // 1. Create a timed guest and 2. add them to the first attraction's line
            Visitor guest = new Visitor(tempId, "TimedGuest" + r, 20 + r, "Standard");
            this.park.registerVisitor(guest);
            Attraction first = this.park.getAttractions().isEmpty()
                    ? null : this.park.getAttractions().get(0);
            if (first != null) {
                first.addVisitorToQueue(guest);
            }
            // 3. Update the ticket type and 4. read the updated record back
            guest.setTicketType("VIP");
            Visitor readBack = this.park.findVisitorById(tempId);
            Display.log("TIMED", "Round " + r + " updated & read -> " + (readBack == null
                    ? "null" : readBack.getLabel() + " [" + readBack.getTicketType() + "]"));
            // 5. Run a cycle on odd rounds, or delete the timed guest on even rounds
            if (r % 2 == 1 && first != null) {
                int before = first.getHistorySize();
                first.runOneCycle();
                this.park.addServedToTally(first.getHistorySize() - before);
            } else {
                this.park.removeVisitor(tempId);
            }
            if (r < this.rounds) {
                try {
                    Thread.sleep(this.intervalMillis);
                } catch (InterruptedException e) {
                    Display.log("WARNING", "Timed auto-CRUD interrupted; stopping early.");
                    return;
                }
            }
        }
        Display.log("TIMED", "Auto-CRUD worker finished. Distinct served: "
                + this.park.getDistinctVisitors().size() + ", Tally: " + this.park.getTotalVisitorsServed());
    }
}
