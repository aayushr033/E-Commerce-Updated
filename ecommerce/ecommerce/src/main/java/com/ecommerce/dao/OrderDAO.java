package com.ecommerce.dao;
import com.ecommerce.config.DatabaseConnection; import java.math.BigDecimal; import java.sql.*; import java.util.*;
public class OrderDAO {
    public int checkout(int buyer, String address, String token) throws SQLException {
        try (var c = DatabaseConnection.open()) {
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                int id = place(c, buyer, address, token); c.commit(); return id;
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
    private int place(Connection c, int buyer, String address, String token) throws SQLException {
        List<Object[]> items;
        try (var s = c.prepareStatement("SELECT c.product_id,c.quantity,p.price,p.seller_id,p.active FROM cart c " +
                "JOIN products p ON p.id=c.product_id WHERE c.buyer_id=? ORDER BY c.product_id FOR UPDATE")) {
            s.setInt(1, buyer); items = Rows.read(s);
        }
        if (items.isEmpty()) throw new IllegalStateException("Your cart is empty");
        BigDecimal total = BigDecimal.ZERO;
        for (var i : items) total = total.add(((BigDecimal) i[2]).multiply(BigDecimal.valueOf(((Number) i[1]).intValue())));
        int order;
        try (var s = c.prepareStatement("INSERT INTO orders(buyer_id,request_token,shipping_address,total) VALUES(?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            s.setInt(1, buyer); s.setString(2, token); s.setString(3, address); s.setBigDecimal(4, total);
            s.executeUpdate();
            try (var k = s.getGeneratedKeys()) { k.next(); order = k.getInt(1); }
        }
        for (var i : items) {
            try (var stock = c.prepareStatement("UPDATE inventory SET quantity=quantity-? WHERE product_id=? AND quantity>=?");
                 var item = c.prepareStatement("INSERT INTO order_items(order_id,product_id,seller_id,quantity,unit_price) VALUES(?,?,?,?,?)")) {
                stock.setObject(1, i[1]); stock.setObject(2, i[0]); stock.setObject(3, i[1]);
                if (!Boolean.TRUE.equals(i[4]) || stock.executeUpdate() != 1)
                    throw new IllegalStateException("A product is unavailable or out of stock");
                item.setInt(1, order); item.setObject(2, i[0]); item.setObject(3, i[3]);
                item.setObject(4, i[1]); item.setObject(5, i[2]); item.executeUpdate();
            }
        }
        try (var s = c.prepareStatement("DELETE FROM cart WHERE buyer_id=?")) { s.setInt(1, buyer); s.executeUpdate(); }
        return order;
    }
    /** Rows: order, date, product, quantity, price, status. */
    public List<Object[]> history(int buyer) throws SQLException {
        try (var c = DatabaseConnection.open(); var s = c.prepareStatement(
                "SELECT o.id,o.created_at,p.name,i.quantity,i.unit_price,i.status FROM orders o JOIN order_items i ON i.order_id=o.id " +
                "JOIN products p ON p.id=i.product_id WHERE o.buyer_id=? ORDER BY o.id DESC")) {
            s.setInt(1, buyer); return Rows.read(s);
        }
    }
}
