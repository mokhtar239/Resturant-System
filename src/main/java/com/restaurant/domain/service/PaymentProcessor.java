package com.restaurant.domain.service;

import com.restaurant.domain.strategy.payment.PaymentStrategy;

public class PaymentProcessor {
    private PaymentStrategy paymentStrategy;
    private boolean isPaid = false;
    private String paymentDetails;

    public void setPaymentStrategy(PaymentStrategy strategy) {
        this.paymentStrategy = strategy;
    }

    public boolean processPayment(double amount) {
        if (paymentStrategy == null) {
            return false;
        }

        boolean success = paymentStrategy.processPayment(amount);

        if (success) {
            isPaid = true;
            paymentDetails = paymentStrategy.getTransactionDetails();
        }

        return success;
    }

    public boolean isPaid() {
        return isPaid;
    }

    public String getPaymentDetails() {
        return paymentDetails;
    }
}
