package com.restaurant.domain.observer;

import com.restaurant.domain.model.Order;

public class Waiter implements Observer {
    private String name;
    
    public Waiter(String name) {
        this.name = name;
    }
    
    @Override
    public void update(Order order) {
        // Order notification received by waiter - processing silently
        // In production, this could update a waiter's device or send notifications
    }
    
    public String getName() {
        return name;
    }
}
