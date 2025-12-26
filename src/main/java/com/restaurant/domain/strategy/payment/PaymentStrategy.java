package com.restaurant.domain.strategy.payment;

public interface PaymentStrategy {
    boolean processPayment(double amount);
    String getPaymentMethod();
    String getTransactionDetails();
}
