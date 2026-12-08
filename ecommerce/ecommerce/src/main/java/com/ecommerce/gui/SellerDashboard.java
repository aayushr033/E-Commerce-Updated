package com.ecommerce.gui;
import com.ecommerce.dao.ManagementDAO; import com.ecommerce.model.User; import com.ecommerce.service.AuthService;
import com.ecommerce.threads.BackgroundTask; import java.awt.*; import java.math.BigDecimal; import java.util.List; import javax.swing.*;
import org.jfree.chart.*; import org.jfree.data.category.DefaultCategoryDataset;
public class SellerDashboard extends JFrame {
    private final ManagementDAO dao = new ManagementDAO();
    private final JTable products = Ui.table("ID", "Name", "Category", "Description", "Price", "Stock", "Level");
    private final JTable orders = Ui.table("Item", "Order", "Buyer", "Address", "Product", "Qty", "Status");
    private final JTable sales = Ui.table("Product", "Units", "Revenue");
    private final DefaultCategoryDataset chart = new DefaultCategoryDataset();
    private final JLabel summary = new JLabel();
    private final int seller;
    public SellerDashboard(AuthService auth) {
        super("Seller Dashboard");
        auth.requireRole(User.Role.SELLER); seller = auth.getCurrentUser().getId();
        var tabs = new JTabbedPane();
        tabs.add("Products", Ui.page(products, Ui.button("Add", () -> edit(-1)),
                Ui.button("Edit / Stock", () -> Ui.selected(products, this::edit)),
                Ui.button("Delete", () -> Ui.selected(products, row -> {
                    int id = Ui.id(products, row);
                    if (Ui.confirm(this)) BackgroundTask.run(this, () -> { dao.deactivate(id); return true; }, ok -> refresh());
                }))));
        tabs.add("Orders", Ui.page(orders, Ui.button("Advance status", () -> Ui.selected(orders, row -> {
            int id = Ui.id(orders, row);
            BackgroundTask.run(this, () -> { dao.advance(id, seller); return true; }, ok -> refresh());
        }))));
        var report = new JPanel(new GridLayout(2, 1));
        report.add(Ui.page(sales, summary));
        report.add(new ChartPanel(ChartFactory.createBarChart("Units sold", "Product", "Units", chart)));
        tabs.add("Sales", report);
        add(tabs);
        add(Ui.button("Logout", () -> { auth.logout(); dispose(); new LoginFrame(auth).setVisible(true); }), BorderLayout.SOUTH);
        setSize(950, 600); setLocationRelativeTo(null); setDefaultCloseOperation(EXIT_ON_CLOSE);
        refresh();
    }
    private void edit(int row) {
        String[] labels = {"Name", "Category", "Description", "Price", "Stock"};
        var form = new JPanel(new GridLayout(0, 2)); var f = new JTextField[5];
        for (int i = 0; i < 5; i++) {
            f[i] = new JTextField(row < 0 ? "" : String.valueOf(products.getValueAt(row, i + 1)), 20);
            form.add(new JLabel(labels[i])); form.add(f[i]);
        }
        if (JOptionPane.showConfirmDialog(this, form, "Product", JOptionPane.OK_CANCEL_OPTION) != 0) return;
        int id = row < 0 ? 0 : Ui.id(products, row);
        var v = java.util.Arrays.stream(f).map(x -> x.getText().strip()).toList();
        BackgroundTask.run(this, () -> {
            if (v.get(0).isEmpty() || v.get(1).isEmpty()) throw new IllegalArgumentException("Name and category are required");
            var price = new BigDecimal(v.get(3)); int stock = Integer.parseInt(v.get(4));
            if (price.signum() <= 0 || stock < 0) throw new IllegalArgumentException("Invalid price or stock");
            dao.save(id, seller, v.get(0), v.get(1), v.get(2), price, stock); return true;
        }, ok -> refresh());
    }
    private void refresh() {
        BackgroundTask.run(this, () -> List.of(dao.sellerProducts(seller), dao.sellerOrders(seller), dao.sales(seller)), d -> {
            Ui.fill(products, d.get(0)); Ui.fill(orders, d.get(1)); Ui.fill(sales, d.get(2));
            chart.clear(); var total = BigDecimal.ZERO;
            for (var r : d.get(2)) { chart.addValue((Number) r[1], "Units", (String) r[0]); total = total.add((BigDecimal) r[2]); }
            long count = d.get(1).stream().map(r -> r[1]).distinct().count();
            summary.setText("Total sales: " + total + "   Total orders: " + count);
        });
    }
}
