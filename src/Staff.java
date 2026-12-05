/*
 * File: Staff.java
 * Models theme park staff who operate attractions and perform safety
 * inspections through the Inspectable contract.
 */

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

    /** Creates a staff member with full work and demographic details */
    public Staff(String id, String name, int age, String gender, String phone,
                 String role, String department, String shift, boolean inspectionCertified) {
        super(id, name, Display.requireRange(age, MIN_STAFF_AGE, MAX_STAFF_AGE, "Staff age"),
                gender, phone);
        this.role = Display.requireSafeText(role, "Role");
        this.department = Display.requireSafeText(department, "Department");
        this.shift = Display.requireSafeText(shift, "Shift");
        this.inspectionCertified = inspectionCertified;
    }

    /** Convenience constructor using default contact details, department, shift and certification */
    public Staff(String id, String name, int age, String role) {
        this(id, name, age, DEFAULT_GENDER, DEFAULT_PHONE,
                role, DEFAULT_DEPARTMENT, DEFAULT_SHIFT, DEFAULT_CERTIFIED);
    }

    /** Default constructor: placeholder ID, age 18, generic role and default work details */
    public Staff() {
        this(nextDefaultPersonId(), "New Staff", 18, "Staff");
    }

    /** Returns 'Staff' as the person type label */
    @Override
    public String getPersonType() {
        return "Staff";
    }

    /** Enforces the staff working-age bounds (16-80) whenever the age is updated */
    @Override
    public void setAge(int age) {
        super.setAge(Display.requireRange(age, MIN_STAFF_AGE, MAX_STAFF_AGE, "Staff age"));
    }

    /** Returns the job title */
    public String getRole() {
        return this.role;
    }

    /** Updates the job title after validation */
    public void setRole(String role) {
        this.role = Display.requireSafeText(role, "Role");
    }

    /** Returns the assigned park department */
    public String getDepartment() {
        return this.department;
    }

    /** Updates the assigned department after validation */
    public void setDepartment(String department) {
        this.department = Display.requireSafeText(department, "Department");
    }

    /** Returns the working shift label */
    public String getShift() {
        return this.shift;
    }

    /** Updates the working shift label after validation */
    public void setShift(String shift) {
        this.shift = Display.requireSafeText(shift, "Shift");
    }

    /** Returns true when certified to perform safety inspections */
    public boolean isInspectionCertified() {
        return this.inspectionCertified;
    }

    /** Records whether the staff member holds a current inspection certificate */
    public void setInspectionCertified(boolean inspectionCertified) {
        this.inspectionCertified = inspectionCertified;
    }

/**
     * Opens a safety inspection on any Inspectable item, closing it from
     * service while the inspection is under way.
     */
    public boolean startInspection(Inspectable target) {
        if (target == null) {
            throw new IllegalArgumentException("Inspectable target must not be null.");
        }
        if (!this.inspectionCertified) {
            Display.log("WARNING", getLabel() + " is not certified to inspect "
                    + target.getInspectableLabel() + ".");
            return false;
        }
        target.beginInspection(this);
        return true;
    }

    /** Finishes an ongoing inspection, recording the outcome and reopening the target if passed */
    public boolean finishInspection(Inspectable target, String outcome, boolean passed) {
        if (target == null) {
            throw new IllegalArgumentException("Inspectable target must not be null.");
        }
        if (!this.inspectionCertified) {
            Display.log("WARNING", getLabel() + " is not certified to finalise the inspection on "
                    + target.getInspectableLabel() + ".");
            return false;
        }
        target.completeInspection(this, outcome, passed);
        return true;
    }

    /** Performs a complete start-and-finish inspection in one call */
    public boolean performInspection(Inspectable target, String outcome, boolean passed) {
        return startInspection(target) && finishInspection(target, outcome, passed);
    }

    /** Appends the staff-specific fields to the shared Person summary */
    @Override
    public String toString() {
        return super.toString()
                + Display.field("Role", this.role)
                + Display.field("Department", this.department)
                + Display.field("Shift", this.shift)
                + Display.field("Inspection Cert.", this.inspectionCertified ? "Yes" : "No");
    }
}
