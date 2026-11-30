package data;

import domain.VideoGame;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Exports catalog and reports to CSV format.
 */
public class CsvExporter {

    public static void exportCatalogToCsv(ArrayList<VideoGame> catalog, String filename) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("Code,Title,Platform,Edition,Category,BasePrice,SalePrice,Stock,MinStock,Supplier,Status");
            for (VideoGame g : catalog) {
                pw.printf("%s,%s,%s,%s,%s,%.2f,%.2f,%d,%d,%s,%s\n",
                        g.getCode(),
                        escapeCsv(g.getTitle()),
                        g.getPlatform(),
                        escapeCsv(g.getEditionType()),
                        escapeCsv(g.getCategory().getName()),
                        g.getBasePrice(),
                        g.calculateSalePrice(),
                        g.getStock(),
                        g.getMinStock(),
                        escapeCsv(g.getSupplier().getCompanyName()),
                        g.isActive() ? "ACTIVE" : "RETIRED"
                );
            }
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}