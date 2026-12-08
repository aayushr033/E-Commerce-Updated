package com.ecommerce.model;
public record Inventory(int productId, int quantity, int lowStockThreshold) {
    public boolean isLow() { return quantity <= lowStockThreshold; }
}
