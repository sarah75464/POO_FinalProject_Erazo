package domain;

import java.io.Serializable;

/**
 * Represents a category or genre for video games.
 */
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final String description;

    public Category(String id, String name, String description) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Category ID cannot be empty.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Category name cannot be empty.");

        this.id = id.trim();
        this.name = name.trim();
        this.description = (description == null) ? "" : description.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s", id, name, description);
    }
}