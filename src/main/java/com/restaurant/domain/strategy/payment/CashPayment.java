package com.restaurant.domain.strategy.payment;

public class CashPayment implements PaymentStrategy {
    private String transactionId;
    
    @Override
    public boolean processPayment(double amount) {
        transactionId = "CASH-" + System.currentTimeMillis();
        return true;
    }
    
    @Override
    public String getPaymentMethod() {
        return "Cash";
    }
    
    @Override
    public String getTransactionDetails() {
        return "Cash | Transaction ID: " + transactionId;
    }
}
