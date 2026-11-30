package ui;

import data.CsvExporter;
import data.DataManager;
import domain.*;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Console user interface for store employees and administrators.
 */
public class ConsoleUI {
    private Store store;
    private final Scanner scanner;
    private Employee currentEmployee;
    private static final String DATA_FILE = "store_data.dat";

    public ConsoleUI() {
        scanner = new Scanner(System.in);
        try {
            store = DataManager.loadStore(DATA_FILE);
            System.out.println(">>> Store data loaded successfully from file.");
        } catch (Exception e) {
            System.out.println(">>> No saved data found. Initializing new store with default data.");
            store = new Store("GamePlanet Central Store");
            loadDefaultData();
        }
    }

    private void loadDefaultData() {
        Supplier s1 = new Supplier("SUP01", "Sony Interactive", "contact@sony.com");
        Supplier s2 = new Supplier("SUP02", "Bandai Namco", "support@bandainamco.com");
        store.getSuppliers().add(s1);
        store.getSuppliers().add(s2);

        Employee e1 = new Employee("EMP01", "Carlos Admin", "Manager");
        Employee e2 = new Employee("EMP02", "Ana Cashier", "Operator");
        store.getEmployees().add(e1);
        store.getEmployees().add(e2);
        currentEmployee = e1;

        Category c1 = new Category("CAT01", "Action / RPG", "Role playing and action games");
        Category c2 = new Category("CAT02", "Sports", "Sports simulators");
        store.registerCategory(c1);
        store.registerCategory(c2);

        StandardGame g1 = new StandardGame("VG01", "Elden Ring", c1, "PS5", 59.99, 4, 2, s2, false, 0.0);
        CollectorGame g2 = new CollectorGame("VG02", "God of War Ragnarok Collector", c1, "PS5", 120.00, 2, 1, s1, 30.00, "Steelbook & Thor Hammer");
        store.registerGame(g1);
        store.registerGame(g2);
    }

    public void start() {
        int option;
        do {
            System.out.println("\n==========================================");
            System.out.println("   VIDEO GAME STORE - INTERNAL SYSTEM");
            System.out.println("   Logged in as: " + (currentEmployee != null ? currentEmployee.getName() : "None"));
            System.out.println("==========================================");
            System.out.println("1. Manage Catalog (Add / Search / Filter / Remove)");
            System.out.println("2. Manage Categories & Inventory Movements");
            System.out.println("3. Register / Cancel Sales");
            System.out.println("4. Decision Support (Restock Recommendations)");
            System.out.println("5. Generate Reports & Export to CSV");
            System.out.println("6. Switch Active Employee");
            System.out.println("7. Save & Exit");
            System.out.print("Select an option: ");

            option = getIntInput();

            switch (option) {
                case 1 -> manageCatalogMenu();
                case 2 -> manageInventoryAndCategoriesMenu();
                case 3 -> salesMenu();
                case 4 -> showRestockRecommendations();
                case 5 -> reportsMenu();
                case 6 -> switchEmployee();
                case 7 -> {
                    try {
                        DataManager.saveStore(store, DATA_FILE);
                        System.out.println(">>> Store data saved successfully. Goodbye!");
                    } catch (Exception ex) {
                        System.out.println("Error saving data: " + ex.getMessage());
                    }
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        } while (option != 7);
    }

    private void manageCatalogMenu() {
        System.out.println("\n--- CATALOG MANAGEMENT ---");
        System.out.println("1. List All Games");
        System.out.println("2. Search Game by Code or Partial Title");
        System.out.println("3. Filter Games by Category and Availability");
        System.out.println("4. Add New Standard or Collector Game");
        System.out.println("5. Remove / Retire Game");
        System.out.print("Select option: ");
        int op = getIntInput();

        switch (op) {
            case 1 -> {
                for (VideoGame g : store.getCatalog()) {
                    System.out.println(g);
                }
            }
            case 2 -> {
                System.out.print("Enter code or title search query: ");
                String q = scanner.nextLine();
                VideoGame exact = store.findGameByCode(q);
                if (exact != null) {
                    System.out.println("Exact Match found:\n" + exact);
                } else {
                    ArrayList<VideoGame> matches = store.searchGamesByTitle(q);
                    if (matches.isEmpty()) {
                        System.out.println("No games found matching '" + q + "'.");
                    } else {
                        System.out.println("Partial Title Matches:");
                        for (VideoGame g : matches) System.out.println(" - " + g);
                    }
                }
            }
            case 3 -> {
                System.out.print("Enter Category ID (or leave blank for all): ");
                String catId = scanner.nextLine();
                System.out.print("Show only available (with stock)? (y/n): ");
                boolean onlyAvail = scanner.nextLine().trim().equalsIgnoreCase("y");
                ArrayList<VideoGame> filtered = store.filterGames(catId, onlyAvail);
                if (filtered.isEmpty()) {
                    System.out.println("No games match the specified filters.");
                } else {
                    for (VideoGame g : filtered) System.out.println(g);
                }
            }
            case 4 -> addNewGamePrompt();
            case 5 -> {
                System.out.print("Enter game code to remove/retire: ");
                String code = scanner.nextLine();
                String res = store.removeOrRetireGame(code);
                System.out.println(res);
            }
            default -> System.out.println("Invalid option.");
        }
    }

    private void addNewGamePrompt() {
        try {
            System.out.print("Enter game code (e.g. VG03): ");
            String code = scanner.nextLine();
            System.out.print("Enter title: ");
            String title = scanner.nextLine();
            System.out.print("Enter Category ID: ");
            String catId = scanner.nextLine();
            Category cat = store.findCategoryById(catId);
            if (cat == null) {
                System.out.println("Error: Category ID not found.");
                return;
            }
            System.out.print("Enter platform (e.g. PS5, PC, Switch): ");
            String platform = scanner.nextLine();
            System.out.print("Enter base price: ");
            double basePrice = Double.parseDouble(scanner.nextLine());
            System.out.print("Enter initial stock: ");
            int stock = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter minimum stock threshold: ");
            int minStock = Integer.parseInt(scanner.nextLine());

            if (store.getSuppliers().isEmpty()) {
                System.out.println("Error: No suppliers registered in system.");
                return;
            }
            Supplier sup = store.getSuppliers().get(0); // Default first supplier for simplicity

            System.out.print("Is it Collector Edition? (y/n): ");
            boolean isCollector = scanner.nextLine().trim().equalsIgnoreCase("y");

            VideoGame game;
            if (isCollector) {
                System.out.print("Enter collector surcharge amount: ");
                double surcharge = Double.parseDouble(scanner.nextLine());
                System.out.print("Enter bonus content description: ");
                String bonus = scanner.nextLine();
                game = new CollectorGame(code, title, cat, platform, basePrice, stock, minStock, sup, surcharge, bonus);
            } else {
                System.out.print("Is it pre-owned? (y/n): ");
                boolean preOwned = scanner.nextLine().trim().equalsIgnoreCase("y");
                double discount = 0.0;
                if (preOwned) {
                    System.out.print("Enter pre-owned discount rate (e.g. 0.25 for 25%): ");
                    discount = Double.parseDouble(scanner.nextLine());
                }
                game = new StandardGame(code, title, cat, platform, basePrice, stock, minStock, sup, preOwned, discount);
            }

            if (store.registerGame(game)) {
                System.out.println(">>> Game registered successfully!");
            } else {
                System.out.println(">>> Error: Game code already exists.");
            }
        } catch (Exception e) {
            System.out.println(">>> Invalid input: " + e.getMessage());
        }
    }

    private void manageCategoryId(Category c) {}

    private void manageInventoryAndCategoriesMenu() {
        System.out.println("\n--- CATEGORIES & INVENTORY ---");
        System.out.println("1. List Categories");
        System.out.println("2. Add New Category");
        System.out.println("3. Register Inventory Movement (Stock Entry / Adjustment)");
        System.out.print("Select option: ");
        int op = getIntInput();

        if (op == 1) {
            for (Category c : store.getCategories()) System.out.println(c);
        } else if (op == 2) {
            System.out.print("Enter Category ID: ");
            String id = scanner.nextLine();
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Description: ");
            String desc = scanner.nextLine();
            try {
                Category c = new Category(id, name, desc);
                if (store.registerCategory(c)) System.out.println(">>> Category added.");
                else System.out.println(">>> Category ID already exists.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        } else if (op == 3) {
            System.out.print("Enter Movement ID (e.g. MOV01): ");
            String movId = scanner.nextLine();
            System.out.print("Enter Date (YYYY-MM-DD): ");
            String date = scanner.nextLine();
            System.out.print("Enter Game Code: ");
            String code = scanner.nextLine();
            System.out.print("Enter quantity delta (+ for entry, - for adjustment): ");
            int delta = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter reason: ");
            String reason = scanner.nextLine();

            try {
                boolean success = store.registerInventoryMovement(movId, date, code, delta, "MANUAL_ADJUSTMENT", reason, currentEmployee);
                if (success) System.out.println(">>> Inventory updated successfully.");
                else System.out.println(">>> Game code not found.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void salesMenu() {
        System.out.println("\n--- SALES MANAGEMENT ---");
        System.out.println("1. List All Sales");
        System.out.println("2. Register New Sale");
        System.out.println("3. Cancel Sale");
        System.out.print("Select option: ");
        int op = getIntInput();

        if (op == 1) {
            if (store.getSales().isEmpty()) System.out.println("No sales registered yet.");
            for (Sale s : store.getSales()) System.out.println(s);
        } else if (op == 2) {
            try {
                System.out.print("Enter Sale ID (e.g. S01): ");
                String saleId = scanner.nextLine();
                System.out.print("Enter Date (YYYY-MM-DD): ");
                String date = scanner.nextLine();
                System.out.print("Enter Customer Name: ");
                String cust = scanner.nextLine();

                ArrayList<SaleItem> items = new ArrayList<>();
                char more;
                do {
                    System.out.print("Enter Game Code to sell: ");
                    String gCode = scanner.nextLine();
                    VideoGame game = store.findGameByCode(gCode);
                    if (game == null) {
                        System.out.println("Game not found.");
                    } else {
                        System.out.println("Found: " + game.getTitle() + " | Stock available: " + game.getStock() + " | Price: $" + game.calculateSalePrice());
                        System.out.print("Enter quantity: ");
                        int qty = Integer.parseInt(scanner.nextLine());
                        items.add(new SaleItem(game, qty));
                    }
                    System.out.print("Add another game to this sale? (y/n): ");
                    more = scanner.nextLine().trim().charAt(0);
                } while (more == 'y' || more == 'Y');

                if (!items.isEmpty()) {
                    Sale sale = store.registerSale(saleId, date, currentEmployee, cust, items);
                    System.out.println(">>> Sale registered successfully! Total: $" + sale.calculateTotal());
                }
            } catch (Exception e) {
                System.out.println(">>> Error registering sale: " + e.getMessage());
            }
        } else if (op == 3) {
            System.out.print("Enter Sale ID to cancel: ");
            String sId = scanner.nextLine();
            System.out.print("Enter cancellation reason: ");
            String reason = scanner.nextLine();
            if (store.cancelSale(sId, reason)) {
                System.out.println(">>> Sale cancelled and inventory restored.");
            } else {
                System.out.println(">>> Sale not found or already cancelled.");
            }
        }
    }

    private void showRestockRecommendations() {
        System.out.println("\n--- DECISION SUPPORT: RESTOCK RECOMMENDATIONS ---");
        ArrayList<String> recs = store.generateRestockRecommendations();
        for (String r : recs) {
            System.out.println(r);
        }
    }

    private void reportsMenu() {
        System.out.println("\n--- REPORTS & EXPORT ---");
        System.out.println("1. Generate Period Income Report");
        System.out.println("2. Export Catalog to CSV");
        System.out.print("Select option: ");
        int op = getIntInput();

        if (op == 1) {
            System.out.print("Enter Start Date (YYYY-MM-DD): ");
            String start = scanner.nextLine();
            System.out.print("Enter End Date (YYYY-MM-DD): ");
            String end = scanner.nextLine();
            System.out.println(store.generatePeriodReport(start, end));
        } else if (op == 2) {
            try {
                CsvExporter.exportCatalogToCsv(store.getCatalog(), "catalog_report.csv");
                System.out.println(">>> Catalog exported successfully to 'catalog_report.csv'.");
            } catch (Exception e) {
                System.out.println("Error exporting CSV: " + e.getMessage());
            }
        }
    }

    private void switchEmployee() {
        System.out.println("Available Employees:");
        for (Employee e : store.getEmployees()) {
            System.out.println(" - ID: " + e.getId() + " | Name: " + e.getName() + " (" + e.getRole() + ")");
        }
        System.out.print("Enter Employee ID to switch to: ");
        String id = scanner.nextLine();
        for (Employee e : store.getEmployees()) {
            if (e.getId().equalsIgnoreCase(id)) {
                currentEmployee = e;
                System.out.println(">>> Active employee changed to: " + e.getName());
                return;
            }
        }
        System.out.println("Employee not found.");
    }

    private int getIntInput() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}