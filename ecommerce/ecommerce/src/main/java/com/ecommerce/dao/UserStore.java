package com.ecommerce.dao;
import com.ecommerce.model.User; import java.sql.SQLException; import java.util.Optional;
public interface UserStore {
    Optional<User> findByEmail(String email) throws SQLException;
    void insert(String name, String email, String hash, User.Role role) throws SQLException;
}
