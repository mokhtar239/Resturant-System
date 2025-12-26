package com.restaurant.domain.strategy.discount;

public class PercentageDiscount implements DiscountStrategy {
    private double percentage;
    
    public PercentageDiscount(double percentage) {
        this.percentage = percentage;
    }
    
    @Override
    public double applyDiscount(double total) {
        return total - (total * percentage / 100);
    }
    
    @Override
    public String getDescription() {
        return percentage + "% discount";
    }
}
