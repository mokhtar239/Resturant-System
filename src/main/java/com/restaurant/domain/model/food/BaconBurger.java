package com.restaurant.domain.model.food;

public class BaconBurger extends Burger {
    
    public BaconBurger() {
        super("Bacon Burger", 14.0);
    }
    
    public BaconBurger(double price) {
        super("Bacon Burger", price);
    }
}
