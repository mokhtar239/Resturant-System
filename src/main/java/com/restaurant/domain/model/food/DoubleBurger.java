package com.restaurant.domain.model.food;

public class DoubleBurger extends Burger {
    
    public DoubleBurger() {
        super("Double Burger", 16.0);
    }
    
    public DoubleBurger(double price) {
        super("Double Burger", price);
    }
}
