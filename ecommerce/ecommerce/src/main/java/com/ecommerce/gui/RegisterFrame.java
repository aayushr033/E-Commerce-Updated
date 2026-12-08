package com.ecommerce.gui;
import com.ecommerce.model.User.Role; import com.ecommerce.service.AuthService; import com.ecommerce.threads.BackgroundTask;
import java.awt.*; import javax.swing.*;
public class RegisterFrame extends JDialog {
    public RegisterFrame(JFrame owner, AuthService auth) {
        super(owner, "Register", true);
        var name = new JTextField(20); var email = new JTextField(); var password = new JPasswordField();
        var role = new JComboBox<>(new Role[]{Role.BUYER, Role.SELLER}); var save = new JButton("Create account");
        var p = new JPanel(new GridLayout(0, 1, 6, 6));
        for (JComponent x : new JComponent[]{new JLabel("Name"), name, new JLabel("Email"), email,
                new JLabel("Password"), password, role, save}) p.add(x);
        add(p); pack(); setLocationRelativeTo(owner);
        save.addActionListener(e -> {
            String n = name.getText(), m = email.getText(), s = new String(password.getPassword());
            Role r = (Role) role.getSelectedItem();
            BackgroundTask.run(this, () -> { auth.register(n, m, s, r); return true; },
                    ok -> { JOptionPane.showMessageDialog(this, "Account created"); dispose(); });
        });
    }
}
