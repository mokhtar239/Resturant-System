package com.restaurant.domain.strategy.payment;

public class DebitCardPayment implements PaymentStrategy {
    private String transactionId;
    
    @Override
    public boolean processPayment(double amount) {
        transactionId = "DB-" + System.currentTimeMillis();
        return true;
    }
    
    @Override
    public String getPaymentMethod() {
        return "Debit Card";
    }
    
    @Override
    public String getTransactionDetails() {
        return "Debit Card | Transaction ID: " + transactionId;
    }
}
