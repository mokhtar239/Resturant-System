package com.restaurant.domain.service;

import com.restaurant.domain.model.Order;
import com.restaurant.domain.model.OrderedItem;
import com.restaurant.domain.strategy.discount.DiscountStrategy;

public class OrderCalculator {
    public double calculateSubtotal(Order order) {
        double total = 0;
        for (OrderedItem item : order.getOrderedItems()) {
            total += item.calculateTotal();
        }
        return total;
    }

    public double calculateTotal(Order order, DiscountStrategy discountStrategy) {
        double subtotal = calculateSubtotal(order);
        
        if (discountStrategy != null) {
            return discountStrategy.applyDiscount(subtotal);
        }
        
        return subtotal;
    }

    public double calculateDiscount(Order order, DiscountStrategy discountStrategy) {
        if (discountStrategy == null) return 0;
        
        double subtotal = calculateSubtotal(order);
        return subtotal - discountStrategy.applyDiscount(subtotal);
    }
}
