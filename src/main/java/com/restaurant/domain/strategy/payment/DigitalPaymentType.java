package com.restaurant.domain.strategy.payment;

public enum DigitalPaymentType {
    PAYPAL("PayPal"),
    APPLE_PAY("Apple Pay"),
    GOOGLE_PAY("Google Pay");
    
    private final String displayName;
    
    DigitalPaymentType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
