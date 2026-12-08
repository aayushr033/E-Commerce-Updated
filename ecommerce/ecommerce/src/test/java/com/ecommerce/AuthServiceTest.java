package com.ecommerce;
import com.ecommerce.dao.UserStore; import com.ecommerce.model.User; import com.ecommerce.model.User.Role;
import com.ecommerce.service.AuthService; import java.util.*; import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
class AuthServiceTest {
    AuthService auth;
    @BeforeEach void setUp() throws Exception {
        Map<String, User> db = new HashMap<>();
        auth = new AuthService(new UserStore() {
            public Optional<User> findByEmail(String e) { return Optional.ofNullable(db.get(e)); }
            public void insert(String n, String e, String h, Role r) { db.put(e, User.of(r, 1, n, e, h)); }
        });
        auth.register("Asha", "asha@example.com", "secret123", Role.BUYER);
    }
    @Test void logsInWithHashedPassword() throws Exception {
        User u = auth.login("asha@example.com", "secret123");
        assertNotEquals("secret123", u.getPasswordHash());
        assertThrows(SecurityException.class, () -> auth.requireRole(Role.ADMIN));
    }
    @Test void rejectsBadInput() {
        assertThrows(SecurityException.class, () -> auth.login("asha@example.com", "wrong"));
        assertThrows(IllegalArgumentException.class, () -> auth.register("A", "asha@example.com", "secret123", Role.BUYER));
        assertThrows(IllegalArgumentException.class, () -> auth.register("B", "b@example.com", "secret123", Role.ADMIN));
    }
}
