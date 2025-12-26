package com.restaurant.domain.model.food;

public class VeggieBurger extends Burger {
    
    public VeggieBurger() {
        super("Veggie Burger", 11.0);
    }
    
    public VeggieBurger(double price) {
        super("Veggie Burger", price);
    }
}
