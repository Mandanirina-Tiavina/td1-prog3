package answer;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {
    private final DBConnection dbConnection;

    public DataRetriever() {
        this.dbConnection = new DBConnection();
    }

    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT * FROM product_category";
        
        try (Connection conn = dbConnection.getDBConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                categories.add(new Category(
                    rs.getInt("id"),
                    rs.getString("name")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    public List<Product> getProductList(int page, int size) {
        List<Product> products = new ArrayList<>();
        int offset = (page - 1) * size;
        String sql = "SELECT * FROM product ORDER BY id LIMIT ? OFFSET ?";
        
        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, size);
            pstmt.setInt(2, offset);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(conn, rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public List<Product> getProductsByCriteria(String productName, String categoryName, Instant creationMin, Instant creationMax,  int page, int size) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT DISTINCT p.* FROM product p " +
                "LEFT JOIN product_category c ON p.id = c.product_id " +
                "WHERE 1=1";

        if (productName != null && !productName.isEmpty()) {
            sql = sql + " AND p.name ILIKE ?";
        }

        if (categoryName != null && !categoryName.isEmpty()) {
            sql = sql + " AND c.name ILIKE ?";
        }

        if (creationMin != null) {
            sql = sql + " AND p.creation_datetime >= ?";
        }

        if (creationMax != null) {
            sql = sql + " AND p.creation_datetime <= ?";
        }

        sql = sql + " ORDER BY p.id LIMIT ? OFFSET ?";

        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int paramIndex = 1;

            if (productName != null && !productName.isEmpty()) {
                pstmt.setString(paramIndex, "%" + productName + "%");
                paramIndex = paramIndex + 1;
            }

            if (categoryName != null && !categoryName.isEmpty()) {
                pstmt.setString(paramIndex, "%" + categoryName + "%");
                paramIndex = paramIndex + 1;
            }

            if (creationMin != null) {
                pstmt.setTimestamp(paramIndex, Timestamp.from(creationMin));
                paramIndex = paramIndex + 1;
            }

            if (creationMax != null) {
                pstmt.setTimestamp(paramIndex, Timestamp.from(creationMax));
                paramIndex = paramIndex + 1;
            }

            pstmt.setInt(paramIndex, size);
            paramIndex = paramIndex + 1;

            int offset = (page - 1) * size;
            pstmt.setInt(paramIndex, offset);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(conn, rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    private Product mapProduct(Connection conn, ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        double price = rs.getDouble("price");
        Timestamp ts = rs.getTimestamp("creation_datetime");
        Instant creationDatetime = null;
        if (ts != null) {
            creationDatetime = ts.toInstant();
        }
        
        Category category = null;
        String catSql = "SELECT * FROM product_category WHERE product_id = ? LIMIT 1";
        try (PreparedStatement pstmt = conn.prepareStatement(catSql)) {
            pstmt.setInt(1, id);
            try (ResultSet catRs = pstmt.executeQuery()) {
                if (catRs.next()) {
                    category = new Category(catRs.getInt("id"), catRs.getString("name"));
                }
            }
        }
        
        return new Product(id, name, price, creationDatetime, category);
    }
}
