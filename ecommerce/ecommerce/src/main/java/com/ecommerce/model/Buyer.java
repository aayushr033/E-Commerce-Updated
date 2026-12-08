package com.ecommerce.model;
public class Buyer extends User {
    public Buyer(int id, String name, String email, String hash) { super(id, name, email, hash); }
    @Override public Role getRole() { return Role.BUYER; }
}
