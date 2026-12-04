/*
 * File: RegistrationOrderComparator.java
 * Orders people by the sequence number they received when first registered,
 * so park directories can be listed in arrival order instead of HashMap order.
 */
import java.util.Comparator;

/**
 * Compares any Person by registration number ascending. Works for both the
 * staff and visitor directories because the counter is shared in Person.
 */
public class RegistrationOrderComparator implements Comparator<Person> {

    /** Orders by registration number; lower numbers were registered earlier */
    @Override
    public int compare(Person first, Person second) {
        return first.getRegistrationNumber() - second.getRegistrationNumber();
    }
}
