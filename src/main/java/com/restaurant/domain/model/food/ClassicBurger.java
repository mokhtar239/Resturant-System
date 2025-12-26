package com.restaurant.domain.model.food;

public class ClassicBurger extends Burger {
    
    public ClassicBurger() {
        super("Classic Burger", 12.0);
    }
    
    public ClassicBurger(double price) {
        super("Classic Burger", price);
    }
}
