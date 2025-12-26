package com.restaurant.domain.model.drinks;

public class Coffee extends HotDrink {
    
    public Coffee() {
        super("Coffee", 3.5);
    }
    
    public Coffee(double price) {
        super("Coffee", price);
    }
}
