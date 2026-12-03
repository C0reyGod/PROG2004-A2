/*
 * File: Person.java
 * Abstract base class sharing common identity, contact and equality rules
 * for all people tracked by the theme park.
 */
import java.util.Objects;

/**
 * Abstract base class representing a person in the theme park system.
 * Captures shared numeric ID, demographic details, validation and equality.
 */
public abstract class Person {

    public static final int MIN_AGE = 1;
    public static final int MAX_AGE = 120;
    public static final String DEFAULT_GENDER = "Not specified";
    public static final String DEFAULT_PHONE = "0400000000";

    private static final String[] VALID_GENDERS = {"Male", "Female", "Other", DEFAULT_GENDER};

    private final String id;
    private String name;
    private int age;
    private String gender;
    private String phone;

    /**
     * Constructs a Person with full demographic validation.
     *
     * @param id     digits-only unique identifier
     * @param name   full name
     * @param age    age in years (1-120)
     * @param gender Male, Female, Other, or Not specified
     * @param phone  8-15 digit contact number
     */
    protected Person(String id, String name, int age, String gender, String phone) {
        this.id = Display.requireNumericId(id, "Person ID");
        this.name = Display.requireSafeText(name, "Name");
        this.age = Display.requireRange(age, MIN_AGE, MAX_AGE, "Age");
        this.gender = requireGender(gender);
        this.phone = Display.requirePhone(phone, "Phone");
    }

    /**
     * Overloaded constructor supplying default gender and contact phone.
     *
     * @param id   digits-only unique identifier
     * @param name full name
     * @param age  age in years
     */
    protected Person(String id, String name, int age) {
        this(id, name, age, DEFAULT_GENDER, DEFAULT_PHONE);
    }

    /**
     * Returns the role category label implemented by each concrete subclass.
     *
     * @return person category name
     */
    public abstract String getPersonType();

    // Validates gender case-insensitively and returns canonical capitalisation
    public static String requireGender(String gender) {
        String cleaned = Display.requireText(gender, "Gender");
        for (String valid : VALID_GENDERS) {
            if (valid.equalsIgnoreCase(cleaned)) {
                return valid;
            }
        }
        throw new IllegalArgumentException(
                "Gender must be Male, Female, Other, or Not specified: " + gender);
    }

    // Returns the immutable numeric ID
    public String getId() {
        return this.id;
    }

    // Returns the person's full name
    public String getName() {
        return this.name;
    }

    // Updates the person's name after delimiter-safe text validation
    public void setName(String name) {
        this.name = Display.requireSafeText(name, "Name");
    }

    // Returns the person's age in years
    public int getAge() {
        return this.age;
    }

    // Updates the person's age within valid bounds
    public void setAge(int age) {
        this.age = Display.requireRange(age, MIN_AGE, MAX_AGE, "Age");
    }

    // Returns the canonical gender label
    public String getGender() {
        return this.gender;
    }

    // Updates gender after validation
    public void setGender(String gender) {
        this.gender = requireGender(gender);
    }

    // Returns the contact phone number
    public String getPhone() {
        return this.phone;
    }

    // Updates contact phone after digit validation
    public void setPhone(String phone) {
        this.phone = Display.requirePhone(phone, "Phone");
    }

    // Formats all shared demographic fields using Display helpers
    @Override
    public String toString() {
        return Display.field("Person Type", getPersonType())
                + Display.field("ID", this.id)
                + Display.field("Name", this.name)
                + Display.field("Age", this.age)
                + Display.field("Gender", this.gender)
                + Display.field("Phone", this.phone);
    }

    // Two objects of the same Person subclass represent the same person if IDs match
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Person other = (Person) o;
        return Objects.equals(this.id, other.id);
    }

    // Consistent with equals(): hashes strictly on id
    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }
}
