package domain;

import java.io.Serializable;

/**
 * Represents a store employee or administrator.
 */
public class Employee implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final String role;

    public Employee(String id, String name, String role) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Employee ID cannot be empty.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Employee name cannot be empty.");
        if (role == null || role.isBlank()) throw new IllegalArgumentException("Employee role cannot be empty.");

        this.id = id.trim();
        this.name = name.trim();
        this.role = role.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }

    @Override
    public String toString() {
        return String.format("[%s] %s - Role: %s", id, name, role);
    }
}