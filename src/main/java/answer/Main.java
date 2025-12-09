package answer;

import java.time.Instant;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        DataRetriever retriever = new DataRetriever();

        System.out.println("--- a) getAllCategories ---");
        List<Category> categories = retriever.getAllCategories();
        for (Category c : categories) {
            System.out.println("id=" + c.getId() + ", name=" + c.getName());
        }

        System.out.println("\n--- b) getProductList (page=1, size=10) ---");
        printProducts(retriever.getProductList(1, 10));

        System.out.println("\n--- b) getProductList (page=1, size=5) ---");
        printProducts(retriever.getProductList(1, 5));
        
        System.out.println("\n--- b) getProductList (page=1, size=3) ---");
        printProducts(retriever.getProductList(1, 3));
        
        System.out.println("\n--- b) getProductList (page=2, size=2) ---");
        printProducts(retriever.getProductList(2, 2));

        System.out.println("\n--- d) getProductsByCriteria ---");
        
        System.out.println("1. productName='Dell'");
        printProducts(retriever.getProductsByCriteria("Dell", null, null, null, 1, 10));

        System.out.println("\n2. categoryName='info'");
        printProducts(retriever.getProductsByCriteria(null, "info", null, null, 1, 10));

        System.out.println("\n3. productName='iPhone', categoryName='mobile'");
        printProducts(retriever.getProductsByCriteria("iPhone", "mobile", null, null, 1, 10));
        
        System.out.println("\n4. creationMin='2024-02-01', creationMax='2024-03-01'");
        printProducts(retriever.getProductsByCriteria(null, null, Instant.parse("2024-02-01T00:00:00Z"), Instant.parse("2024-03-01T23:59:59Z"), 1, 10));

        System.out.println("\n5. productName='Samsung', categoryName='bureau'");
        printProducts(retriever.getProductsByCriteria("Samsung", "bureau", null, null, 1, 10));
        
        System.out.println("\n6. categoryName='informatique'");
        printProducts(retriever.getProductsByCriteria(null, "informatique", null, null, 1, 10));
        
        System.out.println("\n7. categoryName='audio', range 2024");
        printProducts(retriever.getProductsByCriteria(null, "audio", Instant.parse("2024-01-01T00:00:00Z"), Instant.parse("2024-12-01T00:00:00Z"), 1, 10));
    }

    private static void printProducts(List<Product> products) {
        System.out.format("%-20s %-20s %-20s %-20s\n", "productName", "categoryName", "price", "creation");
        for (Product p : products) {
            System.out.format("%-20s %-20s %-20s %-20s\n", 
                p.getName(), 
                p.getCategoryName(), 
                p.getPrice(),
                p.getCreationDatetime().toString());
        }
    }
}
