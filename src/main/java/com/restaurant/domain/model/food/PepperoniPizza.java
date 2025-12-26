package com.restaurant.domain.model.food;

public class PepperoniPizza extends Pizza {
    
    public PepperoniPizza() {
        super("Pepperoni Pizza", 15.0);
    }
    
    public PepperoniPizza(double price) {
        super("Pepperoni Pizza", price);
    }
}
