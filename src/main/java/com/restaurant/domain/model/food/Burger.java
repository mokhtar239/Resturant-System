package com.restaurant.domain.model.food;

public abstract class Burger extends Food {
    
    public Burger(String name, double price) {
        super(name, price, "Burgers");
    }
}
