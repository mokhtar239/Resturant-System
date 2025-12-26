package com.restaurant.domain.observer;

import com.restaurant.domain.model.Order;

public interface Observer {
    void update(Order order);
}
