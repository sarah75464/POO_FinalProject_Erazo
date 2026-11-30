package domain;

import java.io.Serializable;

/**
 * Represents an item line in a sale, freezing the title and price at the moment of purchase.
 */
public class SaleItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final VideoGame game;
    private final String frozenTitle;
    private final int quantity;
    private final double frozenUnitPrice;

    public SaleItem(VideoGame game, int quantity) {
        if (game == null) throw new IllegalArgumentException("Game cannot be null.");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");

        this.game = game;
        this.frozenTitle = game.getTitle();
        this.frozenUnitPrice = game.calculateSalePrice();
        this.quantity = quantity;
    }

    public double calculateSubtotal() {
        return frozenUnitPrice * quantity;
    }

    public VideoGame getGame() { return game; }
    public String getFrozenTitle() { return frozenTitle; }
    public int getQuantity() { return quantity; }
    public double getFrozenUnitPrice() { return frozenUnitPrice; }

    @Override
    public String toString() {
        return String.format("- %s (x%d) @ $%.2f = Subtotal: $%.2f",
                frozenTitle, quantity, frozenUnitPrice, calculateSubtotal());
    }
}