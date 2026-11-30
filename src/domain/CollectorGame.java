package domain;

/**
 * Represents a collector's edition video game featuring extra items and a price surcharge.
 */
public class CollectorGame extends VideoGame {
    private static final long serialVersionUID = 1L;

    private final double collectorSurcharge;
    private final String bonusContentDescription;

    public CollectorGame(String code, String title, Category category, String platform,
                         double basePrice, int stock, int minStock, Supplier supplier,
                         double collectorSurcharge, String bonusContentDescription) {
        super(code, title, category, platform, basePrice, stock, minStock, supplier);
        if (collectorSurcharge < 0) throw new IllegalArgumentException("Collector surcharge cannot be negative.");

        this.collectorSurcharge = collectorSurcharge;
        this.bonusContentDescription = (bonusContentDescription == null) ? "" : bonusContentDescription.trim();
    }

    @Override
    public double calculateSalePrice() {
        return getBasePrice() + collectorSurcharge;
    }

    @Override
    public String getEditionType() {
        return "Collector's Edition";
    }

    public double getCollectorSurcharge() { return collectorSurcharge; }
    public String getBonusContentDescription() { return bonusContentDescription; }

    @Override
    public String toString() {
        return super.toString() + " | Bonus: " + bonusContentDescription;
    }
}