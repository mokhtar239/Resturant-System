package com.restaurant.domain.strategy.discount;

public interface DiscountStrategy {
    double applyDiscount(double total);
    String getDescription();
}
