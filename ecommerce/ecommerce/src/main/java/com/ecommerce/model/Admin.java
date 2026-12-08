package com.ecommerce.model;
public class Admin extends User {
    public Admin(int id, String name, String email, String hash) { super(id, name, email, hash); }
    @Override public Role getRole() { return Role.ADMIN; }
}
