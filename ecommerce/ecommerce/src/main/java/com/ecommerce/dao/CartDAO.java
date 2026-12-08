package com.ecommerce.dao;
import com.ecommerce.config.DatabaseConnection; import java.sql.*; import java.util.*;
public class CartDAO {
    /** Adds only if the combined quantity is within stock. */
    public void add(int buyer, int product, int qty) throws SQLException {
        int changed = update("INSERT INTO cart(buyer_id,product_id,quantity) SELECT ?,i.product_id,? FROM inventory i " +
                "WHERE i.product_id=? AND i.quantity >= ? + COALESCE((SELECT quantity FROM cart WHERE buyer_id=? AND product_id=?),0) " +
                "ON DUPLICATE KEY UPDATE quantity=cart.quantity+?", buyer, qty, product, qty, buyer, product, qty);
        if (changed == 0) throw new IllegalStateException("Not enough stock");
    }
    public void remove(int buyer, int product) throws SQLException {
        update("DELETE FROM cart WHERE buyer_id=? AND product_id=?", buyer, product);
    }
    /** Rows: id, name, price, quantity, subtotal. */
    public List<Object[]> list(int buyer) throws SQLException {
        try (var c = DatabaseConnection.open(); var s = c.prepareStatement(
                "SELECT p.id,p.name,p.price,c.quantity,p.price*c.quantity FROM cart c JOIN products p ON p.id=c.product_id WHERE c.buyer_id=?")) {
            s.setInt(1, buyer); return Rows.read(s);
        }
    }
    private int update(String sql, Object... args) throws SQLException {
        try (var c = DatabaseConnection.open(); var s = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]);
            return s.executeUpdate();
        }
    }
}
