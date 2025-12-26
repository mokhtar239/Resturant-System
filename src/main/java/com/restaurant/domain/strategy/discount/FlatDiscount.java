package com.restaurant.domain.strategy.discount;

public class FlatDiscount implements DiscountStrategy {
    private double amount;
    
    public FlatDiscount(double amount) {
        this.amount = amount;
    }
    
    @Override
    public double applyDiscount(double total) {
        return Math.max(0, total - amount);
    }
    
    @Override
    public String getDescription() {
        return "$" + amount + " flat discount";
    }
}
