package com.restaurant.domain.strategy.discount;

public class MemberDiscount implements DiscountStrategy {
    @Override
    public double applyDiscount(double total) {
        if (total > 50) {
            return total * 0.85; 
        } else if (total > 30) {
            return total * 0.90; 
        }
        return total * 0.95; 
    }
    
    @Override
    public String getDescription() {
        return "Member discount (based on total)";
    }
}
