package com.ecommerce.service;
import com.ecommerce.dao.UserStore; import com.ecommerce.model.User;
import com.ecommerce.util.*; import java.sql.SQLException;
public class AuthService {
    private final UserStore users; private volatile User currentUser;
    public AuthService(UserStore users) { this.users = users; }
    public void register(String name, String email, String password, User.Role role) throws SQLException {
        ValidationUtil.require(role == User.Role.SELLER || role == User.Role.BUYER, "Choose Seller or Buyer");
        create(name, email, password, role);
    }
    /** Only for the local command-line setup; never call this from the GUI. */
    public void bootstrapAdmin(String name, String email, String password) throws SQLException {
        create(name, email, password, User.Role.ADMIN);
    }
    private synchronized void create(String name, String email, String password, User.Role role) throws SQLException {
        ValidationUtil.account(name, email, password);
        String key = email.toLowerCase();
        ValidationUtil.require(users.findByEmail(key).isEmpty(), "Email already registered");
        users.insert(name.strip(), key, PasswordUtil.hash(password), role);
    }
    public User login(String email, String password) throws SQLException {
        currentUser = users.findByEmail(email.strip().toLowerCase())
                .filter(u -> PasswordUtil.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new SecurityException("Invalid email or password"));
        return currentUser;
    }
    public void logout() { currentUser = null; }
    public User getCurrentUser() { return currentUser; }
    public void requireRole(User.Role role) {
        if (currentUser == null || currentUser.getRole() != role) throw new SecurityException("Access denied");
    }
}
