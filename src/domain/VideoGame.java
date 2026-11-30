package domain;

import java.io.Serializable;

/**
 * Abstract base class representing a video game in the store inventory.
 */
public abstract class VideoGame implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String code;
    private final String title;
    private final Category category;
    private final String platform;
    private final double basePrice;
    private int stock;
    private int minStock;
    private final Supplier supplier;
    private boolean active;

    public VideoGame(String code, String title, Category category, String platform,
                     double basePrice, int stock, int minStock, Supplier supplier) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Game code cannot be empty.");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be empty.");
        if (category == null) throw new IllegalArgumentException("Category cannot be null.");
        if (platform == null || platform.isBlank()) throw new IllegalArgumentException("Platform cannot be empty.");
        if (basePrice < 0) throw new IllegalArgumentException("Base price cannot be negative.");
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        if (minStock < 0) throw new IllegalArgumentException("Minimum stock cannot be negative.");
        if (supplier == null) throw new IllegalArgumentException("Supplier cannot be null.");

        this.code = code.trim();
        this.title = title.trim();
        this.category = category;
        this.platform = platform.trim();
        this.basePrice = basePrice;
        this.stock = stock;
        this.minStock = minStock;
        this.supplier = supplier;
        this.active = true;
    }

    public abstract double calculateSalePrice();
    public abstract String getEditionType();

    public void adjustStock(int delta) {
        int newStock = this.stock + delta;
        if (newStock < 0) {
            throw new IllegalArgumentException("Operation denied: Stock cannot drop below zero.");
        }
        this.stock = newStock;
    }

    public void retireFromCatalog() {
        this.active = false;
    }

    public boolean isAvailable() {
        return active && stock > 0;
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public Category getCategory() { return category; }
    public String getPlatform() { return platform; }
    public double getBasePrice() { return basePrice; }
    public int getStock() { return stock; }
    public int getMinStock() { return minStock; }
    public Supplier getSupplier() { return supplier; }
    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - Platform: %s | Price: $%.2f | Stock: %d | Status: %s",
                code, title, getEditionType(), platform, calculateSalePrice(), stock, active ? "ACTIVE" : "RETIRED");
    }
}