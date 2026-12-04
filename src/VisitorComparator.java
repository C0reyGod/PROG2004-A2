/*
 * File: VisitorComparator.java
 * Alternative Comparator ordering visitors independently of their age.
 */
import java.util.Comparator;

/**
 * Compares visitors by name (case-insensitive), then ticket type
 * (case-insensitive), using the ID only as a final tie-breaker.
 */
public class VisitorComparator implements Comparator<Visitor> {

    /** Orders by name, then ticket type, then ID as the final tie-breaker */
    @Override
    public int compare(Visitor first, Visitor second) {
        int nameOrder = first.getName().compareToIgnoreCase(second.getName());
        if (nameOrder != 0) {
            return nameOrder;
        }
        int ticketOrder = first.getTicketType().compareToIgnoreCase(second.getTicketType());
        if (ticketOrder != 0) {
            return ticketOrder;
        }
        return first.getId().compareTo(second.getId());
    }
}
