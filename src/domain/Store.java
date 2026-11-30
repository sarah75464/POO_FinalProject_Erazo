package domain;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Central system class managing categories, video game catalog, inventory, sales, employees, and suppliers.
 */
public class Store implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private ArrayList<Category> categories;
    private ArrayList<VideoGame> catalog;
    private ArrayList<InventoryMovement> movements;
    private ArrayList<Sale> sales;
    private ArrayList<Employee> employees;
    private ArrayList<Supplier> suppliers;

    public Store(String name) {
        this.name = (name == null || name.isBlank()) ? "Video Game Store" : name.trim();
        this.categories = new ArrayList<>();
        this.catalog = new ArrayList<>();
        this.movements = new ArrayList<>();
        this.sales = new ArrayList<>();
        this.employees = new ArrayList<>();
        this.suppliers = new ArrayList<>();
    }

    // --- CRUD Category ---
    public boolean registerCategory(Category category) {
        if (findCategoryById(category.getId()) != null) return false;
        categories.add(category);
        return true;
    }

    public Category findCategoryById(String id) {
        for (Category c : categories) {
            if (c.getId().equalsIgnoreCase(id)) return c;
        }
        return null;
    }

    public boolean deleteCategory(String categoryId) {
        Category cat = findCategoryById(categoryId);
        if (cat == null) return false;
        // Check if any game uses this category
        for (VideoGame g : catalog) {
            if (g.getCategory().getId().equalsIgnoreCase(categoryId)) {
                return false; // Cannot delete if games are linked
            }
        }
        categories.remove(cat);
        return true;
    }

    // --- CRUD VideoGame ---
    public boolean registerGame(VideoGame game) {
        if (findGameByCode(game.getCode()) != null) return false;
        catalog.add(game);
        return true;
    }

    public VideoGame findGameByCode(String code) {
        for (VideoGame g : catalog) {
            if (g.getCode().equalsIgnoreCase(code)) return g;
        }
        return null;
    }

    public ArrayList<VideoGame> searchGamesByTitle(String partialTitle) {
        ArrayList<VideoGame> results = new ArrayList<>();
        if (partialTitle == null) return results;
        String query = partialTitle.toLowerCase().trim();
        for (VideoGame g : catalog) {
            if (g.getTitle().toLowerCase().contains(query)) {
                results.add(g);
            }
        }
        return results;
    }

    public ArrayList<VideoGame> filterGames(String categoryId, boolean onlyAvailable) {
        ArrayList<VideoGame> results = new ArrayList<>();
        for (VideoGame g : catalog) {
            boolean matchesCat = (categoryId == null || categoryId.isBlank() || g.getCategory().getId().equalsIgnoreCase(categoryId));
            boolean matchesAvail = !onlyAvailable || g.isAvailable();
            if (matchesCat && matchesAvail) {
                results.add(g);
            }
        }
        return results;
    }

    public String removeOrRetireGame(String code) {
        VideoGame game = findGameByCode(code);
        if (game == null) return "Game not found.";

        boolean hasSalesOrMovements = false;
        for (Sale s : sales) {
            for (SaleItem item : s.getItems()) {
                if (item.getGame().getCode().equalsIgnoreCase(code)) {
                    hasSalesOrMovements = true;
                    break;
                }
            }
        }

        if (hasSalesOrMovements) {
            game.retireFromCatalog();
            return "Game has historical sales. Retired from catalog (deactivated).";
        } else {
            catalog.remove(game);
            return "Game deleted permanently from system.";
        }
    }

    // --- Inventory & Sales ---
    public boolean registerInventoryMovement(String id, String date, String gameCode, int delta, String type, String reason, Employee emp) {
        VideoGame game = findGameByCode(gameCode);
        if (game == null) return false;
        game.adjustStock(delta);
        InventoryMovement mov = new InventoryMovement(id, date, game, delta, type, reason, emp);
        movements.add(mov);
        return true;
    }

    public Sale registerSale(String id, String date, Employee emp, String customerName, ArrayList<SaleItem> items) {
        // Validate stock for all items first
        for (SaleItem item : items) {
            if (item.getGame().getStock() < item.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for title '" + item.getFrozenTitle() + "'. Available: " + item.getGame().getStock());
            }
        }
        // Deduct stock
        for (SaleItem item : items) {
            item.getGame().adjustStock(-item.getQuantity());
        }
        Sale sale = new Sale(id, date, emp, customerName, items);
        sales.add(sale);
        return sale;
    }

    public boolean cancelSale(String saleId, String reason) {
        for (Sale s : sales) {
            if (s.getId().equalsIgnoreCase(saleId) && !s.isCancelled()) {
                s.cancelSale(reason);
                // Return stock back
                for (SaleItem item : s.getItems()) {
                    item.getGame().adjustStock(item.getQuantity());
                }
                return true;
            }
        }
        return false;
    }

    // --- Queries & Reports ---
    public ArrayList<Sale> findSalesByDateRange(String startDate, String endDate) {
        ArrayList<Sale> results = new ArrayList<>();
        for (Sale s : sales) {
            if (s.getDate().compareTo(startDate) >= 0 && s.getDate().compareTo(endDate) <= 0) {
                results.add(s);
            }
        }
        return results;
    }

    public ArrayList<Sale> findSalesByGameTitle(String partialTitle) {
        ArrayList<Sale> results = new ArrayList<>();
        String query = partialTitle.toLowerCase().trim();
        for (Sale s : sales) {
            for (SaleItem item : s.getItems()) {
                if (item.getFrozenTitle().toLowerCase().contains(query)) {
                    results.add(s);
                    break;
                }
            }
        }
        return results;
    }

    public String generatePeriodReport(String startDate, String endDate) {
        ArrayList<Sale> periodSales = findSalesByDateRange(startDate, endDate);
        double totalRevenue = 0;
        int totalUnitsSold = 0;
        for (Sale s : periodSales) {
            if (!s.isCancelled()) {
                totalRevenue += s.calculateTotal();
                for (SaleItem item : s.getItems()) {
                    totalUnitsSold += item.getQuantity();
                }
            }
        }
        return String.format("--- PERIOD REPORT (%s to %s) ---\nTotal Completed Sales: %d\nTotal Units Sold: %d\nTotal Revenue: $%.2f",
                startDate, endDate, periodSales.size(), totalUnitsSold, totalRevenue);
    }

    // --- Decision Support System (Restock Recommendations) ---
    public ArrayList<String> generateRestockRecommendations() {
        ArrayList<String> recommendations = new ArrayList<>();
        for (VideoGame g : catalog) {
            if (!g.isActive()) continue;
            int stock = g.getStock();
            int minStock = g.getMinStock();
            if (stock <= minStock) {
                int suggestedOrder = (minStock - stock) + 5; // buffer suggestion
                recommendations.add(String.format("[URGENT_RESTOCK] Code: %s | Title: %s | Current Stock: %d / Min: %d | Suggested Order: %d units (Supplier: %s)",
                        g.getCode(), g.getTitle(), stock, minStock, suggestedOrder, g.getSupplier().getCompanyName()));
            } else if (stock <= minStock * 2) {
                recommendations.add(String.format("[MODERATE_RESTOCK] Code: %s | Title: %s | Current Stock: %d / Min: %d | Stock is stable.",
                        g.getCode(), g.getTitle(), stock, minStock));
            } else {
                recommendations.add(String.format("[OK] Code: %s | Title: %s | Stock is optimal (%d units).",
                        g.getCode(), g.getTitle(), stock));
            }
        }
        return recommendations;
    }

    // Getters
    public String getName() { return name; }
    public ArrayList<Category> getCategories() { return categories; }
    public ArrayList<VideoGame> getCatalog() { return catalog; }
    public ArrayList<InventoryMovement> getMovements() { return movements; }
    public ArrayList<Sale> getSales() { return sales; }
    public ArrayList<Employee> getEmployees() { return employees; }
    public ArrayList<Supplier> getSuppliers() { return suppliers; }
}