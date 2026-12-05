/*
 * File: Person.java
 * Abstract base class sharing identity, contact details and equality rules
 * for every kind of person tracked by the theme park.
 */
import java.util.Objects;

/**
 * Abstract base class representing a person in the theme park system.
 * Holds the shared numeric ID, demographic details, registration order,
 * validation and equality.
 */
public abstract class Person {

    public static final int MIN_AGE = 1;
    public static final int MAX_AGE = 120;
    public static final String DEFAULT_GENDER = "Not specified";
    public static final String DEFAULT_PHONE = "0400000000";

    private static final String[] VALID_GENDERS = {"Male", "Female", "Other", DEFAULT_GENDER};

    // Shared sequence counter: every Person created gets the next registration number
    private static int nextRegistrationNumber = 1;

    // Counter for placeholder IDs handed out by the default constructors of Staff and Visitor
    private static int nextDefaultId = 8000;

    private final String id;
    private final int registrationNumber;
    private String name;
    private int age;
    private String gender;
    private String phone;

    /** Validates every field on creation so an invalid Person can never exist */
    protected Person(String id, String name, int age, String gender, String phone) {
        this.id = Display.requireNumericId(id, "Person ID");
        this.registrationNumber = nextRegistrationNumber++;
        this.name = Display.requireSafeText(name, "Name");
        this.age = Display.requireRange(age, MIN_AGE, MAX_AGE, "Age");
        this.gender = requireGender(gender);
        this.phone = Display.requirePhone(phone, "Phone");
    }

    /** Convenience constructor using the default gender and contact phone */
    protected Person(String id, String name, int age) {
        this(id, name, age, DEFAULT_GENDER, DEFAULT_PHONE);
    }

    /** Returns the category label ("Staff" or "Visitor") of the concrete subclass */
    public abstract String getPersonType();

    /** Validates gender case-insensitively and returns the canonical spelling */
    public static String requireGender(String gender) {
        return Display.requireOption(gender, VALID_GENDERS, "Gender");
    }

    /** Returns a fresh numeric ID for people created through a default constructor */
    protected static String nextDefaultPersonId() {
        nextDefaultId++;
        return "" + nextDefaultId;
    }

    /** Returns the immutable numeric ID (no setter: the ID identifies the person) */
    public String getId() {
        return this.id;
    }

    /** Returns the sequence number assigned on creation; lower means registered earlier */
    public int getRegistrationNumber() {
        return this.registrationNumber;
    }

    /** Returns a short log label such as "Alice Morgan (ID 1001)" */
    public String getLabel() {
        return this.name + " (ID " + this.id + ")";
    }

    /** Returns the full name */
    public String getName() {
        return this.name;
    }

    /** Updates the full name after validation */
    public void setName(String name) {
        this.name = Display.requireSafeText(name, "Name");
    }

    /** Returns the age in years */
    public int getAge() {
        return this.age;
    }

    /** Updates the age after validating the 1-120 range */
    public void setAge(int age) {
        this.age = Display.requireRange(age, MIN_AGE, MAX_AGE, "Age");
    }

    /** Returns the canonical gender label */
    public String getGender() {
        return this.gender;
    }

    /** Updates the gender after validating it against the accepted labels */
    public void setGender(String gender) {
        this.gender = requireGender(gender);
    }

    /** Returns the contact phone number */
    public String getPhone() {
        return this.phone;
    }

    /** Updates the contact phone after validating 8-15 digits */
    public void setPhone(String phone) {
        this.phone = Display.requirePhone(phone, "Phone");
    }

    /** Formats the shared demographic fields using Display helpers */
    @Override
    public String toString() {
        return Display.field("Person Type", getPersonType())
                + Display.field("ID", this.id)
                + Display.field("Name", this.name)
                + Display.field("Age", this.age)
                + Display.field("Gender", this.gender)
                + Display.field("Phone", this.phone);
    }

    /** Two people of the same subclass are the same person when their IDs match */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return this.id.equals(((Person) o).id);
    }

    /** Consistent with equals(): hashes on the ID only */
    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }
}
