package com.restaurant.domain.model.drinks;

public abstract class Soda extends Drink {
    
    public Soda(String name, double price) {
        super(name, price, "Drinks");
    }
}
