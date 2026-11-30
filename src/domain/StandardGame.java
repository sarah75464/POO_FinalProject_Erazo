package domain;

/**
 * Represents a standard edition video game (can be new or pre-owned with a discount).
 */
public class StandardGame extends VideoGame {
    private static final long serialVersionUID = 1L;

    private final boolean preOwned;
    private final double preOwnedDiscountRate; // e.g., 0.20 for 20% discount

    public StandardGame(String code, String title, Category category, String platform,
                        double basePrice, int stock, int minStock, Supplier supplier,
                        boolean preOwned, double preOwnedDiscountRate) {
        super(code, title, category, platform, basePrice, stock, minStock, supplier);
        this.preOwned = preOwned;
        this.preOwnedDiscountRate = preOwnedDiscountRate;
    }

    @Override
    public double calculateSalePrice() {
        if (preOwned) {
            return getBasePrice() * (1.0 - preOwnedDiscountRate);
        }
        return getBasePrice();
    }

    @Override
    public String getEditionType() {
        return preOwned ? "Standard (Pre-Owned)" : "Standard (New)";
    }

    public boolean isPreOwned() { return preOwned; }
    public double getPreOwnedDiscountRate() { return preOwnedDiscountRate; }
}