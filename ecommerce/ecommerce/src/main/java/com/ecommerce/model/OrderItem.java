package com.ecommerce.model;
import java.math.BigDecimal;
public record OrderItem(int productId, int sellerId, int quantity, BigDecimal unitPrice) {
    public BigDecimal subtotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
