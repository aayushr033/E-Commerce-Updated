package com.ecommerce.dao;
import com.ecommerce.config.DatabaseConnection; import java.sql.*; import java.util.*;
public class ProductDAO {
    /** Rows: id, name, category, description, price, stock. */
    public List<Object[]> search(String text) throws SQLException {
        try (var c = DatabaseConnection.open(); var s = c.prepareStatement(
                "SELECT p.id,p.name,p.category,p.description,p.price,i.quantity FROM products p JOIN inventory i ON i.product_id=p.id " +
                "WHERE p.active AND (p.name LIKE ? OR p.category LIKE ?) ORDER BY p.name")) {
            s.setString(1, "%" + text + "%"); s.setString(2, "%" + text + "%");
            return Rows.read(s);
        }
    }
}
