package com.ecommerce.gui;
import com.ecommerce.service.AuthService; import com.ecommerce.threads.BackgroundTask;
import java.awt.*; import javax.swing.*;
public class LoginFrame extends JFrame {
    public LoginFrame(AuthService auth) {
        super("E-commerce Login");
        var email = new JTextField(20); var password = new JPasswordField(20);
        var login = new JButton("Login"); var register = new JButton("Register");
        var p = new JPanel(new GridLayout(0, 1, 6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        for (JComponent x : new JComponent[]{new JLabel("Email"), email, new JLabel("Password"), password, login, register}) p.add(x);
        add(p); pack(); setLocationRelativeTo(null); setDefaultCloseOperation(EXIT_ON_CLOSE);
        register.addActionListener(e -> new RegisterFrame(this, auth).setVisible(true));
        login.addActionListener(e -> {
            String mail = email.getText(), secret = new String(password.getPassword());
            login.setEnabled(false);
            BackgroundTask.run(this, () -> {
                try { return auth.login(mail, secret); }
                finally { SwingUtilities.invokeLater(() -> login.setEnabled(true)); }
            }, user -> {
                dispose();
                JFrame next = switch (user.getRole()) {
                    case ADMIN -> new AdminDashboard(auth);
                    case SELLER -> new SellerDashboard(auth);
                    case BUYER -> new BuyerDashboard(auth);
                };
                next.setVisible(true);
            });
        });
    }
}
