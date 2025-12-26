package com.restaurant.domain.strategy.discount;

public class NoDiscount implements DiscountStrategy {
    @Override
    public double applyDiscount(double total) {
        return total;
    }
    
    @Override
    public String getDescription() {
        return "No discount applied";
    }
}
