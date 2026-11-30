package domain;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Represents a completed sale transaction processed by an employee.
 */
public class Sale implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String date;
    private final Employee employee;
    private final String customerName;
    private final ArrayList<SaleItem> items;
    private boolean cancelled;
    private String cancellationReason;

    public Sale(String id, String date, Employee employee, String customerName, ArrayList<SaleItem> items) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Sale ID cannot be empty.");
        if (date == null || date.isBlank()) throw new IllegalArgumentException("Date cannot be empty.");
        if (employee == null) throw new IllegalArgumentException("Employee cannot be null.");
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("A sale must contain at least one item.");

        this.id = id.trim();
        this.date = date.trim();
        this.employee = employee;
        this.customerName = (customerName == null || customerName.isBlank()) ? "Guest" : customerName.trim();
        this.items = items;
        this.cancelled = false;
        this.cancellationReason = "";
    }

    public double calculateTotal() {
        if (cancelled) return 0.0;
        double total = 0;
        for (SaleItem item : items) {
            total += item.calculateSubtotal();
        }
        return total;
    }

    public void cancelSale(String reason) {
        if (cancelled) {
            throw new IllegalStateException("Sale is already cancelled.");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A cancellation reason is required.");
        }
        this.cancelled = true;
        this.cancellationReason = reason.trim();
    }

    public String getId() { return id; }
    public String getDate() { return date; }
    public Employee getEmployee() { return employee; }
    public String getCustomerName() { return customerName; }
    public ArrayList<SaleItem> getItems() { return items; }
    public boolean isCancelled() { return cancelled; }
    public String getCancellationReason() { return cancellationReason; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Sale ID: %s | Date: %s | Customer: %s | Cashier: %s | Status: %s | Total: $%.2f\n",
                id, date, customerName, employee.getName(), cancelled ? "CANCELLED" : "COMPLETED", calculateTotal()));
        for (SaleItem item : items) {
            sb.append("   ").append(item.toString()).append("\n");
        }
        if (cancelled) {
            sb.append("   Reason for cancellation: ").append(cancellationReason).append("\n");
        }
        return sb.toString();
    }
}