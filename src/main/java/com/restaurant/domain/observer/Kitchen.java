package com.restaurant.domain.observer;

import com.restaurant.domain.model.Order;

public class Kitchen implements Observer {
    
    private String name;
    
    public Kitchen(String name) {
        this.name = name;
    }
    
    @Override
    public void update(Order order) {
        // Order received by kitchen - processing silently
        // In production, this could update a kitchen display or send notifications
    }
    
    public String getName() {
        return name;
    }
}
