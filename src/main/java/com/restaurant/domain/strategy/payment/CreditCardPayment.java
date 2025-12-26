package com.restaurant.domain.strategy.payment;

public class CreditCardPayment implements PaymentStrategy {
    private String transactionId;
    
    @Override
    public boolean processPayment(double amount) {
        transactionId = "CC-" + System.currentTimeMillis();
        return true;
    }
    
    @Override
    public String getPaymentMethod() {
        return "Credit Card";
    }
    
    @Override
    public String getTransactionDetails() {
        return "Credit Card | Transaction ID: " + transactionId;
    }
}
