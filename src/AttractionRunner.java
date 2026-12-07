/*
 * File: AttractionRunner.java
 * Runnable task that runs one attraction's cycles concurrently and adds the
 * visitors it serves to the shared ThemePark tally.
 */
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Encapsulates the concurrent execution of an attraction's cycles through
 * Runnable, so attraction subclasses stay free to extend Attraction.
 */
public class AttractionRunner implements Runnable {

    private final Attraction attraction;
    private final ThemePark park;
    private final int cyclesToRun;
    private final long delayMillis;

    /** Creates a worker task; delayMillis is the pause between cycles (0 or more) */
    public AttractionRunner(Attraction attraction, ThemePark park, int cyclesToRun, long delayMillis) {
        Objects.requireNonNull(attraction, "Attraction must not be null.");
        Objects.requireNonNull(park, "Park must not be null.");
        if (delayMillis < 0) {
            throw new IllegalArgumentException("Delay cannot be negative: " + delayMillis);
        }
        this.attraction = attraction;
        this.park = park;
        this.cyclesToRun = Display.requireRange(cyclesToRun, 1, 100, "Cycles to run");
        this.delayMillis = delayMillis;
    }

    /** Runs the attraction for the requested cycles, adding each served delta to the park tally */
    @Override
    public void run() {
        String thread = Thread.currentThread().getName();
        Display.log("THREAD " + thread, "Starting " + this.cyclesToRun
                + " cycle(s) for " + this.attraction.getName() + ".");
        for (int i = 0; i < this.cyclesToRun; i++) {
            int served = runAndMeasureDelta();
            if (served > 0) {
                this.park.addServedToTally(served);
            }
            if (this.delayMillis > 0 && i < this.cyclesToRun - 1) {
                try {
                    Thread.sleep(this.delayMillis);
                } catch (InterruptedException e) {
                    Display.log("WARNING", "Thread " + thread + " was interrupted; stopping early.");
                    return;
                }
            }
        }
        Display.log("THREAD " + thread, "Finished " + this.attraction.getName()
                + ". Park tally so far: " + this.park.getTotalVisitorsServed());
    }

    /** Runs one cycle while holding the attraction's monitor so the served delta is exact */
    private int runAndMeasureDelta() {
        synchronized (this.attraction) {
            int before = this.attraction.getHistorySize();
            this.attraction.runOneCycle();
            return this.attraction.getHistorySize() - before;
        }
    }

    /** Shuts the pool down and waits (up to 15 s) for every runner to finish */
    public static void awaitPool(ExecutorService pool) {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(15, TimeUnit.SECONDS)) {
                Display.log("WARNING", "Tasks timed out; forcing shutdown.");
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            Display.log("WARNING", "Interrupted while waiting for the attraction tasks.");
        }
    }
}
