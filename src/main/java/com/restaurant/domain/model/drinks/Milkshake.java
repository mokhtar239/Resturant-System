package com.restaurant.domain.model.drinks;

public class Milkshake extends Drink {
    
    public Milkshake() {
        super("Milkshake", 5.0, "Drinks");
    }
    
    public Milkshake(double price) {
        super("Milkshake", price, "Drinks");
    }
}
