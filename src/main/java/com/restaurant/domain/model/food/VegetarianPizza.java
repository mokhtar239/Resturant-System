package com.restaurant.domain.model.food;

public class VegetarianPizza extends Pizza {
    
    public VegetarianPizza() {
        super("Vegetarian Pizza", 14.0);
    }
    
    public VegetarianPizza(double price) {
        super("Vegetarian Pizza", price);
    }
}
