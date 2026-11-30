package domain;

import java.io.Serializable;

/**
 * Represents a stock entry, exit, or manual adjustment movement in the inventory.
 */
public class InventoryMovement implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String date;
    private final VideoGame game;
    private final int quantityDelta;
    private final String type;
    private final String reason;
    private final Employee employee;

    public InventoryMovement(String id, String date, VideoGame game, int quantityDelta,
                             String type, String reason, Employee employee) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Movement ID cannot be empty.");
        if (date == null || date.isBlank()) throw new IllegalArgumentException("Date cannot be empty.");
        if (game == null) throw new IllegalArgumentException("Game cannot be null.");
        if (type == null || type.isBlank()) throw new IllegalArgumentException("Type cannot be empty.");
        if (employee == null) throw new IllegalArgumentException("Employee cannot be null.");

        this.id = id.trim();
        this.date = date.trim();
        this.game = game;
        this.quantityDelta = quantityDelta;
        this.type = type.trim();
        this.reason = (reason == null) ? "" : reason.trim();
        this.employee = employee;
    }

    public String getId() { return id; }
    public String getDate() { return date; }
    public VideoGame getGame() { return game; }
    public int getQuantityDelta() { return quantityDelta; }
    public String getType() { return type; }
    public String getReason() { return reason; }
    public Employee getEmployee() { return employee; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Game: %s | Delta: %+d | Type: %s | By: %s | Reason: %s",
                id, date, game.getTitle(), quantityDelta, type, employee.getName(), reason);
    }
}