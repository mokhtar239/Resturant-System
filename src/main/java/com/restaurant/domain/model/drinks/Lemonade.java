package com.restaurant.domain.model.drinks;

public class Lemonade extends Soda {
    
    public Lemonade() {
        super("Lemonade", 3.0);
    }
    
    public Lemonade(double price) {
        super("Lemonade", price);
    }
}
