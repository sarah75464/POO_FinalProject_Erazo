package domain;

import java.io.Serializable;

/**
 * Represents a supplier or publisher providing video games to the store.
 */
public class Supplier implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String companyName;
    private final String contactEmail;

    public Supplier(String id, String companyName, String contactEmail) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Supplier ID cannot be empty.");
        if (companyName == null || companyName.isBlank()) throw new IllegalArgumentException("Company name cannot be empty.");

        this.id = id.trim();
        this.companyName = companyName.trim();
        this.contactEmail = (contactEmail == null) ? "" : contactEmail.trim();
    }

    public String getId() { return id; }
    public String getCompanyName() { return companyName; }
    public String getContactEmail() { return contactEmail; }

    @Override
    public String toString() {
        return String.format("Supplier: %s (%s)", companyName, contactEmail);
    }
}