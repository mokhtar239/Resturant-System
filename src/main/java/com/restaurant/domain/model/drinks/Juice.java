package com.restaurant.domain.model.drinks;

public abstract class Juice extends Drink {
    
    public Juice(String name, double price) {
        super(name, price, "Drinks");
    }
}
