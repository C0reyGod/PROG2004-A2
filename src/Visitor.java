/*
 * File: Visitor.java
 * Models theme park visitors with ticket, height and emergency contact
 * details, ID-based equality and natural ordering by age.
 */
import java.util.Objects;

/**
 * Represents a theme park visitor. Orders naturally by age through
 * Comparable&lt;Visitor&gt; and inherits ID-based equality from Person.
 */
public class Visitor extends Person implements Comparable<Visitor> {

    public static final int MIN_HEIGHT_CM = 50;
    public static final int MAX_HEIGHT_CM = 250;
    public static final String DEFAULT_TICKET_TYPE = "Standard";
    public static final int DEFAULT_HEIGHT_CM = 165;
    public static final String DEFAULT_ENTRY_GATE = "Main Gate";

    private static final String[] VALID_TICKET_TYPES = {"Standard", "VIP", "Child", "Senior"};

    private String ticketType;
    private int heightCm;
    private String entryGate;
    private String emergencyContact;

    /** Creates a visitor with complete personal and admission attributes */
    public Visitor(String id, String name, int age, String gender, String phone,
                   String ticketType, int heightCm, String entryGate, String emergencyContact) {
        super(id, name, age, gender, phone);
        this.ticketType = requireTicketType(ticketType);
        this.heightCm = Display.requireRange(heightCm, MIN_HEIGHT_CM, MAX_HEIGHT_CM, "Height (cm)");
        this.entryGate = Display.requireSafeText(entryGate, "Entry gate");
        this.emergencyContact = Display.requireSafeText(emergencyContact, "Emergency contact");
    }

    /** Convenience constructor using default demographic and gate details */
    public Visitor(String id, String name, int age, String ticketType) {
        this(id, name, age, DEFAULT_GENDER, DEFAULT_PHONE,
                ticketType, DEFAULT_HEIGHT_CM, DEFAULT_ENTRY_GATE, DEFAULT_PHONE);
    }

    /** Minimal constructor that also defaults the ticket type to Standard */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    /** Default constructor: placeholder ID, age 18 and a Standard ticket */
    public Visitor() {
        this(nextDefaultPersonId(), "New Visitor", 18);
    }

    /** Returns 'Visitor' as the person type label */
    @Override
    public String getPersonType() {
        return "Visitor";
    }

    /** Validates ticket type case-insensitively and returns the canonical spelling */
    public static String requireTicketType(String ticketType) {
        return Display.requireOption(ticketType, VALID_TICKET_TYPES, "Ticket type");
    }

    /** Returns the admission ticket type */
    public String getTicketType() {
        return this.ticketType;
    }

    /** Updates the ticket type after validation */
    public void setTicketType(String ticketType) {
        this.ticketType = requireTicketType(ticketType);
    }

    /** Returns the height in centimetres */
    public int getHeightCm() {
        return this.heightCm;
    }

    /** Updates the height after validating the 50-250 cm range */
    public void setHeightCm(int heightCm) {
        this.heightCm = Display.requireRange(heightCm, MIN_HEIGHT_CM, MAX_HEIGHT_CM, "Height (cm)");
    }

    /** Returns the park gate used on entry */
    public String getEntryGate() {
        return this.entryGate;
    }

    /** Updates the entry gate after validation */
    public void setEntryGate(String entryGate) {
        this.entryGate = Display.requireSafeText(entryGate, "Entry gate");
    }

    /** Returns the emergency contact details */
    public String getEmergencyContact() {
        return this.emergencyContact;
    }

    /** Updates the emergency contact details after validation */
    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = Display.requireSafeText(emergencyContact, "Emergency contact");
    }

    /**
     * Natural ordering by age ascending; the numeric ID breaks ties so
     * visitors of the same age always sort in a deterministic order.
     */
    @Override
    public int compareTo(Visitor other) {
        int ageDifference = this.getAge() - other.getAge();
        if (ageDifference != 0) {
            return ageDifference;
        }
        return this.getId().compareTo(other.getId());
    }

    /** Appends the visitor-specific fields to the shared Person summary */
    @Override
    public String toString() {
        return super.toString()
                + Display.field("Ticket Type", this.ticketType)
                + Display.field("Height (cm)", this.heightCm)
                + Display.field("Entry Gate", this.entryGate)
                + Display.field("Emergency Contact", this.emergencyContact);
    }
}
