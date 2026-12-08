package com.ecommerce.dao;
import com.ecommerce.config.DatabaseConnection; import java.math.BigDecimal; import java.sql.*; import java.util.*;
/** Queries behind the Seller and Admin dashboards. */
public class ManagementDAO {
    public List<Object[]> sellerProducts(int seller) throws SQLException {
        return query("SELECT p.id,p.name,p.category,p.description,p.price,i.quantity,IF(i.quantity<=i.low_stock_threshold,'LOW','OK') " +
                "FROM products p JOIN inventory i ON i.product_id=p.id WHERE p.active AND p.seller_id=?", seller);
    }
    /** id 0 creates a product; otherwise updates one owned by this seller. */
    public void save(int id, int seller, String name, String category, String description, BigDecimal price, int stock) throws SQLException {
        try (var c = DatabaseConnection.open()) {
            c.setAutoCommit(false);
            try {
                if (id == 0) {
                    try (var s = c.prepareStatement("INSERT INTO products(seller_id,name,category,description,price) VALUES(?,?,?,?,?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        bind(s, seller, name, category, description, price); s.executeUpdate();
                        try (var k = s.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
                    }
                } else {
                    try (var s = c.prepareStatement("UPDATE products SET name=?,category=?,description=?,price=? WHERE id=? AND seller_id=?")) {
                        bind(s, name, category, description, price, id, seller);
                        if (s.executeUpdate() != 1) throw new SecurityException("Not your product");
                    }
                }
                try (var s = c.prepareStatement("INSERT INTO inventory(product_id,quantity) VALUES(?,?) ON DUPLICATE KEY UPDATE quantity=?")) {
                    bind(s, id, stock, stock); s.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
    public void deactivate(int product) throws SQLException { update("UPDATE products SET active=FALSE WHERE id=?", product); }
    public List<Object[]> sellerOrders(int seller) throws SQLException {
        return query("SELECT i.id,o.id,u.name,o.shipping_address,p.name,i.quantity,i.status FROM order_items i " +
                "JOIN orders o ON o.id=i.order_id JOIN users u ON u.id=o.buyer_id JOIN products p ON p.id=i.product_id " +
                "WHERE i.seller_id=? ORDER BY o.id DESC", seller);
    }
    public void advance(int item, int seller) throws SQLException {
        update("UPDATE order_items SET status=CASE status WHEN 'PENDING' THEN 'ACCEPTED' WHEN 'ACCEPTED' THEN 'PROCESSING' " +
                "WHEN 'PROCESSING' THEN 'SHIPPED' WHEN 'SHIPPED' THEN 'DELIVERED' ELSE status END WHERE id=? AND seller_id=?", item, seller);
        update("UPDATE orders o SET status=(SELECT MIN(i.status+0) FROM order_items i WHERE i.order_id=o.id) " +
                "WHERE o.id=(SELECT order_id FROM order_items WHERE id=? AND seller_id=?)", item, seller);
    }
    /** Rows: product, units, revenue. */
    public List<Object[]> sales(int seller) throws SQLException {
        return query("SELECT p.name,SUM(i.quantity),SUM(i.quantity*i.unit_price) FROM order_items i JOIN products p ON p.id=i.product_id " +
                "WHERE i.seller_id=? GROUP BY p.id,p.name ORDER BY 2 DESC", seller);
    }
    public List<Object[]> users(String text) throws SQLException {
        return query("SELECT id,name,email,role FROM users WHERE name LIKE ? OR email LIKE ?", "%" + text + "%", "%" + text + "%");
    }
    public void deleteUser(int id) throws SQLException { update("DELETE FROM users WHERE id=?", id); }
    public List<Object[]> allProducts() throws SQLException {
        return query("SELECT p.id,p.name,u.name,p.price,p.active FROM products p JOIN users u ON u.id=p.seller_id");
    }
    public List<Object[]> allOrders() throws SQLException {
        return query("SELECT o.id,b.name,s.name,p.name,i.quantity,i.status FROM orders o JOIN users b ON b.id=o.buyer_id " +
                "JOIN order_items i ON i.order_id=o.id JOIN users s ON s.id=i.seller_id JOIN products p ON p.id=i.product_id ORDER BY o.id DESC");
    }
    private static void bind(PreparedStatement s, Object... a) throws SQLException {
        for (int i = 0; i < a.length; i++) s.setObject(i + 1, a[i]);
    }
    private List<Object[]> query(String sql, Object... a) throws SQLException {
        try (var c = DatabaseConnection.open(); var s = c.prepareStatement(sql)) { bind(s, a); return Rows.read(s); }
    }
    private void update(String sql, Object... a) throws SQLException {
        try (var c = DatabaseConnection.open(); var s = c.prepareStatement(sql)) { bind(s, a); s.executeUpdate(); }
    }
}
