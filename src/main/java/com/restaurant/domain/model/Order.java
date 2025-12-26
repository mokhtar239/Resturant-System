package com.restaurant.domain.model;

import com.restaurant.domain.observer.Observer;
import com.restaurant.domain.observer.Subject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Order implements Subject {
    private UUID orderId = UUID.randomUUID();
    private List<OrderedItem> orderedItems = new ArrayList<>();
    private OrderType orderType;
    private List<Observer> observers = new ArrayList<>();

    public Order(OrderType orderType) {
        this.orderType = orderType;
    }

    public void addItem(OrderedItem item) {
        orderedItems.add(item);
    }

    public void removeItem(OrderedItem item) {
        orderedItems.remove(item);
    }

    public UUID getOrderId() {
        return orderId;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public List<OrderedItem> getOrderedItems() {
        return new ArrayList<>(orderedItems);
    }

    public void placeOrder() {
        notifyObservers();
    }

    @Override
    public void registerObserver(Observer o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers() {
        for (Observer o : observers) {
            o.update(this);
        }
    }
}
