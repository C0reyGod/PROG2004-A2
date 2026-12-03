/*
 * File: VisitorComparator.java
 * Alternative Comparator ordering visitors independently of age.
 */
import java.util.Comparator;
import java.util.Objects;

/**
 * Compares two visitors by name (case-insensitive) and then by ticket type
 * (case-insensitive), using ID only as a final deterministic tie-breaker.
 */
public class VisitorComparator implements Comparator<Visitor> {

    @Override
    public int compare(Visitor first, Visitor second) {
        Objects.requireNonNull(first, "First visitor must not be null.");
        Objects.requireNonNull(second, "Second visitor must not be null.");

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
