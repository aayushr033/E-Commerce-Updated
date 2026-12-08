package com.ecommerce.gui;
import com.ecommerce.dao.*; import com.ecommerce.model.User; import com.ecommerce.service.AuthService;
import com.ecommerce.threads.BackgroundTask; import java.awt.*; import java.util.*; import java.util.List;
import javax.swing.*; import javax.swing.table.DefaultTableModel;
public class BuyerDashboard extends JFrame {
    private final ProductDAO products = new ProductDAO();
    private final CartDAO cart = new CartDAO();
    private final OrderDAO orders = new OrderDAO();
    private final DefaultTableModel shop = model("ID", "Name", "Category", "Description", "Price", "Stock");
    private final DefaultTableModel basket = model("ID", "Name", "Price", "Quantity", "Subtotal");
    private final DefaultTableModel past = model("Order", "Date", "Product", "Quantity", "Price", "Status");
    private final JTextField query = new JTextField(20);
    private final int buyer;
    private String token = UUID.randomUUID().toString();

    public BuyerDashboard(AuthService auth) {
        super("Buyer Dashboard");
        auth.requireRole(User.Role.BUYER);
        buyer = auth.getCurrentUser().getId();
        var shopTable = new JTable(shop); var cartTable = new JTable(basket);
        var search = new JButton("Search"); var add = new JButton("Add to cart");
        var remove = new JButton("Remove"); var buy = new JButton("Checkout"); var logout = new JButton("Logout");
        var total = new JLabel();
        basket.addTableModelListener(e -> {
            var sum = java.math.BigDecimal.ZERO;
            for (int i = 0; i < basket.getRowCount(); i++) sum = sum.add((java.math.BigDecimal) basket.getValueAt(i, 4));
            total.setText("Total: " + sum);
        });
        var tabs = new JTabbedPane();
        tabs.add("Products", page(shopTable, query, search, add));
        tabs.add("Cart", page(cartTable, total, remove, buy));
        tabs.add("Orders", page(new JTable(past)));
        add(tabs); add(logout, BorderLayout.SOUTH);
        search.addActionListener(e -> refresh());
        add.addActionListener(e -> {
            int row = shopTable.getSelectedRow(); if (row < 0) return;
            int id = ((Number) shop.getValueAt(row, 0)).intValue();
            String qty = JOptionPane.showInputDialog(this, "Quantity", "1"); if (qty == null) return;
            BackgroundTask.run(this, () -> {
                int n = Integer.parseInt(qty.strip());
                if (n < 1) throw new IllegalArgumentException("Quantity must be positive");
                cart.add(buyer, id, n); return true;
            }, ok -> refresh());
        });
        remove.addActionListener(e -> {
            int row = cartTable.getSelectedRow(); if (row < 0) return;
            int id = ((Number) basket.getValueAt(row, 0)).intValue();
            BackgroundTask.run(this, () -> { cart.remove(buyer, id); return true; }, ok -> refresh());
        });
        buy.addActionListener(e -> {
            String address = JOptionPane.showInputDialog(this, "Delivery address");
            if (address == null || address.isBlank() || address.length() > 400) return;
            buy.setEnabled(false);
            BackgroundTask.run(this, () -> {
                try { return orders.checkout(buyer, address, token); }
                finally { SwingUtilities.invokeLater(() -> buy.setEnabled(true)); }
            }, id -> {
                token = UUID.randomUUID().toString();
                JOptionPane.showMessageDialog(this, "Order #" + id + " placed"); refresh();
            });
        });
        logout.addActionListener(e -> { auth.logout(); dispose(); new LoginFrame(auth).setVisible(true); });
        setSize(900, 550); setLocationRelativeTo(null); setDefaultCloseOperation(EXIT_ON_CLOSE);
        refresh();
    }
    private void refresh() {
        String text = query.getText();
        BackgroundTask.run(this, () -> List.of(products.search(text), cart.list(buyer), orders.history(buyer)), data -> {
            fill(shop, data.get(0)); fill(basket, data.get(1)); fill(past, data.get(2));
        });
    }
    private static void fill(DefaultTableModel m, List<Object[]> rows) { m.setRowCount(0); rows.forEach(m::addRow); }
    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
    }
    private static JPanel page(JTable table, JComponent... tools) {
        var bar = new JPanel(new FlowLayout(FlowLayout.LEFT)); for (var t : tools) bar.add(t);
        var p = new JPanel(new BorderLayout()); p.add(bar, BorderLayout.NORTH); p.add(new JScrollPane(table));
        return p;
    }
}
