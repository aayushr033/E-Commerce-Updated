package com.ecommerce;
import com.ecommerce.dao.UserDAO; import com.ecommerce.service.AuthService;
public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("--create-admin")) {
            var in = System.console();
            new AuthService(new UserDAO()).bootstrapAdmin(in.readLine("Name: "), in.readLine("Email: "),
                    new String(in.readPassword("Password: ")));
            System.out.println("Administrator created.");
        } else {
            javax.swing.SwingUtilities.invokeLater(() -> new com.ecommerce.gui.LoginFrame(new AuthService(new UserDAO())).setVisible(true));
        }
    }
}
