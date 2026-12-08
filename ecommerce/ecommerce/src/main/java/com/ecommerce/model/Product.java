package com.ecommerce.model;
import java.math.BigDecimal;
public record Product(int id, int sellerId, String name, String description, String category, BigDecimal price)
        implements com.ecommerce.interfaces.Manageable {
    public int getId() { return id; }
    public String getName() { return name; }
}
