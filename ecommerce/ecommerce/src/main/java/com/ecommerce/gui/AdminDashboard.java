package com.ecommerce.gui;
import com.ecommerce.dao.ManagementDAO; import com.ecommerce.model.User; import com.ecommerce.service.AuthService;
import com.ecommerce.threads.BackgroundTask; import java.awt.*; import java.util.List; import javax.swing.*;
public class AdminDashboard extends JFrame {
    private final ManagementDAO dao = new ManagementDAO();
    private final JTable users = Ui.table("ID", "Name", "Email", "Role");
    private final JTable products = Ui.table("ID", "Name", "Seller", "Price", "Active");
    private final JTable orders = Ui.table("Order", "Buyer", "Seller", "Product", "Qty", "Status");
    private final JTextField query = new JTextField(20);
    public AdminDashboard(AuthService auth) {
        super("Admin Dashboard");
        auth.requireRole(User.Role.ADMIN);
        int me = auth.getCurrentUser().getId();
        var tabs = new JTabbedPane();
        tabs.add("Users", Ui.page(users, query, Ui.button("Search", this::refresh),
                Ui.button("Add", () -> new RegisterFrame(this, auth).setVisible(true)),
                Ui.button("Delete", () -> Ui.selected(users, row -> {
                    int id = Ui.id(users, row);
                    if (id != me && Ui.confirm(this)) BackgroundTask.run(this, () -> { dao.deleteUser(id); return true; }, ok -> refresh());
                }))));
        tabs.add("Products", Ui.page(products, Ui.button("Deactivate", () -> Ui.selected(products, row -> {
            int id = Ui.id(products, row);
            if (Ui.confirm(this)) BackgroundTask.run(this, () -> { dao.deactivate(id); return true; }, ok -> refresh());
        }))));
        tabs.add("Orders", Ui.page(orders, Ui.button("Refresh", this::refresh)));
        add(tabs);
        add(Ui.button("Logout", () -> { auth.logout(); dispose(); new LoginFrame(auth).setVisible(true); }), BorderLayout.SOUTH);
        setSize(900, 550); setLocationRelativeTo(null); setDefaultCloseOperation(EXIT_ON_CLOSE);
        refresh();
    }
    private void refresh() {
        String text = query.getText();
        BackgroundTask.run(this, () -> List.of(dao.users(text), dao.allProducts(), dao.allOrders()), d -> {
            Ui.fill(users, d.get(0)); Ui.fill(products, d.get(1)); Ui.fill(orders, d.get(2));
        });
    }
}
