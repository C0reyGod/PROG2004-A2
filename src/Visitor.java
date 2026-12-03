/*
 * File: Visitor.java
 * Models theme park visitors with ticket, height, emergency contact details,
 * identity equality and natural ordering by age.
 */
import java.util.Objects;

/**
 * Represents a theme park visitor. Supports natural ordering by age via
 * Comparable&lt;Visitor&gt; and ID-based equality inherited from Person.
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

    /**
     * Creates a Visitor with complete personal and admission attributes.
     *
     * @param id               digits-only visitor ID
     * @param name             visitor full name
     * @param age              visitor age (1-120)
     * @param gender           gender label
     * @param phone            8-15 digit phone number
     * @param ticketType       Standard, VIP, Child, or Senior
     * @param heightCm         height in centimetres (50-250)
     * @param entryGate        park gate used on entry
     * @param emergencyContact emergency phone or contact note
     */
    public Visitor(String id, String name, int age, String gender, String phone,
                   String ticketType, int heightCm, String entryGate, String emergencyContact) {
        super(id, name, age, gender, phone);
        this.ticketType = requireTicketType(ticketType);
        this.heightCm = Display.requireRange(heightCm, MIN_HEIGHT_CM, MAX_HEIGHT_CM, "Height (cm)");
        this.entryGate = Display.requireSafeText(entryGate, "Entry gate");
        this.emergencyContact = Display.requireSafeText(emergencyContact, "Emergency contact");
    }

    /**
     * Overloaded constructor supplying default demographic and gate fields.
     *
     * @param id         digits-only visitor ID
     * @param name       visitor full name
     * @param age        visitor age
     * @param ticketType admission ticket category
     */
    public Visitor(String id, String name, int age, String ticketType) {
        this(id, name, age, DEFAULT_GENDER, DEFAULT_PHONE,
                ticketType, DEFAULT_HEIGHT_CM, DEFAULT_ENTRY_GATE, DEFAULT_PHONE);
    }

    /**
     * Minimal constructor defaulting ticket type to Standard.
     *
     * @param id   digits-only visitor ID
     * @param name visitor full name
     * @param age  visitor age
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    // Validates ticket type case-insensitively and returns canonical label
    public static String requireTicketType(String ticketType) {
        String cleaned = Display.requireText(ticketType, "Ticket type");
        for (String valid : VALID_TICKET_TYPES) {
            if (valid.equalsIgnoreCase(cleaned)) {
                return valid;
            }
        }
        throw new IllegalArgumentException(
                "Ticket type must be Standard, VIP, Child, or Senior: " + ticketType);
    }

    @Override
    public String getPersonType() {
        return "Visitor";
    }

    // Returns the ticket type
    public String getTicketType() {
        return this.ticketType;
    }

    // Updates ticket type after validation
    public void setTicketType(String ticketType) {
        this.ticketType = requireTicketType(ticketType);
    }

    // Returns height in centimetres
    public int getHeightCm() {
        return this.heightCm;
    }

    // Updates height within 50-250 cm bounds
    public void setHeightCm(int heightCm) {
        this.heightCm = Display.requireRange(heightCm, MIN_HEIGHT_CM, MAX_HEIGHT_CM, "Height (cm)");
    }

    // Returns the park entry gate
    public String getEntryGate() {
        return this.entryGate;
    }

    // Updates entry gate after validation
    public void setEntryGate(String entryGate) {
        this.entryGate = Display.requireSafeText(entryGate, "Entry gate");
    }

    // Returns emergency contact details
    public String getEmergencyContact() {
        return this.emergencyContact;
    }

    // Updates emergency contact after validation
    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = Display.requireSafeText(emergencyContact, "Emergency contact");
    }

    /**
     * Natural ordering of visitors by age ascending, with numeric ID as a
     * deterministic tie-breaker when ages match.
     *
     * @param other another visitor to compare against
     * @return negative, zero, or positive integer per Comparable contract
     */
    @Override
    public int compareTo(Visitor other) {
        Objects.requireNonNull(other, "Visitor to compare must not be null.");
        int ageDiff = Integer.compare(this.getAge(), other.getAge());
        if (ageDiff != 0) {
            return ageDiff;
        }
        return this.getId().compareTo(other.getId());
    }

    // Appends visitor-specific attributes to the shared Person summary
    @Override
    public String toString() {
        return super.toString()
                + Display.field("Ticket Type", this.ticketType)
                + Display.field("Height (cm)", this.heightCm)
                + Display.field("Entry Gate", this.entryGate)
                + Display.field("Emergency Contact", this.emergencyContact);
    }
}
