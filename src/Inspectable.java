/*
 * File: Inspectable.java
 * Capability contract for any ride or park facility that undergoes safety
 * inspections by staff and must close until inspection completes.
 */

/**
 * Contract for inspectable park assets (such as rides and toilets).
 * Deliberately excludes attraction-operating methods so non-attraction
 * facilities can implement this contract cleanly.
 */
public interface Inspectable {

    /**
     * Returns a concise label identifying this inspectable asset.
     *
     * @return readable asset name and ID
     */
    String getInspectableLabel();

    /**
     * Reports whether this asset is currently closed for an inspection.
     *
     * @return true if closed for inspection
     */
    boolean isClosedForInspection();

    /**
     * Begins an inspection and closes the asset until the inspection finishes.
     *
     * @param inspector staff member conducting the inspection
     */
    void beginInspection(Staff inspector);

    /**
     * Completes an inspection, records its outcome, and reopens if passed.
     *
     * @param inspector staff member completing the inspection
     * @param outcome   short description of the inspection findings
     * @param passed    true if safe to reopen, false if it must stay closed
     */
    void completeInspection(Staff inspector, String outcome, boolean passed);

    /**
     * Returns the last recorded inspection outcome summary.
     *
     * @return outcome description
     */
    String getLastInspectionOutcome();

    /**
     * Returns a formatted summary of the current open/closed status and outcome.
     *
     * @return current inspection status string
     */
    String getInspectionStatus();
}
