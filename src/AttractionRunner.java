/*
 * File: AttractionRunner.java
 * Runnable task executing cycles for one attraction concurrently and updating
 * the shared ThemePark visitor tally.
 */
import java.util.Objects;

/**
 * Encapsulates concurrent execution of an Attraction's cycles via Runnable so
 * Attraction subclasses remain free to extend Attraction rather than Thread.
 */
public class AttractionRunner implements Runnable {

    public static final int DEFAULT_DELAY_MS = 120;

    private final Attraction attraction;
    private final ThemePark park;
    private final int cyclesToRun;
    private final long delayMillis;

    /**
     * Creates a concurrent worker task for an attraction.
     *
     * @param attraction  attraction to operate
     * @param park        shared ThemePark tally owner
     * @param cyclesToRun number of cycles to attempt (>= 1)
     * @param delayMillis pause in ms between cycles (>= 0)
     */
    public AttractionRunner(Attraction attraction, ThemePark park,
                            int cyclesToRun, long delayMillis) {
        this.attraction = Objects.requireNonNull(attraction, "Attraction must not be null.");
        this.park = Objects.requireNonNull(park, "ThemePark must not be null.");
        this.cyclesToRun = Display.requireRange(cyclesToRun, 1, 100, "Cycles to run");
        if (delayMillis < 0) {
            throw new IllegalArgumentException("Delay milliseconds cannot be negative: " + delayMillis);
        }
        this.delayMillis = delayMillis;
    }

    /**
     * Overloaded constructor using the default 120 ms inter-cycle delay.
     *
     * @param attraction  attraction to operate
     * @param park        shared ThemePark tally owner
     * @param cyclesToRun number of cycles to attempt
     */
    public AttractionRunner(Attraction attraction, ThemePark park, int cyclesToRun) {
        this(attraction, park, cyclesToRun, DEFAULT_DELAY_MS);
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        System.out.println("[THREAD " + threadName + "] Starting " + this.cyclesToRun
                + " cycle(s) for " + this.attraction.getName() + ".");

        for (int i = 0; i < this.cyclesToRun; i++) {
            int servedDelta = runAndMeasureDelta();
            if (servedDelta > 0) {
                this.park.addServedToTally(servedDelta);
            }
            if (this.delayMillis > 0 && i < this.cyclesToRun - 1) {
                try {
                    Thread.sleep(this.delayMillis);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("[WARNING] Thread " + threadName + " interrupted.");
                    return;
                }
            }
        }

        System.out.println("[THREAD " + threadName + "] Finished " + this.attraction.getName()
                + ". Park tally so far: " + this.park.getTotalVisitorsServed());
    }

    // Runs one cycle atomically against the attraction to measure exact served delta
    private int runAndMeasureDelta() {
        synchronized (this.attraction) {
            int before = this.attraction.getHistorySize();
            this.attraction.runOneCycle();
            return this.attraction.getHistorySize() - before;
        }
    }
}
