package com.restaurant.domain.service;

import com.restaurant.domain.model.Order;
import com.restaurant.domain.model.OrderType;
import com.restaurant.domain.model.OrderedItem;
import com.restaurant.domain.observer.Observer;
import com.restaurant.domain.strategy.discount.DiscountStrategy;
import com.restaurant.domain.strategy.payment.PaymentStrategy;

public class OrderService {
    private Order order;
    private OrderCalculator calculator;
    private PaymentProcessor paymentProcessor;
    private DiscountStrategy discountStrategy;

    public OrderService(OrderType orderType) {
        this.order = new Order(orderType);
        this.calculator = new OrderCalculator();
        this.paymentProcessor = new PaymentProcessor();
    }

    public void addItem(OrderedItem item) {
        order.addItem(item);
    }

    public void removeItem(OrderedItem item) {
        order.removeItem(item);
    }

    public void setDiscountStrategy(DiscountStrategy strategy) {
        this.discountStrategy = strategy;
    }

    public void setPaymentStrategy(PaymentStrategy strategy) {
        paymentProcessor.setPaymentStrategy(strategy);
    }

    public boolean processPayment() {
        double total = calculator.calculateTotal(order, discountStrategy);
        return paymentProcessor.processPayment(total);
    }

    public void placeOrder() {
        order.placeOrder();
    }

    public void registerObserver(Observer o) {
        order.registerObserver(o);
    }

    public Order getOrder() {
        return order;
    }

    public double calculateFinalTotal() {
        return calculator.calculateTotal(order, discountStrategy);
    }
    
    public double calculateSubtotal() {
        return calculator.calculateSubtotal(order);
    }
    
    public double calculateDiscount() {
        return calculator.calculateDiscount(order, discountStrategy);
    }
}
