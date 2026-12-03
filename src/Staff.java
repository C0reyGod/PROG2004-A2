/*
 * File: Staff.java
 * Models theme park staff members who operate attractions and perform safety
 * inspections through the Inspectable contract.
 */
import java.util.Objects;

/**
 * Represents a theme park staff member with role, department, shift and
 * safety-inspection certification details.
 */
public class Staff extends Person {

    public static final int MIN_STAFF_AGE = 16;
    public static final int MAX_STAFF_AGE = 80;
    public static final String DEFAULT_DEPARTMENT = "Park Operations";
    public static final String DEFAULT_SHIFT = "Full Day";
    public static final boolean DEFAULT_CERTIFIED = true;

    private String role;
    private String department;
    private String shift;
    private boolean inspectionCertified;

    /**
     * Creates a Staff member with full work and demographic details.
     *
     * @param id                  digits-only staff ID
     * @param name                staff full name
     * @param age                 staff age (16-80)
     * @param gender              gender label
     * @param phone               8-15 digit contact number
     * @param role                job title (e.g., "Ride Operator")
     * @param department          assigned department
     * @param shift               working shift (e.g., "Morning", "Full Day")
     * @param inspectionCertified true if certified to inspect Inspectable items
     */
    public Staff(String id, String name, int age, String gender, String phone,
                 String role, String department, String shift, boolean inspectionCertified) {
        super(id, name, Display.requireRange(age, MIN_STAFF_AGE, MAX_STAFF_AGE, "Staff age"),
                gender, phone);
        this.role = Display.requireSafeText(role, "Role");
        this.department = Display.requireSafeText(department, "Department");
        this.shift = Display.requireSafeText(shift, "Shift");
        this.inspectionCertified = inspectionCertified;
    }

    /**
     * Overloaded constructor using default contact, department, shift and
     * inspection certification.
     *
     * @param id   digits-only staff ID
     * @param name staff full name
     * @param age  staff age (16-80)
     * @param role job title
     */
    public Staff(String id, String name, int age, String role) {
        this(id, name, age, DEFAULT_GENDER, DEFAULT_PHONE,
                role, DEFAULT_DEPARTMENT, DEFAULT_SHIFT, DEFAULT_CERTIFIED);
    }

    @Override
    public String getPersonType() {
        return "Staff";
    }

    // Enforces staff working-age bounds when updating age
    @Override
    public void setAge(int age) {
        super.setAge(Display.requireRange(age, MIN_STAFF_AGE, MAX_STAFF_AGE, "Staff age"));
    }

    // Returns the job title
    public String getRole() {
        return this.role;
    }

    // Updates the job title after validation
    public void setRole(String role) {
        this.role = Display.requireSafeText(role, "Role");
    }

    // Returns the assigned park department
    public String getDepartment() {
        return this.department;
    }

    // Updates the assigned department after validation
    public void setDepartment(String department) {
        this.department = Display.requireSafeText(department, "Department");
    }

    // Returns the shift label
    public String getShift() {
        return this.shift;
    }

    // Updates the shift label after validation
    public void setShift(String shift) {
        this.shift = Display.requireSafeText(shift, "Shift");
    }

    // Returns true if certified to perform safety inspections
    public boolean isInspectionCertified() {
        return this.inspectionCertified;
    }

    // Updates safety-inspection certification status
    public void setInspectionCertified(boolean inspectionCertified) {
        this.inspectionCertified = inspectionCertified;
    }

    /**
     * Opens a safety inspection on any Inspectable item, closing it from service
     * while the inspection is underway.
     *
     * @param target any Inspectable ride or facility
     * @return true if the inspection started, false if staff lacks certification
     */
    public boolean startInspection(Inspectable target) {
        Objects.requireNonNull(target, "Inspectable target must not be null.");
        if (!this.inspectionCertified) {
            System.out.println("[WARNING] " + getName() + " is not certified to inspect "
                    + target.getInspectableLabel() + ".");
            return false;
        }
        target.beginInspection(this);
        return true;
    }

    /**
     * Finishes an ongoing inspection, recording the outcome and reopening the
     * target when passed.
     *
     * @param target  Inspectable item being inspected
     * @param outcome concise inspection outcome note
     * @param passed  true if safe to reopen
     * @return true if recorded, false if staff lacks certification
     */
    public boolean finishInspection(Inspectable target, String outcome, boolean passed) {
        Objects.requireNonNull(target, "Inspectable target must not be null.");
        if (!this.inspectionCertified) {
            System.out.println("[WARNING] " + getName() + " is not certified to finalise inspection on "
                    + target.getInspectableLabel() + ".");
            return false;
        }
        target.completeInspection(this, outcome, passed);
        return true;
    }

    /**
     * Convenience method performing a full start-and-finish inspection cycle on
     * any Inspectable object.
     *
     * @param target  any Inspectable ride or facility
     * @param outcome concise inspection outcome note
     * @param passed  true if passed and reopened
     * @return true if completed, false if staff lacks certification
     */
    public boolean performInspection(Inspectable target, String outcome, boolean passed) {
        if (!startInspection(target)) {
            return false;
        }
        return finishInspection(target, outcome, passed);
    }

    // Appends staff-specific fields to the shared Person summary
    @Override
    public String toString() {
        return super.toString()
                + Display.field("Role", this.role)
                + Display.field("Department", this.department)
                + Display.field("Shift", this.shift)
                + Display.field("Inspection Cert.", this.inspectionCertified ? "Yes" : "No");
    }
}
