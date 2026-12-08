package com.ecommerce.model;
import com.ecommerce.interfaces.*;
public abstract class User implements Authenticatable, Manageable {
    public enum Role { ADMIN, SELLER, BUYER }
    private final int id; private final String name, email, passwordHash;
    protected User(int id, String name, String email, String passwordHash) {
        this.id = id; this.name = name; this.email = email; this.passwordHash = passwordHash;
    }
    public static User of(Role role, int id, String name, String email, String hash) {
        return switch (role) {
            case ADMIN -> new Admin(id, name, email, hash);
            case SELLER -> new Seller(id, name, email, hash);
            case BUYER -> new Buyer(id, name, email, hash);
        };
    }
    public abstract Role getRole();
    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
