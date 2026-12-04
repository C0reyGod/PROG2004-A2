/*
 * File: Inspectable.java
 * Capability contract for any ride or park facility that staff must be able
 * to inspect and close until the inspection is finished.
 */

/**
 * Contract for inspectable park assets such as rides and toilets. Shares no
 * inheritance with Attraction, so unrelated facilities can honour it as well.
 */
public interface Inspectable {

    /** Returns a concise label identifying this inspectable asset. */
    String getInspectableLabel();

    /** Reports whether this asset is currently closed for an inspection. */
    boolean isClosedForInspection();

    /** Begins an inspection and closes the asset until the inspection finishes. */
    void beginInspection(Staff inspector);

    /** Records the outcome; reopens the asset when passed, keeps it closed otherwise. */
    void completeInspection(Staff inspector, String outcome, boolean passed);

    /** Returns the last recorded inspection outcome summary. */
    String getLastInspectionOutcome();

    /** Returns a formatted summary of the open/closed status and the last outcome. */
    String getInspectionStatus();
}
