package com.ecommerce.interfaces;
import com.ecommerce.model.Order.Status;
public interface OrderProcessable { boolean canMoveTo(Status next); void moveTo(Status next); }
