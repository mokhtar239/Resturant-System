package com.restaurant.domain.model.sides;

public class Salad extends Side {
    
    public Salad() {
        super("Salad", 5.0);
    }
    
    public Salad(double price) {
        super("Salad", price);
    }
}
