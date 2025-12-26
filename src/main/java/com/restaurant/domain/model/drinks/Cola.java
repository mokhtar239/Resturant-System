package com.restaurant.domain.model.drinks;

public class Cola extends Soda {
    
    public Cola() {
        super("Cola", 2.5);
    }
    
    public Cola(double price) {
        super("Cola", price);
    }
}
