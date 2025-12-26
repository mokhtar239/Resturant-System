package com.restaurant.domain.model.food;

public class CheeseBurger extends Burger {
    
    public CheeseBurger() {
        super("Cheese Burger", 13.5);
    }
    
    public CheeseBurger(double price) {
        super("Cheese Burger", price);
    }
}
