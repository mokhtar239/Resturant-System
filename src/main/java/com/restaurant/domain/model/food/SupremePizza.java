package com.restaurant.domain.model.food;

public class SupremePizza extends Pizza {
    
    public SupremePizza() {
        super("Supreme Pizza", 18.0);
    }
    
    public SupremePizza(double price) {
        super("Supreme Pizza", price);
    }
}
