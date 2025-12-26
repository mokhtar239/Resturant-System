package com.restaurant.domain.strategy.payment;

public class DigitalWalletPayment implements PaymentStrategy {
    private DigitalPaymentType paymentType;
    private String transactionId;
    
    public DigitalWalletPayment(DigitalPaymentType paymentType) {
        this.paymentType = paymentType;
    }
    
    @Override
    public boolean processPayment(double amount) {
        transactionId = paymentType.name() + "-" + System.currentTimeMillis();
        return true;
    }
    
    @Override
    public String getPaymentMethod() {
        return paymentType.getDisplayName();
    }
    
    @Override
    public String getTransactionDetails() {
        return paymentType.getDisplayName() + " | Transaction ID: " + transactionId;
    }
}
