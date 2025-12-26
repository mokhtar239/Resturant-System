package com.restaurant.domain.model.drinks;

public abstract class HotDrink extends Drink {
    
    public HotDrink(String name, double price) {
        super(name, price, "Drinks");
    }
}
