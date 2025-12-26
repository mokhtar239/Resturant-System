package com.restaurant.domain.model.food;

public abstract class Pizza extends Food {
    
    public Pizza(String name, double price) {
        super(name, price, "Pizzas");
    }
}
