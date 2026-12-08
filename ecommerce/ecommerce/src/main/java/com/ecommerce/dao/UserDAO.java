package com.ecommerce.dao;
import com.ecommerce.config.DatabaseConnection; import com.ecommerce.model.User;
import java.sql.*; import java.util.Optional;
public class UserDAO implements UserStore {
    public Optional<User> findByEmail(String email) throws SQLException {
        try (var c = DatabaseConnection.open();
             var s = c.prepareStatement("SELECT id,name,email,password_hash,role FROM users WHERE email=?")) {
            s.setString(1, email);
            try (var r = s.executeQuery()) {
                return r.next() ? Optional.of(User.of(User.Role.valueOf(r.getString(5)), r.getInt(1),
                        r.getString(2), r.getString(3), r.getString(4))) : Optional.empty();
            }
        }
    }
    public void insert(String name, String email, String hash, User.Role role) throws SQLException {
        try (var c = DatabaseConnection.open();
             var s = c.prepareStatement("INSERT INTO users(name,email,password_hash,role) VALUES(?,?,?,?)")) {
            s.setString(1, name); s.setString(2, email); s.setString(3, hash); s.setString(4, role.name());
            s.executeUpdate();
        }
    }
}
