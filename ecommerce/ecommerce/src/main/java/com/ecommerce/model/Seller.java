package com.ecommerce.model;
public class Seller extends User {
    public Seller(int id, String name, String email, String hash) { super(id, name, email, hash); }
    @Override public Role getRole() { return Role.SELLER; }
}
